package generator

import kotlinx.serialization.json.*
import simulator.DataSimulator

class JsonSchemaGenerator(
    private val simulator: DataSimulator
) {

    fun generate(
        schema: JsonObject,
        customGenerators: Map<String, DataSimulator.() -> JsonElement> = mapOf()
    ): JsonElement {
        return generate(schema = schema, customGenerators = customGenerators, path = "")
    }

    fun generate(
        schema: String,
        customGenerators: Map<String, DataSimulator.() -> JsonElement> = mapOf()
    ): JsonElement {
        val schemaObj = Json.parseToJsonElement(schema).jsonObject
        return generate(schema = schemaObj, customGenerators = customGenerators, path = "")
    }

    private fun generate(
        schema: JsonObject,
        customGenerators: Map<String, DataSimulator.() -> JsonElement>,
        path: String = ""
    ): JsonElement {
        val type = schema["type"]?.jsonPrimitive?.contentOrNull

        // 1. Enum
        schema["enum"]?.jsonArray?.let { enumValues ->
            return enumValues.random()
        }

        // 2. Default
        schema["default"]?.let { defaultValue ->
            return defaultValue
        }

        // 2. Custom generators
        findCustomGenerator(path, customGenerators)?.let {
            return simulator.it()
        }

        return when (type) {
            "string" -> JsonPrimitive(simulator.generateString(DataSimulator.FormatString.WORD))
            "number" -> JsonPrimitive(simulator.generateNumber())
            "integer" -> JsonPrimitive(simulator.generateIntInRange())
            "boolean" -> JsonPrimitive(simulator.generateBoolean())
            "array" -> {
                val itemsSchema = schema["items"]?.jsonObject ?: return JsonArray(emptyList())
                val minItems = schema["minItems"]?.jsonPrimitive?.intOrNull ?: 1
                val maxItems = schema["maxItems"]?.jsonPrimitive?.intOrNull ?: (minItems + 2)
                val size = (minItems..maxItems).random()
                JsonArray((0 until size).map { idx ->
                    val exact = "$path[$idx]"
                    val custom = findCustomGenerator(exact, customGenerators)
                    custom?.let { return@map simulator.it() } ?: generate(itemsSchema, customGenerators,  "$path[$idx]")
                })
            }

            "object" -> {
                val properties = schema["properties"]?.jsonObject ?: return JsonObject(emptyMap())
                val result = properties.mapValues { (name, propSchema) ->
                    val exact = "$path/$name"

                    val custom = findCustomGenerator(exact, customGenerators)
                    custom?.let { simulator.it() }
                        ?: generate(propSchema.jsonObject, customGenerators, exact)
                }
                JsonObject(result)
            }

            else -> JsonNull
        }
    }

    private fun findCustomGenerator(
        path: String,
        customGenerators: Map<String, DataSimulator.() -> JsonElement>
    ): (DataSimulator.() -> JsonElement)? {

        customGenerators[path]?.let { return it }

        for ((key, gen) in customGenerators) {
            var regexStr = key
                .replace("\\", "\\\\")
                .replace("[*]", "\\[\\d+]")   // массив
                .replace("*", "[^/\\[\\]]+")   // объект
                .replace("**", ".*")            // рекурсивный wildcard

            // Full matches
            regexStr = "^$regexStr$"

            val regex = Regex(regexStr)
            if (regex.matches(path)) return gen
        }
        return null
    }
}
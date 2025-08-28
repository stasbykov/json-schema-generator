import generator.JsonSchemaGenerator
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import simulator.DataFaker
import simulator.DataSimulator

class JsonSchemaGeneratorTest {

    private lateinit var simulator: DataSimulator
    private lateinit var generator: JsonSchemaGenerator

    @BeforeEach
    fun setup() {
        simulator = DataFaker()
        generator = JsonSchemaGenerator(simulator)
    }

    @Test
    fun `generate should create single object with basic string property`() {
        val schema = """
            {
                "type": "object",
                "properties": {
                    "name": {
                        "type": "string"
                    }
                }
            }
        """.trimIndent()

        val result = generator.generate(schema)

        Assertions.assertTrue(result is JsonObject)
        with(result.jsonObject) {
            Assertions.assertTrue(containsKey("name"))
            Assertions.assertNotNull(getValue("name").jsonPrimitive.content)
        }
    }

    @Test
    fun `generate should return string primitive when type is string`() {
        val schema = JsonObject(
            mapOf(
                "type" to JsonPrimitive("string")
            )
        )

        val result = generator.generate(schema)

        Assertions.assertTrue(result is JsonPrimitive)
        with(result.jsonPrimitive) {
            Assertions.assertTrue(isString)
            Assertions.assertNotNull(content)
        }
    }

    @Test
    fun `generate should return string primitive when type is string and set custom generator`() {
        val schema = JsonObject(
            mapOf(
                "type" to JsonPrimitive("string")
            )
        )

        val customGenerator = mapOf<String, DataSimulator.() -> JsonElement>(
            "" to { JsonPrimitive("test") }
        )

        val result = generator.generate(schema, customGenerator)

        Assertions.assertTrue(result is JsonPrimitive)
        with(result.jsonPrimitive) {
            Assertions.assertTrue(isString)
            Assertions.assertEquals("test", content)
        }
    }

    @Test
    fun `generate should create single object with basic integer property`() {
        val schema = """
            {
                "type": "object",
                "properties": {
                    "name": {
                        "type": "integer"
                    }
                }
            }
        """.trimIndent()

        val result = generator.generate(Json.Default.parseToJsonElement(schema).jsonObject)

        Assertions.assertTrue(result is JsonObject)
        with(result.jsonObject) {
            Assertions.assertTrue(containsKey("name"))
            Assertions.assertNotNull(getValue("name").jsonPrimitive.intOrNull)
        }
    }

    @Test
    fun `generate should return integer primitive when type is integer`() {
        val schema = JsonObject(
            mapOf(
                "type" to JsonPrimitive("integer")
            )
        )

        val result = generator.generate(schema)

        Assertions.assertTrue(result is JsonPrimitive)
        Assertions.assertNotNull(result.jsonPrimitive.intOrNull)
    }

    @Test
    fun `generate should create single object with basic number property`() {
        val schema = """
            {
                "type": "object",
                "properties": {
                    "name": {
                        "type": "number"
                    }
                }
            }
        """.trimIndent()

        val result = generator.generate(Json.Default.parseToJsonElement(schema).jsonObject)

        Assertions.assertTrue(result is JsonObject)
        with(result.jsonObject) {
            Assertions.assertTrue(containsKey("name"))
            Assertions.assertNotNull(getValue("name").jsonPrimitive.content)
        }
    }

    @Test
    fun `generate should return number primitive when type is number`() {
        val schema = JsonObject(
            mapOf(
                "type" to JsonPrimitive("number")
            )
        )

        val result = generator.generate(schema)

        Assertions.assertTrue(result is JsonPrimitive)
        Assertions.assertNotNull(result.jsonPrimitive.content)
    }

    @Test
    fun `generate should create single object with basic boolean property`() {
        val schema = """
            {
                "type": "object",
                "properties": {
                    "name": {
                        "type": "boolean"
                    }
                }
            }
        """.trimIndent()

        val result = generator.generate(Json.Default.parseToJsonElement(schema).jsonObject)

        Assertions.assertTrue(result is JsonObject)
        with(result.jsonObject) {
            Assertions.assertTrue(containsKey("name"))
            Assertions.assertNotNull(getValue("name").jsonPrimitive.booleanOrNull)
        }
    }

    @Test
    fun `generate should return boolean primitive when type is boolean`() {
        val schema = JsonObject(
            mapOf(
                "type" to JsonPrimitive("boolean")
            )
        )

        val result = generator.generate(schema)

        Assertions.assertTrue(result is JsonPrimitive)
        Assertions.assertNotNull(result.jsonPrimitive.booleanOrNull)
    }

    @Test
    fun `generate should pick random value from enum`() {
        val schema = """
            {
                "type": "object",
                "properties": {
                    "status": {
                        "type": "string",
                        "enum": ["active", "inactive", "pending"]
                    }
                }
            }
        """.trimIndent()

        val result = generator.generate(Json.Default.parseToJsonElement(schema).jsonObject)
        Assertions.assertTrue(result is JsonObject)
        with(result.jsonObject) {
            Assertions.assertTrue(containsKey("status"))
            Assertions.assertTrue(getValue("status").jsonPrimitive.content in listOf("active", "inactive", "pending"))
        }
    }

    @Test
    fun `generate should pick random value from enum in primitive string`() {
        val schema = JsonObject(
            mapOf(
                "type" to JsonPrimitive("string"),
                "enum" to JsonArray(
                    listOf(
                        JsonPrimitive("active"),
                        JsonPrimitive("inactive"),
                        JsonPrimitive("pending")
                    )
                )
            )
        )

        val result = generator.generate(schema)
        Assertions.assertTrue(result is JsonPrimitive)
        with(result.jsonPrimitive) {
            Assertions.assertTrue(isString)
            Assertions.assertTrue(content in listOf("active", "inactive", "pending"))
        }
    }

    @Test
    fun `generate should use default value when provided`() {
        val schema = """
            {
                "type": "object",
                "properties": {
                    "version": {
                        "type": "string",
                        "default": "1.0.0"
                    }
                }
            }
        """.trimIndent()

        val result = generator.generate(Json.Default.parseToJsonElement(schema).jsonObject)

        Assertions.assertTrue(result is JsonObject)
        with(result.jsonObject.getValue("version").jsonPrimitive) {
            Assertions.assertTrue(isString)
            Assertions.assertEquals("1.0.0", content)
        }
    }

    @Test
    fun `generate should return empty array when array items schema is missing`() {
        val schema = JsonObject(
            mapOf(
                "type" to JsonPrimitive("array")
            )
        )
        val result = generator.generate(schema)
        Assertions.assertTrue(result is JsonArray)
        Assertions.assertTrue(result.jsonArray.isEmpty())
    }

    @Test
    fun `generate should return array when type is array`() {
        val itemSchema = JsonObject(mapOf("type" to JsonPrimitive("string")))
        val schema = JsonObject(
            mapOf(
                "type" to JsonPrimitive("array"),
                "items" to itemSchema
            )
        )

        val result = generator.generate(schema)
        Assertions.assertTrue(result is JsonArray)
        Assertions.assertTrue(result.jsonArray.isNotEmpty())

    }

    @Test
    fun `generate should return object with properties when type is object`() {
        val propSchema = JsonObject(mapOf("type" to JsonPrimitive("string")))
        val schema = JsonObject(
            mapOf(
                "type" to JsonPrimitive("object"),
                "properties" to JsonObject(mapOf("prop1" to propSchema))
            )
        )

        val result = generator.generate(schema)
        val prop1Value = result.jsonObject["prop1"]?.jsonPrimitive?.content
        val expected = JsonObject(mapOf("prop1" to JsonPrimitive(prop1Value)))
        Assertions.assertEquals(expected, result)
    }

    @Test
    fun `generate should return JsonNull when type is unknown`() {
        val schema = JsonObject(
            mapOf(
                "type" to JsonPrimitive("unknown")
            )
        )

        val result = generator.generate(schema)

        Assertions.assertEquals(JsonNull, result)
    }

    @Test
    fun `generate should handle nested objects correctly`() {
        val nestedPropSchema = JsonObject(mapOf("type" to JsonPrimitive("integer")))
        val nestedSchema = JsonObject(
            mapOf(
                "type" to JsonPrimitive("object"),
                "properties" to JsonObject(mapOf("nestedProp" to nestedPropSchema))
            )
        )
        val schema = JsonObject(
            mapOf(
                "type" to JsonPrimitive("object"),
                "properties" to JsonObject(mapOf("nested" to nestedSchema))
            )
        )

        val result = generator.generate(schema)
        val nestedPropValue = result.jsonObject["nested"]?.jsonObject["nestedProp"]?.jsonPrimitive?.intOrNull

        val expected = JsonObject(
            mapOf(
                "nested" to JsonObject(mapOf("nestedProp" to JsonPrimitive(nestedPropValue)))
            )
        )
        Assertions.assertEquals(expected, result)
    }

    @Test
    fun `generate should return custom value in object when set customGenerator with wildcard`() {
        val schema = """
            {
                "type": "object",
                "properties": {
                    "user": {
                        "type": "object",
                        "properties": {
                            "name": {
                                "type": "string"
                            },
                            "description": {
                                "type": "string"
                            }
                        }
                    }
                }
            }
        """.trimIndent()
        val customGenerator = mapOf<String, DataSimulator.() -> JsonElement>(
            "/user/*" to { JsonPrimitive("OVERRIDDEN_STRING") })
        val result = JsonSchemaGenerator(simulator).generate(schema, customGenerator)
        Assertions.assertTrue(result is JsonObject)
        Assertions.assertEquals(
            "OVERRIDDEN_STRING",
            result.jsonObject["user"]?.jsonObject["name"]?.jsonPrimitive?.content
        )
        Assertions.assertEquals(
            "OVERRIDDEN_STRING",
            result.jsonObject["user"]?.jsonObject["description"]?.jsonPrimitive?.content
        )
    }

    @Test
    fun `generate should return custom value in array when set customGenerator with wildcard`() {
        val schema = """
        {
          "type": "object",
          "properties": {
            "users": {
              "type": "array",
              "items": {
                "type": "object",
                "properties": {
                  "name": { "type": "string" },
                  "description": { "type": "string" }
                }
              }
            }
          }
        }
        """.trimIndent()
        val customGenerator = mapOf<String, DataSimulator.() -> JsonElement>(
            "/users[*]/name" to { JsonPrimitive("OVERRIDDEN_STRING") })
        JsonSchemaGenerator(simulator).generate(schema, customGenerator).apply {
            Assertions.assertTrue(this is JsonObject)
            this.jsonObject["users"]?.jsonArray?.forEach {
                Assertions.assertEquals("OVERRIDDEN_STRING", it.jsonObject["name"]?.jsonPrimitive?.content)
            }
        }
    }

    @Test
    fun `generate should return custom value when set customGenerator for fields`() {
        val schema = """
            {
                "type": "object",
                "properties": {
                    "user": {
                        "type": "object",
                        "properties": {
                            "name": {
                                "type": "string"
                            },
                            "age": {
                                "type": "integer"
                            }
                        }
                    }
                }
            }
        """.trimIndent()
        val customGenerator = mapOf<String, DataSimulator.() -> JsonElement>(
            "/user/name" to { JsonPrimitive("OVERRIDDEN_STRING") },
            "/user/age" to { JsonPrimitive(18) }
        )
        val result = JsonSchemaGenerator(simulator).generate(schema, customGenerator)
        Assertions.assertTrue(result is JsonObject)
        Assertions.assertEquals(
            "OVERRIDDEN_STRING",
            result.jsonObject["user"]?.jsonObject["name"]?.jsonPrimitive?.content
        )
        Assertions.assertEquals(18, result.jsonObject["user"]?.jsonObject["age"]?.jsonPrimitive?.intOrNull)
    }

}
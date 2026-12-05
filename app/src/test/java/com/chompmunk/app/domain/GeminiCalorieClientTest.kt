package com.chompmunk.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GeminiCalorieClientTest {

    @Test
    fun `parses single item json object`() {
        val raw = """{"items":[{"name":"Cooked white rice","portion":"300g","calories":390}]}"""
        val items = GeminiCalorieClient.parseFoodItemsJson(raw)
        assertEquals(1, items.size)
        assertEquals("Cooked white rice", items[0].name)
        assertEquals("300g", items[0].portion)
        assertEquals(390, items[0].calories)
    }

    @Test
    fun `parses multi item json wrapped in markdown fences`() {
        val raw = """
            ```json
            {"items":[
              {"name":"Boiled eggs","portion":"2 large","calories":156},
              {"name":"Banana","portion":"1 medium","calories":105}
            ]}
            ```
        """.trimIndent()
        val items = GeminiCalorieClient.parseFoodItemsJson(raw)
        assertEquals(2, items.size)
        assertEquals(261, items.sumOf { it.calories })
    }

    @Test
    fun `extracts candidate text from gemini api envelope`() {
        val envelope = """
            {
              "candidates": [
                {
                  "content": {
                    "parts": [
                      {"text": "{\"items\":[{\"name\":\"Apple\",\"portion\":\"1 medium\",\"calories\":95}]}"}
                    ]
                  }
                }
              ]
            }
        """.trimIndent()
        val text = GeminiCalorieClient.extractCandidateText(envelope)
        val items = GeminiCalorieClient.parseFoodItemsJson(text)
        assertEquals(1, items.size)
        assertEquals("Apple", items[0].name)
        assertEquals(95, items[0].calories)
    }

    @Test
    fun `returns empty list for non-food json`() {
        val items = GeminiCalorieClient.parseFoodItemsJson("""{"items":[]}""")
        assertTrue(items.isEmpty())
    }

    @Test
    fun `normalizes custom model ids and strips models prefix`() {
        assertEquals("gemini-3.5-flash-lite", GeminiCalorieClient.normalizeModelId("  models/gemini-3.5-flash-lite "))
        assertEquals(GeminiCalorieClient.DEFAULT_MODEL, GeminiCalorieClient.normalizeModelId("   "))
    }

    @Test(expected = IllegalArgumentException::class)
    fun `rejects invalid model id characters`() {
        GeminiCalorieClient.normalizeModelId("gemini-2.5-flash?key=bad")
    }

    @Test
    fun `formats model ids with capitalized words`() {
        assertEquals("Gemini 3.5 Flash Lite", GeminiCalorieClient.formatModelDisplayName("gemini-3.5-flash-lite"))
        assertEquals("Gemini 2.5 Pro", GeminiCalorieClient.formatModelDisplayName("models/gemini-2.5-pro"))
        assertEquals("Gemini 3.5 Flash Lite", GeminiCalorieClient.formatModelDisplayName("   "))
    }

    @Test
    fun `clamps oversized llm fields and rejects non-finite calories`() {
        val longName = "X".repeat(350)
        val longPortion = "Y".repeat(250)
        val raw = """
            {"items":[
              {"name":"$longName","portion":"$longPortion","calories":250000},
              {"name":"Bad","portion":"1","calories":1e400}
            ]}
        """.trimIndent()
        val items = GeminiCalorieClient.parseFoodItemsJson(raw)
        assertEquals(1, items.size)
        assertEquals(300, items[0].name.length)
        assertEquals(200, items[0].portion.length)
        assertEquals(100_000, items[0].calories)
    }
}

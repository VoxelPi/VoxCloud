package net.voxelpi.voxcloud.cloud.api.util

import net.kyori.adventure.key.Key
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class KeyFilterTest {

    @Test
    fun `test simple filter`() {
        val filter = containsAll("network:lobby", "voxcloud:online") or containsAny("test:debug")
        assertEquals("({network:lobby, voxcloud:online} ⊆ X) or (test:debug ∈ X)", filter.toString())

        assertEquals(
            setOf(
                Key.key("network:lobby"),
                Key.key("voxcloud:online"),
                Key.key("test:debug"),
            ),
            filter.keys
        )

        assertTrue(filter.containsKeys(setOf("network:lobby", "voxcloud:online", "other:other")))
        assertTrue(filter.containsKeys(setOf("test:debug")))
        assertFalse(filter.containsKeys(setOf("other:debug")))
        assertFalse(filter.containsKeys(setOf("network:lobby", "other:other")))
    }
}

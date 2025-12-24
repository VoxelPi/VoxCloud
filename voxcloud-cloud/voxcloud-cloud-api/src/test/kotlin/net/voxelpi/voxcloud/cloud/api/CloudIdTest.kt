package net.voxelpi.voxcloud.cloud.api

import org.junit.jupiter.api.assertThrows
import java.util.UUID
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class CloudIdTest {

    @Test
    fun `create from name`() {
        val id1 = CloudId.create("test")
        assertEquals("test", id1.name)

        assertThrows<IllegalArgumentException> { CloudId.create("test/thing") }
        assertThrows<IllegalArgumentException> { CloudId.create("test-3") }
    }

    @Test
    fun `parse from name`() {
        val id1 = CloudId.fromName("test")
        assertIs<CloudId.Simple>(id1)
        assertEquals("test", id1.name)

        val id2 = CloudId.fromName("test-32")
        assertIs<CloudId.Indexed>(id2)
        assertEquals("test", id2.base)
        assertEquals(32, id2.index)

        val id3 = CloudId.fromName("test-thing")
        assertIs<CloudId.Simple>(id3)
        assertEquals("test-thing", id3.name)
    }

    @Test
    fun `parse from qualifier`() {
        assertThrows<IllegalArgumentException> { CloudId.fromQualifier("not-a-qualifier") }
        assertThrows<IllegalArgumentException> { CloudId.fromQualifier("not-a-qualifier-1") }

        val uniqueId = UUID.randomUUID()

        val id1 = CloudId.fromQualifier("test/$uniqueId")
        assertIs<CloudId.Simple>(id1)
        assertEquals("test", id1.name)

        val id2 = CloudId.fromQualifier("test-thing-1/$uniqueId")
        assertIs<CloudId.Indexed>(id2)
        assertEquals("test-thing", id2.base)
        assertEquals(1, id2.index)
    }
}

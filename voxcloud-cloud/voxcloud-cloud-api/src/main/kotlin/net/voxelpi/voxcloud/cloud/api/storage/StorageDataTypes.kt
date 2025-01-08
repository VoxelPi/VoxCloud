package net.voxelpi.voxcloud.cloud.api.storage

import com.google.gson.JsonElement
import com.google.gson.JsonPrimitive
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.serializer.gson.GsonComponentSerializer
import java.util.UUID
import kotlin.reflect.KClass

/**
 * String data type.
 */
public object StringStorageDataType : StorageDataType<String>() {

    override fun serializeValue(value: String): JsonElement {
        return JsonPrimitive(value)
    }

    override fun deserializeValue(value: JsonElement): String {
        return value.asString
    }
}

/**
 * Boolean data type.
 */
public object BooleanStorageDataType : StorageDataType<Boolean>() {

    override fun serializeValue(value: Boolean): JsonElement {
        return JsonPrimitive(value)
    }

    override fun deserializeValue(value: JsonElement): Boolean {
        return value.asBoolean
    }
}

/**
 * Byte data type.
 */
public object ByteStorageDataType : StorageDataType<Byte>() {

    override fun serializeValue(value: Byte): JsonElement {
        return JsonPrimitive(value)
    }

    override fun deserializeValue(value: JsonElement): Byte {
        return value.asByte
    }
}

/**
 * UByte data type.
 */
public object UByteStorageDataType : StorageDataType<UByte>() {

    override fun serializeValue(value: UByte): JsonElement {
        return JsonPrimitive(value.toShort())
    }

    override fun deserializeValue(value: JsonElement): UByte {
        return value.asShort.toUByte()
    }
}

/**
 * Short data type.
 */
public object ShortStorageDataType : StorageDataType<Short>() {

    override fun serializeValue(value: Short): JsonElement {
        return JsonPrimitive(value)
    }

    override fun deserializeValue(value: JsonElement): Short {
        return value.asShort
    }
}

/**
 * UShort data type.
 */
public object UShortStorageDataType : StorageDataType<UShort>() {

    override fun serializeValue(value: UShort): JsonElement {
        return JsonPrimitive(value.toInt())
    }

    override fun deserializeValue(value: JsonElement): UShort {
        return value.asInt.toUShort()
    }
}

/**
 * Int data type.
 */
public object IntStorageDataType : StorageDataType<Int>() {

    override fun serializeValue(value: Int): JsonElement {
        return JsonPrimitive(value)
    }

    override fun deserializeValue(value: JsonElement): Int {
        return value.asInt
    }
}

/**
 * UInt data type.
 */
public object UIntStorageDataType : StorageDataType<UInt>() {

    override fun serializeValue(value: UInt): JsonElement {
        return JsonPrimitive(value.toLong())
    }

    override fun deserializeValue(value: JsonElement): UInt {
        return value.asLong.toUInt()
    }
}

/**
 * Long data type.
 */
public object LongStorageDataType : StorageDataType<Long>() {

    override fun serializeValue(value: Long): JsonElement {
        return JsonPrimitive(value)
    }

    override fun deserializeValue(value: JsonElement): Long {
        return value.asLong
    }
}

/**
 * ULong data type.
 */
public object ULongStorageDataType : StorageDataType<ULong>() {

    override fun serializeValue(value: ULong): JsonElement {
        return JsonPrimitive(value.toLong())
    }

    override fun deserializeValue(value: JsonElement): ULong {
        return value.asLong.toULong()
    }
}

/**
 * Enum data type.
 */
public class EnumStorageDataType<E : Enum<E>>(private val enumClass: KClass<E>) : StorageDataType<E>() {

    override fun serializeValue(value: E): JsonElement {
        return JsonPrimitive(value.name.lowercase())
    }

    override fun deserializeValue(value: JsonElement): E {
        val serializedName = value.asString
        return enumClass.java.enumConstants.first { it.name.lowercase() == serializedName }
    }
}

/**
 * Component data type.
 */
public object ComponentStorageDataType : StorageDataType<Component>() {

    override fun serializeValue(value: Component): JsonElement {
        return GsonComponentSerializer.gson().serializeToTree(value)
    }

    override fun deserializeValue(value: JsonElement): Component {
        return GsonComponentSerializer.gson().deserializeFromTree(value)
    }
}

/**
 * UUID data type.
 */
public object UUIDStorageDataType : StorageDataType<UUID>() {

    override fun serializeValue(value: UUID): JsonElement {
        return JsonPrimitive(value.toString())
    }

    override fun deserializeValue(value: JsonElement): UUID {
        return UUID.fromString(value.asString)
    }
}

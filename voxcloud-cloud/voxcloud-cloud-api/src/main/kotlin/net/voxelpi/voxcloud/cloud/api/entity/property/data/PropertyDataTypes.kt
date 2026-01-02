package net.voxelpi.voxcloud.cloud.api.entity.property.data

import com.google.gson.Gson
import com.google.gson.JsonElement
import com.google.gson.JsonPrimitive
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.serializer.gson.GsonComponentSerializer
import java.util.UUID
import kotlin.reflect.KClass
import kotlin.reflect.KType
import kotlin.reflect.jvm.javaType

/**
 * String data type.
 */
public object StringPropertyDataType : PropertyDataType<String>() {

    override fun serializeValue(value: String, gson: Gson): JsonElement {
        return JsonPrimitive(value)
    }

    override fun deserializeValue(value: JsonElement, gson: Gson): String {
        return value.asString
    }
}

/**
 * Boolean data type.
 */
public object BooleanPropertyDataType : PropertyDataType<Boolean>() {

    override fun serializeValue(value: Boolean, gson: Gson): JsonElement {
        return JsonPrimitive(value)
    }

    override fun deserializeValue(value: JsonElement, gson: Gson): Boolean {
        return value.asBoolean
    }
}

/**
 * Byte data type.
 */
public object BytePropertyDataType : PropertyDataType<Byte>() {

    override fun serializeValue(value: Byte, gson: Gson): JsonElement {
        return JsonPrimitive(value)
    }

    override fun deserializeValue(value: JsonElement, gson: Gson): Byte {
        return value.asByte
    }
}

/**
 * UByte data type.
 */
public object UBytePropertyDataType : PropertyDataType<UByte>() {

    override fun serializeValue(value: UByte, gson: Gson): JsonElement {
        return JsonPrimitive(value.toShort())
    }

    override fun deserializeValue(value: JsonElement, gson: Gson): UByte {
        return value.asShort.toUByte()
    }
}

/**
 * Short data type.
 */
public object ShortPropertyDataType : PropertyDataType<Short>() {

    override fun serializeValue(value: Short, gson: Gson): JsonElement {
        return JsonPrimitive(value)
    }

    override fun deserializeValue(value: JsonElement, gson: Gson): Short {
        return value.asShort
    }
}

/**
 * UShort data type.
 */
public object UShortPropertyDataType : PropertyDataType<UShort>() {

    override fun serializeValue(value: UShort, gson: Gson): JsonElement {
        return JsonPrimitive(value.toInt())
    }

    override fun deserializeValue(value: JsonElement, gson: Gson): UShort {
        return value.asInt.toUShort()
    }
}

/**
 * Int data type.
 */
public object IntPropertyDataType : PropertyDataType<Int>() {

    override fun serializeValue(value: Int, gson: Gson): JsonElement {
        return JsonPrimitive(value)
    }

    override fun deserializeValue(value: JsonElement, gson: Gson): Int {
        return value.asInt
    }
}

/**
 * UInt data type.
 */
public object UIntPropertyDataType : PropertyDataType<UInt>() {

    override fun serializeValue(value: UInt, gson: Gson): JsonElement {
        return JsonPrimitive(value.toLong())
    }

    override fun deserializeValue(value: JsonElement, gson: Gson): UInt {
        return value.asLong.toUInt()
    }
}

/**
 * Long data type.
 */
public object LongPropertyDataType : PropertyDataType<Long>() {

    override fun serializeValue(value: Long, gson: Gson): JsonElement {
        return JsonPrimitive(value)
    }

    override fun deserializeValue(value: JsonElement, gson: Gson): Long {
        return value.asLong
    }
}

/**
 * ULong data type.
 */
public object ULongPropertyDataType : PropertyDataType<ULong>() {

    override fun serializeValue(value: ULong, gson: Gson): JsonElement {
        return JsonPrimitive(value.toLong())
    }

    override fun deserializeValue(value: JsonElement, gson: Gson): ULong {
        return value.asLong.toULong()
    }
}

/**
 * Enum data type.
 */
public class EnumPropertyDataType<E : Enum<E>>(private val enumClass: KClass<E>) : PropertyDataType<E>() {

    override fun serializeValue(value: E, gson: Gson): JsonElement {
        return JsonPrimitive(value.name.lowercase())
    }

    override fun deserializeValue(value: JsonElement, gson: Gson): E {
        val serializedName = value.asString
        return enumClass.java.enumConstants.first { it.name.lowercase() == serializedName }
    }
}

/**
 * Component data type.
 */
public object ComponentPropertyDataType : PropertyDataType<Component>() {

    override fun serializeValue(value: Component, gson: Gson): JsonElement {
        return GsonComponentSerializer.gson().serializeToTree(value)
    }

    override fun deserializeValue(value: JsonElement, gson: Gson): Component {
        return GsonComponentSerializer.gson().deserializeFromTree(value)
    }
}

/**
 * UUID data type.
 */
public object UUIDPropertyDataType : PropertyDataType<UUID>() {

    override fun serializeValue(value: UUID, gson: Gson): JsonElement {
        return JsonPrimitive(value.toString())
    }

    override fun deserializeValue(value: JsonElement, gson: Gson): UUID {
        return UUID.fromString(value.asString)
    }
}

/**
 * Stores an arbitrary object using the standard gson serializer.
 */
public class ObjectPropertyDataType<T>(public val type: KType) : PropertyDataType<T>() {

    override fun serializeValue(value: T, gson: Gson): JsonElement {
        return gson.toJsonTree(value)
    }

    override fun deserializeValue(value: JsonElement, gson: Gson): T {
        return gson.fromJson<T>(value, type.javaType)
    }
}

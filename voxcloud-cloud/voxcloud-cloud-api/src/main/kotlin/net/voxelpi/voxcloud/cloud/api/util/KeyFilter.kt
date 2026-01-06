package net.voxelpi.voxcloud.cloud.api.util

import net.kyori.adventure.key.Key

/**
 * A key filter, takes a collection of keys and outputs a boolean if they meet the requirements.
 */
public interface KeyFilter {

    /**
     * Checks if the given set of [keys] meets the requirements of the filter.
     */
    public operator fun contains(keys: Set<Key>): Boolean

    /**
     * Checks if the given set of [keys] meets the requirements of the filter.
     */
    public fun containsKeys(keys: Set<String>): Boolean {
        return keys.map(Key::key).toSet() in this
    }

    /**
     * All keys that are checked by the filter.
     */
    public val keys: Set<Key>

    @JvmRecord
    public data class Equals(val expected: Set<Key>) : KeyFilter {

        override fun contains(keys: Set<Key>): Boolean {
            return keys == expected
        }

        override val keys: Set<Key>
            get() = expected

        override fun toString(): String {
            return "${expected.joinToString(", ", "{", "}")} = X"
        }
    }

    @JvmRecord
    public data class Subset(val required: Set<Key>) : KeyFilter {

        override fun contains(keys: Set<Key>): Boolean {
            return keys.containsAll(required)
        }

        override val keys: Set<Key>
            get() = required

        override fun toString(): String {
            return "${required.joinToString(", ", "{", "}")} ⊆ X"
        }
    }

    @JvmRecord
    public data class Contains(val key: Key) : KeyFilter {

        override fun contains(keys: Set<Key>): Boolean {
            return keys.contains(key)
        }

        override val keys: Set<Key>
            get() = setOf(key)

        override fun toString(): String {
            return "$key ∈ X"
        }
    }

    public object Always : KeyFilter {

        override fun contains(keys: Set<Key>): Boolean {
            return true
        }

        override val keys: Set<Key>
            get() = emptySet()

        override fun toString(): String {
            return "true"
        }
    }

    public object Never : KeyFilter {

        override fun contains(keys: Set<Key>): Boolean {
            return false
        }

        override val keys: Set<Key>
            get() = emptySet()

        override fun toString(): String {
            return "false"
        }
    }

    @JvmRecord
    public data class NotFilter(val filter: KeyFilter) : KeyFilter {

        override fun contains(keys: Set<Key>): Boolean {
            return keys !in filter
        }

        override val keys: Set<Key>
            get() = filter.keys

        override fun toString(): String {
            return "not ($filter)"
        }
    }

    @JvmRecord
    public data class AndFilters(val filter1: KeyFilter, val filter2: KeyFilter) : KeyFilter {

        override fun contains(keys: Set<Key>): Boolean {
            return (keys in filter1) && (keys in filter2)
        }

        override val keys: Set<Key>
            get() = filter1.keys + filter2.keys

        override fun toString(): String {
            return "($filter1) and ($filter2)"
        }
    }

    @JvmRecord
    public data class NandFilters(val filter1: KeyFilter, val filter2: KeyFilter) : KeyFilter {

        override fun contains(keys: Set<Key>): Boolean {
            return !((keys in filter1) && (keys in filter2))
        }

        override val keys: Set<Key>
            get() = filter1.keys + filter2.keys

        override fun toString(): String {
            return "($filter1) nand ($filter2)"
        }
    }

    @JvmRecord
    public data class OrFilters(val filter1: KeyFilter, val filter2: KeyFilter) : KeyFilter {

        override fun contains(keys: Set<Key>): Boolean {
            return (keys in filter1) || (keys in filter2)
        }

        override val keys: Set<Key>
            get() = filter1.keys + filter2.keys

        override fun toString(): String {
            return "($filter1) or ($filter2)"
        }
    }

    @JvmRecord
    public data class NorFilters(val filter1: KeyFilter, val filter2: KeyFilter) : KeyFilter {

        override fun contains(keys: Set<Key>): Boolean {
            return !((keys in filter1) || (keys in filter2))
        }

        override val keys: Set<Key>
            get() = filter1.keys + filter2.keys

        override fun toString(): String {
            return "($filter1) nor ($filter2)"
        }
    }

    @JvmRecord
    public data class XorFilters(val filter1: KeyFilter, val filter2: KeyFilter) : KeyFilter {

        override fun contains(keys: Set<Key>): Boolean {
            return (keys in filter1) xor (keys in filter2)
        }

        override val keys: Set<Key>
            get() = filter1.keys + filter2.keys

        override fun toString(): String {
            return "($filter1) xor ($filter2)"
        }
    }

    @JvmRecord
    public data class XnorFilters(val filter1: KeyFilter, val filter2: KeyFilter) : KeyFilter {

        override fun contains(keys: Set<Key>): Boolean {
            return !((keys in filter1) xor (keys in filter2))
        }

        override val keys: Set<Key>
            get() = filter1.keys + filter2.keys

        override fun toString(): String {
            return "($filter1) xnor ($filter2)"
        }
    }

    @JvmRecord
    public data class AllFilters(val filters: Collection<KeyFilter>) : KeyFilter {

        override fun contains(keys: Set<Key>): Boolean {
            return filters.all { keys in it }
        }

        override val keys: Set<Key>
            get() = filters.flatMap(KeyFilter::keys).toSet()

        override fun toString(): String {
            return "all(${filters.joinToString(", ")})"
        }
    }

    @JvmRecord
    public data class AnyFilter(val filters: Collection<KeyFilter>) : KeyFilter {

        override fun contains(keys: Set<Key>): Boolean {
            return filters.any { keys in it }
        }

        override val keys: Set<Key>
            get() = filters.flatMap(KeyFilter::keys).toSet()

        override fun toString(): String {
            return "any(${filters.joinToString(", ")})"
        }
    }

    @JvmRecord
    public data class NoneFilter(val filters: Collection<KeyFilter>) : KeyFilter {

        override fun contains(keys: Set<Key>): Boolean {
            return filters.none { keys in it }
        }

        override val keys: Set<Key>
            get() = filters.flatMap(KeyFilter::keys).toSet()

        override fun toString(): String {
            return "none(${filters.joinToString(", ")})"
        }
    }

    public infix fun and(other: KeyFilter): KeyFilter = when {
        this == other -> this
        this == Always -> other
        this == Never -> Never
        other == Always -> this
        other == Never -> Never

        else -> AndFilters(this, other)
    }

    public infix fun nand(other: KeyFilter): KeyFilter = when {
        this == other -> not(this)
        this == Always -> not(other)
        this == Never -> Always
        other == Always -> not(this)
        other == Never -> Always

        else -> NandFilters(this, other)
    }

    public infix fun or(other: KeyFilter): KeyFilter = when {
        this == other -> this
        this == Always -> Always
        this == Never -> other
        other == Always -> Always
        other == Never -> this

        else -> OrFilters(this, other)
    }

    public infix fun nor(other: KeyFilter): KeyFilter = when {
        this == other -> not(this)
        this == Always -> Never
        this == Never -> not(other)
        other == Always -> Never
        other == Never -> not(this)

        else -> NorFilters(this, other)
    }

    public infix fun xor(other: KeyFilter): KeyFilter = when {
        this == other -> Never
        this == Always -> not(other)
        this == Never -> other
        other == Always -> not(this)
        other == Never -> this

        else -> XorFilters(this, other)
    }

    public infix fun xnor(other: KeyFilter): KeyFilter = when {
        this == other -> Always
        this == Always -> other
        this == Never -> not(other)
        other == Always -> this
        other == Never -> not(this)

        else -> XnorFilters(this, other)
    }
}

public fun not(filter: KeyFilter): KeyFilter = when (filter) {
    KeyFilter.Always -> KeyFilter.Never
    KeyFilter.Never -> KeyFilter.Always
    is KeyFilter.AnyFilter -> KeyFilter.NoneFilter(filter.filters)
    is KeyFilter.NoneFilter -> KeyFilter.AnyFilter(filter.filters)
    is KeyFilter.NotFilter -> filter.filter
    is KeyFilter.AndFilters -> KeyFilter.NandFilters(filter.filter1, filter.filter2)
    is KeyFilter.NandFilters -> KeyFilter.AndFilters(filter.filter1, filter.filter2)
    is KeyFilter.OrFilters -> KeyFilter.NorFilters(filter.filter1, filter.filter2)
    is KeyFilter.NorFilters -> KeyFilter.OrFilters(filter.filter1, filter.filter2)
    is KeyFilter.XorFilters -> KeyFilter.XnorFilters(filter.filter1, filter.filter2)
    is KeyFilter.XnorFilters -> KeyFilter.XorFilters(filter.filter1, filter.filter2)

    else -> KeyFilter.NotFilter(filter)
}

public fun containsAll(keys: Collection<Key>): KeyFilter = when (keys.size) {
    0 -> KeyFilter.Always
    1 -> KeyFilter.Contains(keys.first())
    else -> KeyFilter.Subset(keys.toSet())
}

public fun containsAll(vararg keys: Key): KeyFilter {
    return containsAll(keys.toSet())
}

public fun containsAll(vararg keys: String): KeyFilter {
    return containsAll(keys.map(Key::key))
}

public fun all(filters: Collection<KeyFilter>): KeyFilter = when (filters.size) {
    0 -> KeyFilter.Always
    1 -> filters.first()
    else -> KeyFilter.AllFilters(filters)
}

public fun all(vararg filters: KeyFilter): KeyFilter {
    return all(filters.toList())
}

public fun containsAny(keys: Collection<Key>): KeyFilter = when (keys.size) {
    0 -> KeyFilter.Never
    1 -> KeyFilter.Contains(keys.first())
    else -> KeyFilter.AnyFilter(keys.map { containsAll(it) }.toSet())
}

public fun containsAny(vararg keys: Key): KeyFilter {
    return containsAny(keys.toSet())
}

public fun containsAny(vararg keys: String): KeyFilter {
    return containsAny(keys.map(Key::key))
}

public fun any(filters: Collection<KeyFilter>): KeyFilter = when (filters.size) {
    0 -> KeyFilter.Never
    1 -> filters.first()
    else -> KeyFilter.AnyFilter(filters)
}

public fun any(vararg filters: KeyFilter): KeyFilter {
    return any(filters.toList())
}

public fun containsNone(keys: Collection<Key>): KeyFilter {
    return not(containsAny(keys))
}

public fun containsNone(vararg keys: Key): KeyFilter {
    return containsNone(keys.toSet())
}

public fun containsNone(vararg keys: String): KeyFilter {
    return containsNone(keys.map(Key::key))
}

public fun none(filters: Collection<KeyFilter>): KeyFilter = when (filters.size) {
    0 -> KeyFilter.Always
    1 -> not(filters.first())
    else -> KeyFilter.NoneFilter(filters)
}

public fun none(vararg filters: KeyFilter): KeyFilter {
    return none(filters.toList())
}

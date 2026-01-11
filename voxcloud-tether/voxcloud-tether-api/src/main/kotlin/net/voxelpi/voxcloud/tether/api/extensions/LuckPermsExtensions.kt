package net.voxelpi.voxcloud.tether.api.extensions

import net.kyori.adventure.identity.Identified
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import net.kyori.adventure.text.format.TextColor
import net.kyori.adventure.text.minimessage.MiniMessage.miniMessage
import net.luckperms.api.LuckPermsProvider
import net.luckperms.api.model.user.User
import net.luckperms.api.query.QueryOptions
import kotlin.jvm.optionals.getOrNull

public fun Identified.luckPermsUser(): User? {
    return LuckPermsProvider.get().userManager.getUser(identity().uuid())
}

public fun Identified.rankId(): String {
    val lpUser = luckPermsUser() ?: return "default"
    return lpUser.rankId()
}

public fun Identified.rankName(): String {
    val lpUser = luckPermsUser() ?: return "User"
    return lpUser.rankName()
}

public fun Identified.rankDisplayName(): Component {
    return Component.text(rankName()).color(rankColor())
}

public fun Identified.rankPrefix(): Component {
    return luckPermsUser()?.rankPrefix() ?: Component.empty()
}

public fun Identified.rankSuffix(): Component {
    return luckPermsUser()?.rankSuffix() ?: Component.empty()
}

public fun Identified.rankColor(): TextColor {
    return luckPermsUser()?.rankColor() ?: NamedTextColor.YELLOW
}

public fun Identified.rankTabListOrder(): Int {
    return luckPermsUser()?.rankTabListOrder() ?: 1
}

public fun User.rankId(): String {
    return LuckPermsProvider.get().groupManager.getGroup(primaryGroup)?.name ?: "default"
}

public fun User.rankName(): String {
    return LuckPermsProvider.get().groupManager.getGroup(primaryGroup)?.displayName ?: "User"
}

public fun User.rankDisplayName(): Component {
    return Component.text(rankName()).color(rankColor())
}

public fun User.rankPrefix(): Component {
    val queryOptions = LuckPermsProvider.get().contextManager.getQueryOptions(this).getOrNull() ?: QueryOptions.nonContextual()
    val meta = this.cachedData.getMetaData(queryOptions)
    return miniMessage().deserialize(meta.prefix ?: "")
}

public fun User.rankSuffix(): Component {
    val queryOptions = LuckPermsProvider.get().contextManager.getQueryOptions(this).getOrNull() ?: QueryOptions.nonContextual()
    val meta = this.cachedData.getMetaData(queryOptions)
    return miniMessage().deserialize(meta.suffix ?: "")
}

public fun User.rankColor(): TextColor {
    val queryOptions = LuckPermsProvider.get().contextManager.getQueryOptions(this).getOrNull() ?: QueryOptions.nonContextual()
    val meta = this.cachedData.getMetaData(queryOptions)
    val serializedColor = meta.getMetaValue("color") ?: return NamedTextColor.YELLOW

    return if (serializedColor.startsWith("#")) {
        TextColor.fromHexString(serializedColor)!!
    } else {
        NamedTextColor.NAMES.value(serializedColor) ?: NamedTextColor.YELLOW
    }
}

public fun User.rankTabListOrder(): Int {
    val queryOptions = LuckPermsProvider.get().contextManager.getQueryOptions(this).getOrNull() ?: QueryOptions.nonContextual()
    val meta = this.cachedData.getMetaData(queryOptions)
    return meta.getMetaValue("tab_list_order")?.toIntOrNull() ?: 1
}

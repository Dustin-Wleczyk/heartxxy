package io.github.soccyuwu.pregxxy.networking.msg

import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.server.level.ServerPlayer
import net.neoforged.neoforge.network.PacketDistributor

sealed interface PregxxyMessage : CustomPacketPayload
sealed interface PregxxyMessageC2S : PregxxyMessage {
    fun sendToServer() = net.neoforged.neoforge.client.network.ClientPacketDistributor.sendToServer(this)
}
sealed interface PregxxyMessageS2C : PregxxyMessage {
    fun sendToPlayer(player: ServerPlayer) = PacketDistributor.sendToPlayer(player, this)
    fun sendToPlayers(players: Iterable<ServerPlayer>) { players.forEach(::sendToPlayer) }
}

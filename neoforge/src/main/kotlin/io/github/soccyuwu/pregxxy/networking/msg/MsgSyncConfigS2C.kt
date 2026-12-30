package io.github.soccyuwu.pregxxy.networking.msg

import io.github.soccyuwu.pregxxy.Pregxxy
import io.github.soccyuwu.pregxxy.config.PregxxyConfig
import net.minecraft.network.FriendlyByteBuf
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.protocol.common.custom.CustomPacketPayload

data class MsgSyncConfigS2C(val serverConfig: PregxxyConfig.ServerConfig) : PregxxyMessageS2C {
    override fun type() = TYPE
    fun encode(buf: FriendlyByteBuf) = serverConfig.encode(buf)
    companion object {
        @JvmField val TYPE = CustomPacketPayload.Type<MsgSyncConfigS2C>(Pregxxy.id("sync_config"))
        @JvmField val CODEC: StreamCodec<RegistryFriendlyByteBuf, MsgSyncConfigS2C> = object : StreamCodec<RegistryFriendlyByteBuf, MsgSyncConfigS2C> {
            override fun decode(buf: RegistryFriendlyByteBuf) = MsgSyncConfigS2C(PregxxyConfig.ServerConfig.decode(buf))
            override fun encode(buf: RegistryFriendlyByteBuf, value: MsgSyncConfigS2C) = value.encode(buf)
        }
        fun decode(buf: FriendlyByteBuf) = MsgSyncConfigS2C(PregxxyConfig.ServerConfig.decode(buf))
    }
}

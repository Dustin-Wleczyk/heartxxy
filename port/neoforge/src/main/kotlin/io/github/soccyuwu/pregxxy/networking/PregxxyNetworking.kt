package io.github.soccyuwu.pregxxy.networking

import io.github.soccyuwu.pregxxy.Pregxxy
import io.github.soccyuwu.pregxxy.config.PregxxyConfig
import io.github.soccyuwu.pregxxy.networking.msg.MsgSyncConfigS2C
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent

object PregxxyNetworking {
    fun init() { Pregxxy.modBus.addListener(::register) }
    private fun register(event: RegisterPayloadHandlersEvent) {
        event.registrar("1").playToClient(MsgSyncConfigS2C.TYPE, MsgSyncConfigS2C.CODEC) { msg, ctx ->
            ctx.enqueueWork { PregxxyConfig.onSyncConfig(msg.serverConfig) }
        }
    }
}

package io.github.soccyuwu.pregxxy

import net.minecraft.resources.Identifier
import org.apache.logging.log4j.LogManager
import org.apache.logging.log4j.Logger
import io.github.soccyuwu.pregxxy.config.PregxxyConfig
import io.github.soccyuwu.pregxxy.networking.PregxxyNetworking
import io.github.soccyuwu.pregxxy.registry.PregxxyActions

object Pregxxy {
    lateinit var modBus: net.neoforged.bus.api.IEventBus
    const val MODID = "pregxxy"

    @JvmField
    val LOGGER: Logger = LogManager.getLogger(MODID)

    @JvmStatic
    fun id(path: String) = Identifier.fromNamespaceAndPath(MODID, path)

    fun init() {
        PregxxyConfig.init()
        initRegistries(
            PregxxyActions,
        )
        PregxxyNetworking.init()
    }
}

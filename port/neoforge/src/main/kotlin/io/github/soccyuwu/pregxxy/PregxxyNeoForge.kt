package io.github.soccyuwu.pregxxy

import net.neoforged.bus.api.IEventBus
import net.neoforged.fml.ModContainer
import net.neoforged.fml.common.Mod
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent
import net.neoforged.fml.loading.FMLEnvironment
import net.neoforged.neoforge.client.gui.IConfigScreenFactory

@Mod(Pregxxy.MODID)
class PregxxyNeoForge(bus: IEventBus, container: ModContainer) {
    init {
        Pregxxy.modBus = bus
        Pregxxy.init()
        if (FMLEnvironment.getDist().isClient) {
            bus.addListener { event: FMLClientSetupEvent -> event.enqueueWork { PregxxyClient.init() } }
            container.registerExtensionPoint(IConfigScreenFactory::class.java, IConfigScreenFactory { _, parent -> PregxxyClient.getConfigScreen(parent) })
        }
    }
}

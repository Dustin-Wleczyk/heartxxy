@file:JvmName("PregxxyAbstractions")

package io.github.soccyuwu.pregxxy

import io.github.soccyuwu.pregxxy.registry.PregxxyRegistrar

fun initRegistries(vararg registries: PregxxyRegistrar<*>) {
    for (registry in registries) {
        initRegistry(registry)
    }
}

fun <T : Any> initRegistry(registrar: PregxxyRegistrar<T>) {
    val deferred = net.neoforged.neoforge.registries.DeferredRegister.create(registrar.registryKey, Pregxxy.MODID)
    registrar.init { id, value -> deferred.register(id.path) { -> value } }
    deferred.register(Pregxxy.modBus)
}

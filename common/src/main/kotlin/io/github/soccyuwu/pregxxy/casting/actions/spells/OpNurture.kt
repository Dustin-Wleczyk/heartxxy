package io.github.soccyuwu.pregxxy.casting.actions.spells

import at.petrak.hexcasting.api.casting.ParticleSpray
import at.petrak.hexcasting.api.casting.RenderedSpell
import at.petrak.hexcasting.api.casting.castables.SpellAction
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.getEntity
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.misc.MediaConstants
import io.github.soccyuwu.pregxxy.casting.mishaps.MishapCantNurture
import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundEvents
import net.minecraft.world.entity.AgeableMob
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.MobSpawnType
import net.minecraft.world.entity.animal.frog.Tadpole

object OpNurture : SpellAction {
    override val argc = 1

    override fun execute(args: List<Iota>, env: CastingEnvironment): SpellAction.Result {
        val target = args.getEntity(0, argc)
        env.assertEntityInRange(target)
        // I FUCKING HATE IT HERE
        if(target !is AgeableMob || target !is Tadpole){
            throw MishapCantNurture(target)
        }

        return SpellAction.Result(
            Spell(target),
            2 * MediaConstants.DUST_UNIT,
            listOf(ParticleSpray.cloud(target.position().add(0.0, (target as Entity).eyeHeight / 2.0, 0.0), 1.0))
        )
    }

    private data class Spell(val target: Mob) : RenderedSpell {
        override fun cast(env: CastingEnvironment) {
            if(target is Tadpole){
                val frog = EntityType.FROG.create(env.world)
                if (frog != null) {
                    frog.moveTo(target.x, target.y, target.z, target.yRot, target.xRot)
                    frog.finalizeSpawn(
                        env.world,
                        env.world.getCurrentDifficultyAt(frog.blockPosition()),
                        MobSpawnType.CONVERSION,
                        null,
                        null
                    )
                    frog.setNoAi(target.isNoAi)
                    if (target.hasCustomName()) {
                        frog.customName = target.customName
                        frog.isCustomNameVisible = target.isCustomNameVisible
                    }

                    frog.setPersistenceRequired()
                    target.playSound(SoundEvents.TADPOLE_GROW_UP, 0.15f, 1.0f)
                    env.world.addFreshEntityWithPassengers(frog)
                    target.discard()
                }
            } else if(target is AgeableMob) {
                target.ageUp(AgeableMob.getSpeedUpSecondsWhenFeeding(-target.age), true)
            } else {
                throw RuntimeException("Never gonna give you up, never gonna let you down. Never gonna run around and, desert you.");
            }
        }
    }
}

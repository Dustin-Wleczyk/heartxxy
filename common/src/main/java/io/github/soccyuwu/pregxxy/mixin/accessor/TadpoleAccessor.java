package io.github.soccyuwu.pregxxy.mixin.accessor;

import net.minecraft.world.entity.animal.frog.Tadpole;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Tadpole.class)
public interface TadpoleAccessor {
    @Accessor("age")
    int pregxxy$getAge();
}

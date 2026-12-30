package de.appelmod.mixin;

import de.appelmod.CobwebHit;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
public class MinecraftMixin {
    @Inject(method = "startAttack", at = @At("HEAD"))
    private void appelmod$hitThroughCobwebs(CallbackInfoReturnable<Boolean> cir) {
        CobwebHit.apply((Minecraft) (Object) this);
    }
}

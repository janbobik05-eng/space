package dev.visual.mixin;

import dev.visual.VisualClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MinecraftClient.class)
public class GlowMixin {
    @Inject(method = "hasOutline", at = @At("HEAD"), cancellable = true)
    private void visual$glow(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (VisualClient.esp && entity instanceof LivingEntity
                && entity != MinecraftClient.getInstance().player) {
            cir.setReturnValue(true);
        }
    }
}

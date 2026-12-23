package dev.visual.mixin;

import dev.visual.VisualClient;
import net.minecraft.client.render.WorldRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(WorldRenderer.class)
public class OutlineMixin {
    @ModifyVariable(method = "drawBlockOutline", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private int visual$outlineColor(int color) {
        return VisualClient.blockOutline ? VisualClient.color() : color;
    }

    @ModifyVariable(method = "drawBlockOutline", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private float visual$outlineWidth(float width) {
        return VisualClient.blockOutline ? VisualClient.outlineWidth : width;
    }
}

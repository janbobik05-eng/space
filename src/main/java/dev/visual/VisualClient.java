package dev.visual;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class VisualClient implements ClientModInitializer {
    public static boolean esp, fullbright, hud = true;
    private boolean hadFullbright;

    @Override
    public void onInitializeClient() {
        KeyBinding menu = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.visualclient.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT,
                KeyBinding.Category.create(Identifier.of("visualclient", "main"))));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menu.wasPressed()) client.setScreen(new MenuScreen());
            if (client.player == null) return;
            if (fullbright) {
                client.player.addStatusEffect(new StatusEffectInstance(
                        StatusEffects.NIGHT_VISION, 400, 0, false, false, false));
            } else if (hadFullbright) {
                client.player.removeStatusEffect(StatusEffects.NIGHT_VISION);
            }
            hadFullbright = fullbright;
        });

        HudElementRegistry.addLast(Identifier.of("visualclient", "hud"), (ctx, tick) -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (!hud || mc.player == null) return;
            String[] lines = {
                "Space VisualClient",
                "FPS: " + mc.getCurrentFps(),
                String.format("XYZ: %.1f / %.1f / %.1f",
                        mc.player.getX(), mc.player.getY(), mc.player.getZ()),
                "ESP: " + (esp ? "ON" : "OFF"),
                "Fullbright: " + (fullbright ? "ON" : "OFF")
            };
            for (int i = 0; i < lines.length; i++) {
                ctx.drawTextWithShadow(mc.textRenderer, lines[i], 5, 5 + i * 11,
                        i == 0 ? 0xFFB36BFF : 0xFFFFFFFF);
            }
        });
    }
}

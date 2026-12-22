package dev.visual;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class VisualClient implements ClientModInitializer {
    public static boolean esp, fullbright, hud = true;
    public static int crosshair = 0;
    public static int red = 179, green = 107, blue = 255;
    private boolean hadFullbright;

    public static int color() {
        return 0xFF000000 | (red << 16) | (green << 8) | blue;
    }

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
            if (mc.player == null) return;
            drawCrosshair(ctx, mc);
            if (!hud) return;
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
                        i == 0 ? color() : 0xFFFFFFFF);
            }
        });
    }

    private static void drawCrosshair(DrawContext ctx, MinecraftClient mc) {
        if (crosshair == 0) return;
        int cx = mc.getWindow().getScaledWidth() / 2;
        int cy = mc.getWindow().getScaledHeight() / 2;
        int c = color();
        switch (crosshair) {
            case 1 -> {
                ctx.fill(cx - 6, cy - 1, cx + 6, cy + 1, c);
                ctx.fill(cx - 1, cy - 6, cx + 1, cy + 6, c);
            }
            case 2 -> ctx.fill(cx - 2, cy - 2, cx + 2, cy + 2, c);
            case 3 -> {
                for (int a = 0; a < 360; a += 15) {
                    int x = cx + (int) Math.round(Math.cos(Math.toRadians(a)) * 6);
                    int y = cy + (int) Math.round(Math.sin(Math.toRadians(a)) * 6);
                    ctx.fill(x, y, x + 1, y + 1, c);
                }
            }
            case 4 -> {
                ctx.fill(cx - 8, cy - 1, cx - 3, cy + 1, c);
                ctx.fill(cx + 3, cy - 1, cx + 8, cy + 1, c);
                ctx.fill(cx - 1, cy - 8, cx + 1, cy - 3, c);
                ctx.fill(cx - 1, cy + 3, cx + 1, cy + 8, c);
            }
        }
    }
}

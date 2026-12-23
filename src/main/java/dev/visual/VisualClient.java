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
    public static boolean keys = true, blockOutline = true;
    public static float outlineWidth = 3.0f;
    public static int crosshair = 0;
    public static int chSize = 6, chThick = 1, chGap = 3;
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

        KeyBinding zoomKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.visualclient.zoom", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_C,
                KeyBinding.Category.create(Identifier.of("visualclient", "main"))));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            zooming = zoomKey.isPressed() && client.currentScreen == null;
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
            drawKeys(ctx, mc);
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

    private static void drawKeys(DrawContext ctx, MinecraftClient mc) {
        if (!keys) return;
        int w = mc.getWindow().getScaledWidth();
        int h = mc.getWindow().getScaledHeight();
        int x = w - 70, y = h - 60;
        keyBox(ctx, mc, "W", x + 22, y, mc.options.forwardKey.isPressed());
        keyBox(ctx, mc, "A", x, y + 22, mc.options.leftKey.isPressed());
        keyBox(ctx, mc, "S", x + 22, y + 22, mc.options.backKey.isPressed());
        keyBox(ctx, mc, "D", x + 44, y + 22, mc.options.rightKey.isPressed());
    }

    private static void keyBox(DrawContext ctx, MinecraftClient mc, String name,
                               int x, int y, boolean down) {
        int fill = down ? (color() & 0x00FFFFFF) | 0xCC000000 : 0x88000000;
        ctx.fill(x, y, x + 20, y + 20, fill);
        ctx.drawCenteredTextWithShadow(mc.textRenderer, name, x + 10, y + 6, 0xFFFFFFFF);
    }

    private static void drawCrosshair(DrawContext ctx, MinecraftClient mc) {
        if (crosshair == 0) return;
        int cx = mc.getWindow().getScaledWidth() / 2;
        int cy = mc.getWindow().getScaledHeight() / 2;
        int c = color();
        int s = chSize, t = chThick, g = chGap;
        int lo = t / 2, hi = t - lo;
        switch (crosshair) {
            case 1 -> {
                ctx.fill(cx - s, cy - lo, cx + s, cy + hi, c);
                ctx.fill(cx - lo, cy - s, cx + hi, cy + s, c);
            }
            case 2 -> ctx.fill(cx - s / 2 - lo, cy - s / 2 - lo,
                    cx + s / 2 + hi, cy + s / 2 + hi, c);
            case 3 -> {
                for (int a = 0; a < 360; a += 10) {
                    int x = cx + (int) Math.round(Math.cos(Math.toRadians(a)) * s);
                    int y = cy + (int) Math.round(Math.sin(Math.toRadians(a)) * s);
                    ctx.fill(x - lo, y - lo, x + hi, y + hi, c);
                }
            }
            case 4 -> {
                ctx.fill(cx - g - s, cy - lo, cx - g, cy + hi, c);
                ctx.fill(cx + g, cy - lo, cx + g + s, cy + hi, c);
                ctx.fill(cx - lo, cy - g - s, cx + hi, cy - g, c);
                ctx.fill(cx - lo, cy + g, cx + hi, cy + g + s, c);
            }
        }
    }
}

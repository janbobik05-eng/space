package dev.visual;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;
import java.util.function.BooleanSupplier;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;

public class MenuScreen extends Screen {
    private static final String[] CROSSHAIRS = {"Обычный", "Крест", "Точка", "Круг", "Плюс с зазором"};

    public MenuScreen() { super(Text.literal("Space VisualClient")); }

    @Override
    protected void init() {
        int lx = width / 2 - 205;
        int rx = width / 2 + 5;
        int y = height / 2 - 100;

        toggle("ESP", lx, y, () -> VisualClient.esp, () -> VisualClient.esp = !VisualClient.esp);
        toggle("Fullbright", lx, y + 24, () -> VisualClient.fullbright,
                () -> VisualClient.fullbright = !VisualClient.fullbright);
        toggle("HUD", lx, y + 48, () -> VisualClient.hud, () -> VisualClient.hud = !VisualClient.hud);
        toggle("Клавиши", lx, y + 72, () -> VisualClient.keys, () -> VisualClient.keys = !VisualClient.keys);
        toggle("Рамка блока", lx, y + 96, () -> VisualClient.blockOutline,
                () -> VisualClient.blockOutline = !VisualClient.blockOutline);
        valueSlider("Толщина рамки", lx, y + 120, 1, 8, () -> (int) VisualClient.outlineWidth,
                v -> VisualClient.outlineWidth = v);

        addDrawableChild(ButtonWidget.builder(crosshairLabel(), b -> {
            VisualClient.crosshair = (VisualClient.crosshair + 1) % CROSSHAIRS.length;
            b.setMessage(crosshairLabel());
        }).dimensions(rx, y, 200, 20).build());
        valueSlider("Размер", rx, y + 24, 2, 20, () -> VisualClient.chSize, v -> VisualClient.chSize = v);
        valueSlider("Толщина", rx, y + 48, 1, 6, () -> VisualClient.chThick, v -> VisualClient.chThick = v);
        valueSlider("Зазор", rx, y + 72, 0, 12, () -> VisualClient.chGap, v -> VisualClient.chGap = v);
        slider("Красный", rx, y + 96, () -> VisualClient.red, v -> VisualClient.red = v);
        slider("Зелёный", rx, y + 120, () -> VisualClient.green, v -> VisualClient.green = v);
        slider("Синий", rx, y + 144, () -> VisualClient.blue, v -> VisualClient.blue = v);
    }

    private Text crosshairLabel() {
        return Text.literal("Прицел: " + CROSSHAIRS[VisualClient.crosshair]);
    }

    private void toggle(String name, int x, int y, BooleanSupplier state, Runnable flip) {
        addDrawableChild(ButtonWidget.builder(label(name, state), b -> {
            flip.run();
            b.setMessage(label(name, state));
        }).dimensions(x, y, 200, 20).build());
    }

    private Text label(String name, BooleanSupplier state) {
        return Text.literal(name + ": " + (state.getAsBoolean() ? "§aВКЛ" : "§cВЫКЛ"));
    }

    private void valueSlider(String name, int x, int y, int min, int max,
                             IntSupplier get, IntConsumer set) {
        addDrawableChild(new SliderWidget(x, y, 200, 20,
                Text.literal(name + ": " + get.getAsInt()),
                (get.getAsInt() - min) / (double) (max - min)) {
            @Override
            protected void updateMessage() {
                setMessage(Text.literal(name + ": " + (min + (int) Math.round(value * (max - min)))));
            }

            @Override
            protected void applyValue() {
                set.accept(min + (int) Math.round(value * (max - min)));
            }
        });
    }

    private void slider(String name, int x, int y, IntSupplier get, IntConsumer set) {
        addDrawableChild(new SliderWidget(x, y, 200, 20,
                Text.literal(name + ": " + get.getAsInt()), get.getAsInt() / 255.0) {
            @Override
            protected void updateMessage() {
                setMessage(Text.literal(name + ": " + (int) Math.round(value * 255)));
            }

            @Override
            protected void applyValue() {
                set.accept((int) Math.round(value * 255));
            }
        });
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fill(0, 0, width, height, 0xAA10051F);
        ctx.drawCenteredTextWithShadow(textRenderer, title, width / 2, height / 2 - 125,
                VisualClient.color());
        ctx.fill(width / 2 - 205, height / 2 - 112, width / 2 + 205, height / 2 - 110,
                VisualClient.color());
        super.render(ctx, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() { return false; }
}

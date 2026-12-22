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
        int x = width / 2 - 100;
        int y = height / 2 - 100;
        toggle("ESP", x, y, () -> VisualClient.esp, () -> VisualClient.esp = !VisualClient.esp);
        toggle("Fullbright", x, y + 24, () -> VisualClient.fullbright,
                () -> VisualClient.fullbright = !VisualClient.fullbright);
        toggle("HUD", x, y + 48, () -> VisualClient.hud, () -> VisualClient.hud = !VisualClient.hud);

        addDrawableChild(ButtonWidget.builder(crosshairLabel(), b -> {
            VisualClient.crosshair = (VisualClient.crosshair + 1) % CROSSHAIRS.length;
            b.setMessage(crosshairLabel());
        }).dimensions(x, y + 72, 200, 20).build());

        slider("Красный", x, y + 100, () -> VisualClient.red, v -> VisualClient.red = v);
        slider("Зелёный", x, y + 124, () -> VisualClient.green, v -> VisualClient.green = v);
        slider("Синий", x, y + 148, () -> VisualClient.blue, v -> VisualClient.blue = v);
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
        ctx.fill(width / 2 - 100, height / 2 - 112, width / 2 + 100, height / 2 - 110,
                VisualClient.color());
        super.render(ctx, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() { return false; }
}

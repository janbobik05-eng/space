package dev.visual;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import java.util.function.BooleanSupplier;

public class MenuScreen extends Screen {
    public MenuScreen() { super(Text.literal("Space VisualClient")); }

    @Override
    protected void init() {
        toggle("ESP", 0, () -> VisualClient.esp, () -> VisualClient.esp = !VisualClient.esp);
        toggle("Fullbright", 1, () -> VisualClient.fullbright,
                () -> VisualClient.fullbright = !VisualClient.fullbright);
        toggle("HUD", 2, () -> VisualClient.hud, () -> VisualClient.hud = !VisualClient.hud);
    }

    private void toggle(String name, int row, BooleanSupplier state, Runnable flip) {
        addDrawableChild(ButtonWidget.builder(label(name, state), b -> {
            flip.run();
            b.setMessage(label(name, state));
        }).dimensions(width / 2 - 75, height / 2 - 35 + row * 24, 150, 20).build());
    }

    private Text label(String name, BooleanSupplier state) {
        return Text.literal(name + ": " + (state.getAsBoolean() ? "§aON" : "§cOFF"));
    }

    @Override
    public boolean shouldPause() { return false; }
}

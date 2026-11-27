package com.myvisuals;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.function.Consumer;
import java.util.function.Supplier;

public class MyVisualsScreen extends Screen {
    private final Screen parent;

    public MyVisualsScreen(Screen parent) {
        super(Text.literal("MyVisuals"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        Config c = Config.get();
        int w = 200, h = 20, x = this.width / 2 - w / 2, y = this.height / 2 - 55;

        addToggle(x, y, w, h, "Hitmarker", () -> c.hitMarker, v -> c.hitMarker = v);
        addToggle(x, y + 24, w, h, "Wignieta", () -> c.vignette, v -> c.vignette = v);
        addToggle(x, y + 48, w, h, "Blysk po obrazeniach", () -> c.hurtFlash, v -> c.hurtFlash = v);

        // Sila efektow: klik zmienia o 0.1, po 1.0 wraca do 0.1
        ButtonWidget intensity = ButtonWidget.builder(intensityText(c), b -> {
            c.intensity = c.intensity >= 0.99f ? 0.1f : Math.min(1.0f, c.intensity + 0.1f);
            b.setMessage(intensityText(c));
        }).dimensions(x, y + 72, w, h).build();
        addDrawableChild(intensity);

        addDrawableChild(ButtonWidget.builder(Text.literal("Gotowe"), b -> close())
                .dimensions(x, y + 100, w, h).build());
    }

    private void addToggle(int x, int y, int w, int h, String label,
                           Supplier<Boolean> get, Consumer<Boolean> set) {
        addDrawableChild(ButtonWidget.builder(toggleText(label, get.get()), b -> {
            set.accept(!get.get());
            b.setMessage(toggleText(label, get.get()));
        }).dimensions(x, y, w, h).build());
    }

    private static Text toggleText(String label, boolean on) {
        return Text.literal(label + ": " + (on ? "WL" : "WYL"));
    }

    private static Text intensityText(Config c) {
        return Text.literal("Sila: " + Math.round(c.intensity * 100) + "%");
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        ctx.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, this.height / 2 - 80, 0xFFFFFF);
    }

    @Override
    public void close() {
        Config.save();
        if (this.client != null) this.client.setScreen(parent);
    }
}

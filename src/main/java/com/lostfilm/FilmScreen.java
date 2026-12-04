package com.lostfilm;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.function.Consumer;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.TextComponent;

public class FilmScreen extends Screen {
    public FilmScreen() { super(new TextComponent("The Secret of the Lost Temple")); }

    @Override
    protected void init() {
        int x = this.width / 2 - 100;
        int y = this.height / 4;
        addRenderableWidget(new Button(x, y, 200, 20, new TextComponent("Start film"),
                b -> { FilmState.requestStart = true; onClose(); }));
        addRenderableWidget(new Button(x, y + 24, 200, 20, new TextComponent("Stop film"),
                b -> { FilmState.requestStop = true; onClose(); }));
        addRenderableWidget(new Button(x, y + 48, 200, 20, new TextComponent("Restart film"),
                b -> { FilmState.requestStart = true; onClose(); }));
        addRenderableWidget(new Slider(x, y + 78, 200, 20, "Volume", FilmState.volume,
                v -> FilmState.volume = (float) (double) v));
        addRenderableWidget(new Slider(x, y + 102, 200, 20, "Camera smoothness", FilmState.cameraSmooth,
                v -> FilmState.cameraSmooth = (float) (double) v));
        addRenderableWidget(new Button(x, y + 132, 200, 20, new TextComponent("Close"), b -> onClose()));
    }

    @Override
    public void render(PoseStack ps, int mx, int my, float pt) {
        renderBackground(ps);
        drawCenteredString(ps, this.font, this.title, this.width / 2, this.height / 4 - 20, 0xFFFFFF);
        super.render(ps, mx, my, pt);
    }

    private static class Slider extends AbstractSliderButton {
        private final String label;
        private final Consumer<Double> onChange;

        Slider(int x, int y, int w, int h, String label, double v, Consumer<Double> onChange) {
            super(x, y, w, h, TextComponent.EMPTY, v);
            this.label = label;
            this.onChange = onChange;
            updateMessage();
        }

        @Override
        protected void updateMessage() {
            setMessage(new TextComponent(label + ": " + (int) (this.value * 100) + "%"));
        }

        @Override
        protected void applyValue() { onChange.accept(this.value); }
    }
}

package net.fearlauncher.fearclient.ui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import net.fearlauncher.fearclient.renderer.FearPipeline;

/**
 * Fear Client's dashboard, in the same cloud-and-navy language as the title screen.
 *
 * <p>The numbers are the point: sections stored, queued, dropped and the upload budget are the only
 * honest answer to whether the renderer is doing anything.
 */
public class FearClientScreen extends Screen {

    private final Screen mParent;

    public FearClientScreen(Screen parent) {
        super(Component.literal("Fear Client"));
        mParent = parent;
    }

    @Override
    protected void init() {
        super.init();
        int cx = this.width / 2;
        this.addRenderableWidget(Button.builder(Component.literal("Done"),
                b -> this.minecraft.setScreen(mParent))
                .bounds(cx - 60, this.height - 40, 120, 22)
                .build());
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        g.fill(0, 0, this.width, this.height, 0xE00A1624);
        super.render(g, mouseX, mouseY, delta);

        int cx = this.width / 2;
        int pw = 260, ph = 120;
        int px = cx - pw / 2, py = 48;

        FearTheme.panel(g, px, py, pw, ph);

        FearTheme.text(g, this.font, "FEAR CLIENT",
                cx - this.font.width("FEAR CLIENT") / 2, py + 10, FearTheme.TEXT);
        g.fill(px + 10, py + 24, px + pw - 10, py + 25, FearTheme.CYAN);

        int y = py + 34;
        FearPipeline p = net.fearlauncher.fearclient.FearClient.pipeline();
        if (p == null) {
            FearTheme.text(g, this.font, "renderer unavailable",
                    cx - this.font.width("renderer unavailable") / 2, y + 30, FearTheme.ACCENT);
        } else {
            row(g, cx, pw, y, "sections", String.valueOf(p.stored()));  y += 16;
            row(g, cx, pw, y, "queued",   String.valueOf(p.queued()));  y += 16;
            row(g, cx, pw, y, "dropped",  String.valueOf(p.dropped())); y += 16;
            row(g, cx, pw, y, "budget",   String.valueOf(p.budget()));  y += 16;
            row(g, cx, pw, y, "renderer",
                    net.fearlauncher.fearclient.renderer.RendererFactory.gpuAvailable()
                            ? "gpu" : "no-op");
        }

        FearTheme.text(g, this.font, "fear launcher",
                cx - this.font.width("fear launcher") / 2, py + ph + 10, FearTheme.CYAN);
    }

    private void row(GuiGraphics g, int cx, int pw, int y, String label, String value) {
        int lx = cx - pw / 2 + 14;
        int rx = cx + pw / 2 - 14 - this.font.width(value);
        FearTheme.text(g, this.font, label, lx, y, FearTheme.CYAN);
        FearTheme.text(g, this.font, value, rx, y, FearTheme.TEXT);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}

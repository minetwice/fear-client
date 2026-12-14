package net.fearlauncher.fearclient.ui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import net.fearlauncher.fearclient.renderer.FearPipeline;

/**
 * Fear Client's dashboard.
 *
 * <p>Red on black, the launcher's own colours, so the screen reads as part of the launcher rather
 * than as a mod bolted onto Minecraft.
 *
 * <p>The numbers are the point: sections stored, queued, dropped and the upload budget are the
 * only honest answer to whether the renderer is doing anything, and a dashboard that shows nothing
 * but toggles would be pretending.
 */
public class FearClientScreen extends Screen {

    private static final int BG      = 0xF00A0A0A;   // near-black, slightly transparent
    private static final int PANEL   = 0xFF140606;
    private static final int ACCENT  = 0xFFE01B1B;   // launcher red
    private static final int TEXT    = 0xFFEDEDED;
    private static final int DIM     = 0xFF9A8F8F;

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
                .bounds(cx - 60, this.height - 40, 120, 20)
                .build());
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        /* Background first, then the widgets, then text - and the blur happens exactly once,
           inside super.render. Doing it here as well is what 1.21.11 refuses. */
        g.fill(0, 0, this.width, this.height, BG);
        super.render(g, mouseX, mouseY, delta);

        int cx = this.width / 2;

        // header bar
        g.fill(0, 0, this.width, 28, PANEL);
        g.fill(0, 27, this.width, 28, ACCENT);
        g.drawCenteredString(this.font, "FEAR CLIENT", cx, 9, ACCENT);

        // left panel
        int panelW = 190, panelH = 110;
        int px = cx - panelW / 2, py = 52;
        g.fill(px, py, px + panelW, py + panelH, PANEL);
        g.fill(px, py, px + 2, py + panelH, ACCENT);

        int y = py + 12;
        FearPipeline p = net.fearlauncher.fearclient.FearClient.pipeline();
        if (p == null) {
            g.drawCenteredString(this.font, "renderer unavailable", cx, y + 40, 0xFFE01B1B);
        } else {
            row(g, cx, y, "sections", String.valueOf(p.stored()));      y += 18;
            row(g, cx, y, "queued",   String.valueOf(p.queued()));      y += 18;
            row(g, cx, y, "dropped",  String.valueOf(p.dropped()));     y += 18;
            row(g, cx, y, "budget",   String.valueOf(p.budget()));      y += 18;
            row(g, cx, y, "renderer",
                    net.fearlauncher.fearclient.renderer.RendererFactory.gpuAvailable()
                            ? "gpu" : "no-op");
        }

        g.drawCenteredString(this.font, "Fear Launcher", cx, this.height - 56, DIM);
    }

    private void row(GuiGraphics g, int cx, int y, String label, String value) {
        g.drawString(this.font, label, cx - 82, y, DIM, false);
        g.drawString(this.font, value, cx + 82 - this.font.width(value), y, TEXT, false);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}

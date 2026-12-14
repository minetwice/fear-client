package net.fearlauncher.fearclient.ui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import net.fearlauncher.fearclient.renderer.FearPipeline;

/**
 * The screen behind the Fear Client button on the title screen.
 *
 * <p>It shows what the renderer is actually doing - how many sections have meshes, how many are
 * waiting, how many were dropped, and the per-frame upload budget - because those numbers are the
 * only honest answer to "is this doing anything". A settings screen that shows nothing but
 * toggles would be pretending.
 *
 * <p>Everything on it is read-only for now. The renderer has no settings worth exposing until the
 * GPU path has been seen running on a device.
 */
public class FearClientScreen extends Screen {

    private final Screen mParent;

    public FearClientScreen(Screen parent) {
        super(Component.literal("Fear Client"));
        mParent = parent;
    }

    @Override
    protected void init() {
        /* super.init() is what gives the screen its font. Skipping it left this.font null, and the
           first drawCenteredString in render threw - a crash the moment the button was pressed. */
        super.init();

        int cx = this.width / 2;
        int y = this.height / 2 + 40;
        this.addRenderableWidget(Button.builder(Component.literal("Done"),
                b -> this.minecraft.setScreen(mParent))
                .bounds(cx - 100, y, 200, 20)
                .build());
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        /* super.render draws the background and the widgets, and it does the blur exactly once.
           Calling renderBackground first as well made it twice, and 1.21.11 refuses that outright:
           "Can only blur once per frame". Text goes on top of what super drew. */
        super.render(g, mouseX, mouseY, delta);

        int cx = this.width / 2;
        int y = this.height / 2 - 70;

        g.drawCenteredString(this.font, "Fear Client", cx, y, 0xFFFFFF);
        y += 26;

        FearPipeline p = net.fearlauncher.fearclient.FearClient.pipeline();
        if (p == null) {
            g.drawCenteredString(this.font, "Renderer unavailable on this version", cx, y, 0xFF8080);
        } else {
            g.drawCenteredString(this.font, "sections stored  " + p.stored(), cx, y, 0xC0C0C0); y += 14;
            g.drawCenteredString(this.font, "queued          " + p.queued(), cx, y, 0xC0C0C0); y += 14;
            g.drawCenteredString(this.font, "dropped         " + p.dropped(), cx, y, 0xC0C0C0); y += 14;
            g.drawCenteredString(this.font, "upload budget   " + p.budget(), cx, y, 0xC0C0C0); y += 14;
            g.drawCenteredString(this.font, "renderer        "
                    + (net.fearlauncher.fearclient.renderer.RendererFactory.gpuAvailable()
                        ? "gpu" : "no-op"), cx, y, 0xC0C0C0);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}

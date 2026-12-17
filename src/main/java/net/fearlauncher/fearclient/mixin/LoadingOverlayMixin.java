package net.fearlauncher.fearclient.mixin;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.LoadingOverlay;
import net.minecraft.resources.Identifier;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Fear Client's loading screen, drawn over vanilla's instead of in place of it.
 *
 * <p>Cancelling vanilla's render was wrong: that method is also what fades the overlay out and
 * hands it back when loading finishes, so cancelling it left the screen up forever. Drawing at the
 * end covers what vanilla drew while leaving all of its bookkeeping alone.
 *
 * <p>The bar is small and at the bottom centre - the art already carries the eye, and a full-width
 * bar across it fights the picture.
 */
@Mixin(LoadingOverlay.class)
public class LoadingOverlayMixin {

    private static final Identifier[] FRAMES = {
            Identifier.fromNamespaceAndPath("fearclient", "textures/gui/load_1.png"),
            Identifier.fromNamespaceAndPath("fearclient", "textures/gui/load_2.png"),
            Identifier.fromNamespaceAndPath("fearclient", "textures/gui/load_3.png"),
            Identifier.fromNamespaceAndPath("fearclient", "textures/gui/load_4.png"),
            Identifier.fromNamespaceAndPath("fearclient", "textures/gui/load_5.png")
    };
    private static final long PER_FRAME_MS = 1800L;

    private long fearStart = -1L;

    @Inject(method = "render", at = @At("RETURN"), require = 0)
    private void fearLoading(GuiGraphics g, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        try {
            long now = System.currentTimeMillis();
            if (fearStart < 0) fearStart = now;

            int w = g.guiWidth(), h = g.guiHeight();
            int step = (int) ((now - fearStart) / PER_FRAME_MS);
            if (step >= FRAMES.length) step = FRAMES.length - 1;

            g.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED,
                    FRAMES[step], 0, 0, 0, 0, w, h, 640, 360);

            // a small bar, bottom centre: the art carries the eye, a wide bar fights it
            int bw = Math.min(220, w - 80), bh = 6;
            int bx = (w - bw) / 2, by = h - 46;

            g.fill(bx - 2, by - 2, bx + bw + 2, by + bh + 2, 0xFF1A0505);
            g.fill(bx, by, bx + bw, by + bh, 0xFF2A0A0A);

            int filled = (int) (bw * ((step + 1) / (float) FRAMES.length));
            g.fill(bx, by, bx + filled, by + bh, 0xFFE01B1B);
            g.fill(bx, by, bx + filled, by + 1, 0xFFFF5A5A);

            String pct = ((step + 1) * 20) + "%";
            g.drawString(net.minecraft.client.Minecraft.getInstance().font, pct,
                    (w - net.minecraft.client.Minecraft.getInstance().font.width(pct)) / 2,
                    by + bh + 5, 0xFFE01B1B, false);
        } catch (Throwable ignored) {}
    }
}

package net.fearlauncher.fearclient.mixin;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.LoadingOverlay;
import net.minecraft.resources.Identifier;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Fear Client's loading screen, in place of vanilla's.
 *
 * <p>Five frames of the reference's sword, one per stage: 15, 35, 55, 75 and 100 percent. The frame
 * is chosen by how long the overlay has been up, not by the game's real progress - the loader does
 * not expose a number this can read, and a bar that lies about the exact percentage is still a bar
 * that shows the game is doing something.
 *
 * <p>cancellable and require = 0: if this injection does not apply, vanilla's loading screen draws
 * as it always did. A loading screen must never be able to stop a game from loading.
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

    @Inject(method = "render", at = @At("HEAD"), cancellable = true, require = 0)
    private void fearLoading(GuiGraphics g, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        try {
            long now = System.currentTimeMillis();
            if (fearStart < 0) fearStart = now;

            int idx = (int) ((now - fearStart) / PER_FRAME_MS);
            if (idx >= FRAMES.length) idx = FRAMES.length - 1;

            g.fill(0, 0, g.guiWidth(), g.guiHeight(), 0xFF000000);
            g.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED,
                    FRAMES[idx], 0, 0, 0, 0, g.guiWidth(), g.guiHeight(), 640, 360);

            ci.cancel();
        } catch (Throwable ignored) {
            // fall through to vanilla
        }
    }
}

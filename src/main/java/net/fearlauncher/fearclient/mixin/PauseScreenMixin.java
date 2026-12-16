package net.fearlauncher.fearclient.mixin;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.resources.Identifier;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.fearlauncher.fearclient.ui.FearTheme;

/**
 * The pause menu on the same animated border as the title screen.
 *
 * <p>Drawn at the head of render, so it sits behind vanilla's buttons rather than over them: the
 * menu keeps working, it just stops looking like the default game. require = 0 - a missing
 * background is a plain pause menu, and a failed injection is a game that will not start.
 */
@Mixin(PauseScreen.class)
public class PauseScreenMixin {

    private static final Identifier[] BG = {
            Identifier.fromNamespaceAndPath("fearclient", "textures/gui/bg_1.png"),
            Identifier.fromNamespaceAndPath("fearclient", "textures/gui/bg_2.png"),
            Identifier.fromNamespaceAndPath("fearclient", "textures/gui/bg_3.png"),
            Identifier.fromNamespaceAndPath("fearclient", "textures/gui/bg_4.png")
    };
    private static final long FRAME_MS = 400L;

    @Inject(method = "render", at = @At("HEAD"), require = 0)
    private void fearPauseBackdrop(GuiGraphics g, int mouseX, int mouseY, float delta,
                                   CallbackInfo ci) {
        try {
            int w = g.guiWidth(), h = g.guiHeight();
            int frame = (int) ((System.currentTimeMillis() / FRAME_MS) % BG.length);

            g.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED,
                    BG[frame], 0, 0, 0, 0, w, h, 640, 359);

            // a panel behind the menu, so the buttons sit on something
            int pw = 240, px = (w - pw) / 2, py = h / 2 - 90;
            FearTheme.panel(g, px, py, pw, 150);
        } catch (Throwable ignored) {}
    }
}

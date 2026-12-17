package net.fearlauncher.fearclient.mixin;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.fearlauncher.fearclient.ui.FearClientScreen;

/**
 * The title screen, kept deliberately simple.
 *
 * <p>Two things only: the animated border behind everything, and one Fear Client button.
 *
 * <p>The border is drawn at the end of renderBackground, not at the head of render. The panorama
 * is drawn by renderBackground, and render runs after it - so anything painted at the head of
 * render is covered by the panorama and never seen. That was why the screen still showed vanilla's
 * landscape with the frames missing entirely.
 *
 * <p>Vanilla's own menu is left exactly where vanilla puts it. A previous version moved those
 * buttons into a custom rhythm and added a dragon-headed hero button; with no way to see the screen
 * while tuning it, the result was overlapping widgets and a hero button sitting on top of Options
 * and Quit. A layout that is not touched cannot overlap anything.
 */
@Mixin(TitleScreen.class)
public abstract class TitleScreenMixin extends Screen {

    private static final Identifier[] BG = {
            Identifier.fromNamespaceAndPath("fearclient", "textures/gui/bg_1.png"),
            Identifier.fromNamespaceAndPath("fearclient", "textures/gui/bg_2.png"),
            Identifier.fromNamespaceAndPath("fearclient", "textures/gui/bg_3.png"),
            Identifier.fromNamespaceAndPath("fearclient", "textures/gui/bg_4.png")
    };
    private static final long FRAME_MS = 400L;

    protected TitleScreenMixin(Component title) { super(title); }

    @Inject(method = "init", at = @At("RETURN"))
    private void fearButton(CallbackInfo ci) {
        try {
            // bottom-left, under the menu: the launcher's own row along the top is left alone
            this.addRenderableWidget(Button.builder(Component.literal("Fear Client"),
                    b -> this.minecraft.setScreen(new FearClientScreen(this)))
                    .bounds(6, this.height - 28, 120, 20)
                    .build());
        } catch (Throwable ignored) {}
    }

    /** After the panorama, so the border is actually visible. */
    @Inject(method = "renderBackground", at = @At("RETURN"))
    private void fearBackdrop(GuiGraphics g, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        try {
            int w = this.width, h = this.height;
            int frame = (int) ((System.currentTimeMillis() / FRAME_MS) % BG.length);
            g.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED,
                    BG[frame], 0, 0, 0, 0, w, h, 640, 360);
        } catch (Throwable ignored) {}
    }
}

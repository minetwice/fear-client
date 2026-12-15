package net.fearlauncher.fearclient.mixin;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.fearlauncher.fearclient.ui.FearTheme;

/**
 * Every button in the game draws on a Fear card.
 *
 * <p>Targets AbstractWidget, not Button: renderWidget lives on the widget base class, and asking
 * Button for it failed at runtime with "could not find any targets matching method_48579" - the
 * build compiled because the name resolves against the mappings, but the method is inherited, not
 * declared, and Mixin looks for the declaration.
 *
 * <p>require = 0 on purpose. A card is decoration; a missing card is a plain button, and a failed
 * injection is a game that will not start. Decoration must never be able to stop the game.
 */
@Mixin(AbstractWidget.class)
public class ButtonRenderMixin {

    @Inject(method = "renderWidget", at = @At("HEAD"), require = 0)
    private void fearCard(GuiGraphics g, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        try {
            if (!((Object) this instanceof Button)) return;

            AbstractWidget self = (AbstractWidget) (Object) this;
            int x = self.getX(), y = self.getY();
            int w = self.getWidth(), h = self.getHeight();
            boolean hot = self.active
                    && mouseX >= x && mouseX < x + w
                    && mouseY >= y && mouseY < y + h;

            FearTheme.card(g, x - 2, y - 2, w + 4, h + 4, hot);
        } catch (Throwable ignored) {}
    }
}

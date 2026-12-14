package net.fearlauncher.fearclient.mixin;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.fearlauncher.fearclient.ui.FearClientScreen;

/**
 * Adds the Fear Client button to the title screen.
 *
 * <p>Injected at the end of init so vanilla has already laid out its own buttons; this one goes
 * in the corner rather than in the middle of the menu, where it would push the real buttons
 * around and look like the mod owns the screen.
 */
@Mixin(TitleScreen.class)
public abstract class TitleScreenMixin extends Screen {

    protected TitleScreenMixin(Component title) { super(title); }

    @Inject(method = "init", at = @At("RETURN"))
    private void fearClientButton(CallbackInfo ci) {
        try {
            Button b = Button.builder(Component.literal("Fear Client"),
                    btn -> this.minecraft.setScreen(new FearClientScreen(this)))
                    .bounds(4, 4, 90, 20)
                    .build();
            this.addRenderableWidget(b);
        } catch (Throwable ignored) {
            // a missing button is not a reason to break the title screen
        }
    }
}

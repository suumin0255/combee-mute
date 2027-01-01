package com.combee.mute.mixin;

import com.combee.mute.CombeeMuteClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.option.GameOptionsScreen;
import net.minecraft.client.gui.screen.option.SoundOptionsScreen;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.SimpleOption;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SoundOptionsScreen.class)
public abstract class SoundOptionsScreenMixin extends GameOptionsScreen {

    public SoundOptionsScreenMixin(Screen parent, GameOptions gameOptions, Text title) {
        super(parent, gameOptions, title);
    }

    @Inject(method = "addOptions", at = @At("TAIL"))
    private void addCombeeVolumeSlider(CallbackInfo ci) {
        if (this.body == null) {
            return;
        }

        SimpleOption<Double> combeeOption = new SimpleOption<>(
                "options.combee.volume",
                SimpleOption.emptyTooltip(),
                (optionText, value) -> {
                    int percent = (int) Math.round(value * 100.0);
                    if (percent == 0) {
                        return Text.literal("세꿀버리: 끔");
                    }
                    return Text.literal("세꿀버리: " + percent + "%");
                },
                SimpleOption.DoubleSliderCallbacks.INSTANCE,
                (double) CombeeMuteClient.combeeVolumeMultiplier,
                value -> {
                    CombeeMuteClient.combeeVolumeMultiplier = CombeeMuteClient.clamp(value.floatValue());
                    CombeeMuteClient.saveConfig();
                }
        );

        this.body.addSingleOptionEntry(combeeOption);
    }
}

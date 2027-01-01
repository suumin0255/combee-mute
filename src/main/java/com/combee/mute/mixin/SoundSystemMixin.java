package com.combee.mute.mixin;

import com.combee.mute.CombeeMuteClient;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.client.sound.SoundSystem;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Locale;

@Mixin(SoundSystem.class)
public class SoundSystemMixin {

    @Inject(method = "play(Lnet/minecraft/client/sound/SoundInstance;)V", at = @At("HEAD"), cancellable = true)
    private void onPlaySound(SoundInstance sound, CallbackInfo ci) {
        if (sound == null || sound instanceof ScaledSoundInstance) {
            return;
        }

        Identifier id = sound.getId();
        if (id == null) {
            return;
        }

        String idStr = id.toString().toLowerCase(Locale.ROOT);
        boolean isCombee = idStr.contains("combee");
        boolean isVespiquen = CombeeMuteClient.includeVespiquen && idStr.contains("vespiquen");

        if (isCombee || isVespiquen) {
            float multiplier = CombeeMuteClient.combeeVolumeMultiplier;

            if (multiplier <= 0.001f) {
                ci.cancel();
                return;
            }

            if (multiplier < 0.999f) {
                ci.cancel();
                SoundSystem self = (SoundSystem) (Object) this;
                self.play(new ScaledSoundInstance(sound, multiplier));
            }
        }
    }

    private static class ScaledSoundInstance implements SoundInstance {
        private final SoundInstance delegate;
        private final float scale;

        ScaledSoundInstance(SoundInstance delegate, float scale) {
            this.delegate = delegate;
            this.scale = scale;
        }

        @Override public Identifier getId() { return delegate.getId(); }
        @Override public net.minecraft.client.sound.WeightedSoundSet getSoundSet(net.minecraft.client.sound.SoundManager manager) { return delegate.getSoundSet(manager); }
        @Override public net.minecraft.client.sound.Sound getSound() { return delegate.getSound(); }
        @Override public net.minecraft.sound.SoundCategory getCategory() { return delegate.getCategory(); }
        @Override public boolean isRepeatable() { return delegate.isRepeatable(); }
        @Override public boolean isRelative() { return delegate.isRelative(); }
        @Override public int getRepeatDelay() { return delegate.getRepeatDelay(); }
        @Override public float getVolume() { return delegate.getVolume() * scale; }
        @Override public float getPitch() { return delegate.getPitch(); }
        @Override public double getX() { return delegate.getX(); }
        @Override public double getY() { return delegate.getY(); }
        @Override public double getZ() { return delegate.getZ(); }
        @Override public AttenuationType getAttenuationType() { return delegate.getAttenuationType(); }
    }
}

package me.dacubeking.clientsidenoteblocks.gametest.mixin;

import me.dacubeking.clientsidenoteblocks.gametest.SoundRecorder;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundEngine;
import net.minecraft.client.sounds.SoundManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Records every sound the client starts. Hooked before the sound engine so it also works without an audio device.
 */
@Mixin(SoundManager.class)
public abstract class SoundManagerMixin {
    @Inject(method = "play", at = @At("HEAD"))
    private void clientSideNoteblocksGametest$recordPlayed(SoundInstance sound, CallbackInfoReturnable<SoundEngine.PlayResult> cir) {
        SoundRecorder.record(SoundRecorder.Kind.PLAYED, sound.getIdentifier(), sound.getX(), sound.getY(), sound.getZ());
    }
}

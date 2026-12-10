package me.dacubeking.clientsidenoteblocks.gametest.mixin;

import me.dacubeking.clientsidenoteblocks.gametest.SoundRecorder;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Records positioned sounds the server sends, before the mod gets a chance to cancel them.
 */
@Mixin(ClientPacketListener.class)
public abstract class ClientPacketListenerMixin {
    // After the thread check, so packets are only recorded once, on the client thread.
    @Inject(method = "handleSoundEvent", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/network/protocol/PacketUtils;ensureRunningOnSameThread(Lnet/minecraft/network/protocol/Packet;Lnet/minecraft/network/PacketListener;Lnet/minecraft/network/PacketProcessor;)V",
            shift = At.Shift.AFTER))
    private void clientSideNoteblocksGametest$recordFromServer(ClientboundSoundPacket packet, CallbackInfo ci) {
        SoundRecorder.record(SoundRecorder.Kind.FROM_SERVER, packet.getSound().value().location(), packet.getX(), packet.getY(), packet.getZ());
    }
}

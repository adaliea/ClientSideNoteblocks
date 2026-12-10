package me.dacubeking.clientsidenoteblocks.client;

import me.dacubeking.clientsidenoteblocks.expiringmap.SelfExpiringHashMap;
import me.dacubeking.clientsidenoteblocks.mixininterfaces.ClientLevelInterface;
import me.dacubeking.clientsidenoteblocks.mixininterfaces.NoteblockInterface;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.NoteBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.logging.Logger;

import static net.minecraft.world.level.block.NoteBlock.INSTRUMENT;
import static net.minecraft.world.level.block.NoteBlock.NOTE;

import com.mojang.blaze3d.platform.InputConstants;

/**
 * Loader-independent mod logic. Each loader's entrypoint calls {@link #init}, registers the key mapping from
 * {@link #createToggleKeybind} and calls {@link #onEndClientTick} at the end of every client tick.
 */
public class ClientSideNoteblocksClient {

    public static ModSettings config;

    public static final Logger LOGGER = Logger.getLogger("ClientSideNoteblocks");

    public static boolean isDebug() {
        return config.debug();
    }

    public static boolean isEnabled() {
        return config.enabled();
    }

    public static boolean shouldCancelStraySounds() {
        return config.alwaysCancelPlayedNoteblockServerSounds();
    }


    public static final Object NOTEBLOCK_SOUNDS_TO_CANCEL_LOCK = new Object();
    public static SelfExpiringHashMap<BlockPos, AtomicInteger> NOTEBLOCK_SOUNDS_TO_CANCEL = new SelfExpiringHashMap<>(50000, 100);

    private static double lastMaxTimeToServerSound = 0;


    public static String namespace = "clientsidenoteblocks";
    public static final Identifier KEYBIND_CATEGORY_ID = Identifier.fromNamespaceAndPath(namespace, "keybinds");

    // Package-private so SmokeTest can check that it was registered.
    static KeyMapping toggleKeybind;

    public static void init(ModSettings settings) {
        config = settings;
        lastMaxTimeToServerSound = config.maxTimeToServerSound();
        NOTEBLOCK_SOUNDS_TO_CANCEL = new SelfExpiringHashMap<>((long) (config.maxTimeToServerSound() * 1000), 100);
    }

    /**
     * Creates the toggle key mapping. The caller registers the category and the returned key mapping with its loader.
     */
    public static KeyMapping createToggleKeybind(KeyMapping.Category category) {
        toggleKeybind = new KeyMapping("Toggle", InputConstants.Type.KEYBOARD, InputConstants.KEY_LBRACKET, category);
        return toggleKeybind;
    }

    public static void onEndClientTick(Minecraft client) {
        if (SmokeTest.ENABLED) {
            SmokeTest.onEndClientTick(client);
        }

        while (toggleKeybind.consumeClick()) {
            if (client.player == null) return;

            config.setEnabled(!config.enabled());
            if (config.enabled()) {
                client.player.sendSystemMessage(Component.translatableWithFallback("text.clientsidenoteblocks.chat.enabled",
                        "ClientSideNoteblocks is Enabled"));

            } else {
                client.player.sendSystemMessage(Component.translatableWithFallback("text.clientsidenoteblocks.chat.disabled",
                        "ClientSideNoteblocks is Disabled"));
            }
        }
    }

    /**
     * Called when the local player starts attacking a block, at the same point as Fabric API's AttackBlockCallback.
     */
    public static void onAttackBlock(Player player, Level world, BlockPos pos) {
        if (config.enabled() && lastMaxTimeToServerSound != config.maxTimeToServerSound()) {
            lastMaxTimeToServerSound = config.maxTimeToServerSound();
            NOTEBLOCK_SOUNDS_TO_CANCEL = new SelfExpiringHashMap<>((long) (config.maxTimeToServerSound() * 1000), 100);
            LOGGER.info("Max time to server sound changed to " + lastMaxTimeToServerSound);
        }

        if (!isEnabled()) return;
        if (world.isClientSide() && !player.isCreative() && !player.isSpectator()
                && world.getBlockState(pos).getBlock().getClass() == NoteBlock.class) {
            BlockState state = world.getBlockState(pos);

            if (Minecraft.getInstance().level != null &&
                    (state.getValue(INSTRUMENT).worksAboveNoteBlock() || world.getBlockState(pos.above()).isAir())) {
                ClientLevelInterface clientLevelInterface = ((ClientLevelInterface) Minecraft.getInstance().level);

                Holder<SoundEvent> registryEntry;
                float f;
                NoteBlockInstrument instrument = state.getValue(INSTRUMENT);
                if (instrument.isTunable()) {
                    int i = state.getValue(NOTE);
                    f = NoteBlock.getPitchFromNote(i);
                } else {
                    f = 1.0f;
                }

                if (instrument.hasCustomSound()) {
                    Identifier identifier = ((NoteblockInterface) state.getBlock()).clientSideNoteblocks$getCustomSoundPublic(world, pos);
                    if (identifier == null) {
                        return;
                    }
                    registryEntry = Holder.direct(SoundEvent.createVariableRangeEvent(identifier));
                } else {
                    registryEntry = instrument.getSoundEvent();
                }

                clientLevelInterface.clientSideNoteblocks$bypassedPlaySound(null, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, registryEntry, SoundSource.RECORDS, 3.0f, f, world.getRandom().nextLong());


                synchronized (NOTEBLOCK_SOUNDS_TO_CANCEL_LOCK) {
                    if (NOTEBLOCK_SOUNDS_TO_CANCEL.containsKey(pos)) {
                        NOTEBLOCK_SOUNDS_TO_CANCEL.get(pos).addAndGet(1);
                    } else {
                        NOTEBLOCK_SOUNDS_TO_CANCEL.put(pos, new AtomicInteger(1));
                    }
                }
            }


        }
    }
}

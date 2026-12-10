package me.dacubeking.clientsidenoteblocks.gametest;

import com.mojang.blaze3d.platform.InputConstants;
import me.dacubeking.clientsidenoteblocks.client.ClientSideNoteblocksClient;
import me.dacubeking.clientsidenoteblocks.gametest.SoundRecorder.Event;
import me.dacubeking.clientsidenoteblocks.gametest.SoundRecorder.Kind;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerConnection;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.BlockHitResult;

import java.lang.reflect.Field;
import java.util.List;

/**
 * Hits note blocks in a survival world and checks which sounds the client plays. Each scenario uses its own note
 * block, all within reach of the player.
 */
public class NoteBlockClientGameTest implements FabricClientGameTest {
    /**
     * Long enough for vanilla to play block hit sounds, short enough that the note block does not break.
     */
    private static final int ATTACK_TICKS = 10;
    private static final String HARP = "minecraft:block.note_block.harp";

    private ClientGameTestContext context;
    private TestServerContext server;
    private TestServerConnection connection;
    private int y;

    @Override
    public void runTest(ClientGameTestContext context) {
        this.context = context;
        try (TestSingleplayerContext singleplayer = context.worldBuilder().create()) {
            server = singleplayer.getServer();
            connection = singleplayer.getConnection();
            connection.waitForChunksRender();

            y = server.computeOnServer(s -> s.overworld().getHeight(Heightmap.Types.MOTION_BLOCKING, 0, 0));
            // The mod ignores creative and spectator players.
            server.runCommand("gamemode survival @a");
            server.runCommand("tp @a 0.5 " + y + " 0.5");

            playsNoteOnClient(new BlockPos(0, y, 3));
            playsHeadNoteWithBlockAbove(new BlockPos(2, y, 3));
            leavesSilencedNoteBlockAlone(new BlockPos(-2, y, 3));
            toggleKeyDisablesMod(new BlockPos(0, y, -3));
            cancelsServerNoteWithLatency(new BlockPos(3, y, 0));
            stopsWaitingAfterMaxTimeToServerSound(new BlockPos(-3, y, 0));
            playsExtraServerNotes(new BlockPos(2, y, -3));
            alwaysCancelsExtraServerNotesWhenEnabled(new BlockPos(-2, y, -3));
        }
    }

    private void playsNoteOnClient(BlockPos pos) {
        placeNoteBlock(pos);
        assertNotePlayedByClient(pos, HARP);
    }

    private void playsHeadNoteWithBlockAbove(BlockPos pos) {
        placeNoteBlock(pos);
        setBlock(pos.above(), "zombie_head");
        assertNotePlayedByClient(pos, "minecraft:block.note_block.imitate.zombie");
    }

    /**
     * Any block above a note block other than a head silences it, so the mod must not play a note or hide the hit
     * sounds.
     */
    private void leavesSilencedNoteBlockAlone(BlockPos pos) {
        placeNoteBlock(pos);
        setBlock(pos.above(), "stone");
        Attack attack = attack(pos);
        check(noteSounds(attack.all()).isEmpty(), "Expected no note from a note block with a block above it, got " + attack.all());
        check(hasHitSound(attack.all()), "Expected vanilla hit sounds on a note block with a block above it, got " + attack.all());
    }

    private void toggleKeyDisablesMod(BlockPos pos) {
        placeNoteBlock(pos);
        context.getInput().pressKey(InputConstants.KEY_LBRACKET);
        check(!context.computeOnClient(mc -> ClientSideNoteblocksClient.isEnabled()), "Expected the toggle key to disable the mod");

        // While disabled, only the server's note plays, after the round trip.
        Attack attack = attack(pos);
        check(noteSounds(attack.afterFirstTick()).isEmpty(), "Expected no client-side note while disabled, got " + attack.afterFirstTick());
        check(noteSounds(attack.all()).equals(List.of(new Event(Kind.FROM_SERVER, HARP, pos), new Event(Kind.PLAYED, HARP, pos))),
                "Expected the server's note to play while disabled, got " + attack.all());
        check(hasHitSound(attack.all()), "Expected vanilla hit sounds while disabled, got " + attack.all());

        context.getInput().pressKey(InputConstants.KEY_LBRACKET);
        check(context.computeOnClient(mc -> ClientSideNoteblocksClient.isEnabled()), "Expected the toggle key to enable the mod again");
    }

    private void cancelsServerNoteWithLatency(BlockPos pos) {
        placeNoteBlock(pos);
        setLatency(300);
        try {
            assertNotePlayedByClient(pos, HARP);
        } finally {
            setLatency(0);
        }
    }

    /**
     * When the server's note arrives after maxTimeToServerSound, the mod has stopped expecting it and lets it play.
     */
    private void stopsWaitingAfterMaxTimeToServerSound(BlockPos pos) {
        placeNoteBlock(pos);
        setSetting("maxTimeToServerSound", 0.1);
        setLatency(500);
        try {
            Attack attack = attack(pos);
            check(attack.all().equals(List.of(
                            new Event(Kind.PLAYED, HARP, pos),
                            new Event(Kind.FROM_SERVER, HARP, pos),
                            new Event(Kind.PLAYED, HARP, pos))),
                    "Expected the server's note to play when it arrives after maxTimeToServerSound, got " + attack.all());
        } finally {
            setLatency(0);
            setSetting("maxTimeToServerSound", 5.0);
        }
    }

    /**
     * Notes the server plays beyond the ones the player caused, such as another player hitting the same note block,
     * play by default.
     */
    private void playsExtraServerNotes(BlockPos pos) {
        placeNoteBlock(pos);
        assertNotePlayedByClient(pos, HARP);
        List<Event> extra = playServerNote(pos);
        check(extra.equals(List.of(new Event(Kind.FROM_SERVER, HARP, pos), new Event(Kind.PLAYED, HARP, pos))),
                "Expected an extra server note to play, got " + extra);
    }

    private void alwaysCancelsExtraServerNotesWhenEnabled(BlockPos pos) {
        placeNoteBlock(pos);
        setSetting("alwaysCancelPlayedNoteblockServerSounds", true);
        try {
            assertNotePlayedByClient(pos, HARP);
            List<Event> extra = playServerNote(pos);
            check(extra.equals(List.of(new Event(Kind.FROM_SERVER, HARP, pos))),
                    "Expected alwaysCancelPlayedNoteblockServerSounds to cancel an extra server note, got " + extra);
        } finally {
            setSetting("alwaysCancelPlayedNoteblockServerSounds", false);
        }
    }

    /**
     * Checks that hitting the note block plays its sound on the client in the same tick, and that the server's copy of
     * the sound and the block hit sounds are cancelled.
     */
    private void assertNotePlayedByClient(BlockPos pos, String sound) {
        Attack attack = attack(pos);
        Event played = new Event(Kind.PLAYED, sound, pos);
        check(attack.afterFirstTick().equals(List.of(played)),
                "Expected only " + sound + " to play in the tick the note block at " + pos + " was hit, got " + attack.afterFirstTick());
        check(attack.all().equals(List.of(played, new Event(Kind.FROM_SERVER, sound, pos))),
                "Expected the server's " + sound + " at " + pos + " to be cancelled and no hit sounds to play, got " + attack.all());
    }

    /**
     * @param afterFirstTick sounds at the block after the tick the attack started in, before the server could respond
     * @param all            sounds at the block once the attack has finished and the server's packets have arrived
     */
    private record Attack(List<Event> afterFirstTick, List<Event> all) {
    }

    private Attack attack(BlockPos pos) {
        context.getInput().lookAt(pos);
        context.waitTick();
        check(context.computeOnClient(mc -> mc.hitResult instanceof BlockHitResult hit && hit.getBlockPos().equals(pos)),
                "Expected the player to be looking at " + pos);

        SoundRecorder.clear();
        context.getInput().holdKey(options -> options.keyAttack);
        context.waitTick();
        List<Event> afterFirstTick = SoundRecorder.at(pos);
        context.waitTicks(ATTACK_TICKS - 1);
        context.getInput().releaseKey(options -> options.keyAttack);

        connection.waitForServerboundPackets();
        connection.waitForClientboundPackets();
        context.waitTick();
        return new Attack(afterFirstTick, SoundRecorder.at(pos));
    }

    /**
     * Makes the server play the note block without the player hitting it, and returns the sounds at the block.
     */
    private List<Event> playServerNote(BlockPos pos) {
        SoundRecorder.clear();
        server.runOnServer(s -> s.overworld().blockEvent(pos, Blocks.NOTE_BLOCK, 0, 0));
        context.waitTick();
        connection.waitForClientboundPackets();
        context.waitTick();
        return SoundRecorder.at(pos);
    }

    private void placeNoteBlock(BlockPos pos) {
        setBlock(pos, "note_block");
        connection.waitForClientboundPackets();
    }

    private void setBlock(BlockPos pos, String block) {
        server.runCommand("setblock " + pos.getX() + " " + pos.getY() + " " + pos.getZ() + " " + block);
        connection.waitForClientboundPackets();
    }

    private void setLatency(long millis) {
        // Let packets already delayed arrive first, so lowering the delay cannot reorder them.
        connection.waitForClientboundPackets();
        context.runOnClient(mc -> LatencySimulator.set(mc.getConnection().getConnection(), millis));
    }

    /**
     * Changes a field of the loaded settings, as if it had been changed in the config screen.
     */
    private void setSetting(String name, Object value) {
        context.runOnClient(mc -> {
            try {
                Field field = ClientSideNoteblocksClient.config.getClass().getDeclaredField(name);
                field.setAccessible(true);
                field.set(ClientSideNoteblocksClient.config, value);
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("Cannot set setting " + name, e);
            }
        });
    }

    private static List<Event> noteSounds(List<Event> events) {
        return events.stream().filter(Event::isNoteBlockSound).toList();
    }

    private static boolean hasHitSound(List<Event> events) {
        return events.stream().anyMatch(event -> event.kind() == Kind.PLAYED && event.sound().endsWith(".hit"));
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}

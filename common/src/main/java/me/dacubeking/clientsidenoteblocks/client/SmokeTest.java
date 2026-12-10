package me.dacubeking.clientsidenoteblocks.client;

import me.dacubeking.clientsidenoteblocks.mixininterfaces.ClientLevelInterface;
import me.dacubeking.clientsidenoteblocks.mixininterfaces.NoteblockInterface;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.world.level.block.NoteBlock;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * A launch check for loaders without a client test framework. When the {@code clientsidenoteblocks.smokeTest} system
 * property is true, the game checks that the mod is set up once it has finished loading, then quits. A failed check
 * crashes the game, so the process exits with an error. Does nothing otherwise.
 *
 * <p>Run it with {@code ./gradlew :neoforge:runClient :forge:runClient -PsmokeTest}.
 */
public final class SmokeTest {
    static final boolean ENABLED = Boolean.getBoolean("clientsidenoteblocks.smokeTest");

    /**
     * Fail rather than hang if the game never finishes loading.
     */
    private static final int TIMEOUT_TICKS = 20 * 60 * 5;

    private static int ticks;
    private static boolean done;

    private SmokeTest() {
    }

    static void onEndClientTick(Minecraft client) {
        if (done) {
            return;
        }
        if (!client.isGameLoadFinished() || client.gui.screen() == null) {
            if (++ticks > TIMEOUT_TICKS) {
                throw new IllegalStateException("ClientSideNoteblocks smoke test failed: the game did not finish loading");
            }
            return;
        }
        done = true;

        List<String> failures = new ArrayList<>();
        if (ClientSideNoteblocksClient.config == null) {
            failures.add("settings were not loaded");
        }
        if (!Arrays.asList(client.options.keyMappings).contains(ClientSideNoteblocksClient.toggleKeybind)) {
            failures.add("the toggle key mapping is not registered");
        }
        // Loading the classes applies the mixins. An injection that finds no target throws here.
        if (!ClientLevelInterface.class.isAssignableFrom(ClientLevel.class)) {
            failures.add("ClientLevelMixin was not applied");
        }
        if (!NoteblockInterface.class.isAssignableFrom(NoteBlock.class)) {
            failures.add("NoteblockMixin was not applied");
        }
        if (Arrays.stream(MultiPlayerGameMode.class.getDeclaredMethods())
                .noneMatch(method -> method.getName().contains("clientSideNoteblocks$attackBlock"))) {
            failures.add("MultiPlayerGameModeMixin was not applied");
        }

        if (!failures.isEmpty()) {
            throw new IllegalStateException("ClientSideNoteblocks smoke test failed: " + String.join("; ", failures));
        }
        ClientSideNoteblocksClient.LOGGER.info("ClientSideNoteblocks smoke test passed");
        client.stop();
    }
}

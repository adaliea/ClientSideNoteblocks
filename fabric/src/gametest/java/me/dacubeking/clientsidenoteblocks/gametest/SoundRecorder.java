package me.dacubeking.clientsidenoteblocks.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Records sounds in the order the client saw them, so tests can check which sounds played and whether the note block
 * sound played before the server's copy arrived.
 */
public final class SoundRecorder {
    public enum Kind {
        /** The client started playing a sound. */
        PLAYED,
        /** The client received a sound from the server. It may still be cancelled before it is played. */
        FROM_SERVER
    }

    public record Event(Kind kind, String sound, BlockPos pos) {
        public boolean isNoteBlockSound() {
            return sound.startsWith("minecraft:block.note_block.");
        }

        @Override
        public String toString() {
            return kind + " " + sound;
        }
    }

    private static final List<Event> EVENTS = new CopyOnWriteArrayList<>();

    private SoundRecorder() {
    }

    public static void record(Kind kind, Identifier sound, double x, double y, double z) {
        EVENTS.add(new Event(kind, sound.toString(), BlockPos.containing(x, y, z)));
    }

    public static void clear() {
        EVENTS.clear();
    }

    /**
     * The events for sounds at the given block, oldest first.
     */
    public static List<Event> at(BlockPos pos) {
        return EVENTS.stream().filter(event -> event.pos().equals(pos)).toList();
    }
}

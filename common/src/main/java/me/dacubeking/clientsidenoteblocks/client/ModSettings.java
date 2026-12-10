package me.dacubeking.clientsidenoteblocks.client;

/**
 * The settings the mod reads at runtime. Kept free of Cloth Config types so that the common code also loads on
 * loaders where Cloth Config is unavailable.
 */
public interface ModSettings {
    boolean debug();

    boolean enabled();

    void setEnabled(boolean enabled);

    boolean alwaysCancelPlayedNoteblockServerSounds();

    double maxTimeToServerSound();
}

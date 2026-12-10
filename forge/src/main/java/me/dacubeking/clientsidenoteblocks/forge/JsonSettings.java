package me.dacubeking.clientsidenoteblocks.forge;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import me.dacubeking.clientsidenoteblocks.client.ClientSideNoteblocksClient;
import me.dacubeking.clientsidenoteblocks.client.ModSettings;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Settings for loaders without Cloth Config. Reads and writes the same {@code config/clientsidenoteblocks.json} as
 * the Cloth Config backed ModConfig, so the file can be edited by hand or shared between loaders.
 */
final class JsonSettings implements ModSettings {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private boolean debug = false;
    private boolean enabled = true;
    private boolean alwaysCancelPlayedNoteblockServerSounds = false;
    private double maxTimeToServerSound = 5.0;

    static JsonSettings load(Path path) {
        JsonSettings settings = null;
        if (Files.exists(path)) {
            try (Reader reader = Files.newBufferedReader(path)) {
                settings = GSON.fromJson(reader, JsonSettings.class);
            } catch (IOException | JsonParseException e) {
                ClientSideNoteblocksClient.LOGGER.warning("Could not read " + path + ", using default settings: " + e);
                return new JsonSettings();
            }
        }
        if (settings == null) {
            settings = new JsonSettings();
        }
        // Write back so that a new file, or options added since it was written, show up for editing.
        try {
            Files.createDirectories(path.getParent());
            try (Writer writer = Files.newBufferedWriter(path)) {
                GSON.toJson(settings, writer);
            }
        } catch (IOException e) {
            ClientSideNoteblocksClient.LOGGER.warning("Could not write " + path + ": " + e);
        }
        return settings;
    }

    @Override
    public boolean debug() {
        return debug;
    }

    @Override
    public boolean enabled() {
        return enabled;
    }

    @Override
    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    @Override
    public boolean alwaysCancelPlayedNoteblockServerSounds() {
        return alwaysCancelPlayedNoteblockServerSounds;
    }

    @Override
    public double maxTimeToServerSound() {
        return maxTimeToServerSound;
    }
}

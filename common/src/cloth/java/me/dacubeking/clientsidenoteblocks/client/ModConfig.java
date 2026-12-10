package me.dacubeking.clientsidenoteblocks.client;

import me.shedaniel.autoconfig.ConfigData;
import me.shedaniel.autoconfig.annotation.Config;
import me.shedaniel.autoconfig.annotation.ConfigEntry;

/**
 * Cloth Config backed settings, stored in {@code config/clientsidenoteblocks.json}. Only compiled into the loaders
 * that ship Cloth Config (Fabric and NeoForge); other loaders must keep the same JSON layout.
 */
@Config(name = "clientsidenoteblocks")
public class ModConfig implements ConfigData, ModSettings {

    @ConfigEntry.Gui.Tooltip
    boolean debug = false;

    @ConfigEntry.Gui.Tooltip
    boolean enabled = true;

    @ConfigEntry.Gui.Tooltip
    boolean alwaysCancelPlayedNoteblockServerSounds = false;

    @ConfigEntry.Gui.Tooltip
    double maxTimeToServerSound = 5.0;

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

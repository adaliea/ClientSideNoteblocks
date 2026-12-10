package me.dacubeking.clientsidenoteblocks.fabric;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import me.dacubeking.clientsidenoteblocks.client.ModConfig;
import me.shedaniel.autoconfig.AutoConfigClient;

public class ModMenu implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory()
    {
        return parent -> AutoConfigClient
                .getConfigScreen(ModConfig.class, parent).get();
    }
}

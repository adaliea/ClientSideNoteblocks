package me.dacubeking.clientsidenoteblocks.fabric;

import me.dacubeking.clientsidenoteblocks.client.ClientSideNoteblocksClient;
import me.dacubeking.clientsidenoteblocks.client.ModConfig;
import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.autoconfig.serializer.GsonConfigSerializer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;

@Environment(EnvType.CLIENT)
public class ClientSideNoteblocksFabric implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        AutoConfig.register(ModConfig.class, GsonConfigSerializer::new);
        ClientSideNoteblocksClient.init(AutoConfig.getConfigHolder(ModConfig.class).getConfig());

        KeyMapping.Category category = KeyMapping.Category.register(ClientSideNoteblocksClient.KEYBIND_CATEGORY_ID);
        KeyMappingHelper.registerKeyMapping(ClientSideNoteblocksClient.createToggleKeybind(category));

        ClientTickEvents.END_CLIENT_TICK.register(ClientSideNoteblocksClient::onEndClientTick);
    }
}

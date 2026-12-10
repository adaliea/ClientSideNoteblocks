package me.dacubeking.clientsidenoteblocks.forge;

import me.dacubeking.clientsidenoteblocks.client.ClientSideNoteblocksClient;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.fml.loading.FMLPaths;

final class ForgeClient {
    private ForgeClient() {
    }

    static void init() {
        ClientSideNoteblocksClient.init(JsonSettings.load(FMLPaths.CONFIGDIR.get().resolve("clientsidenoteblocks.json")));

        RegisterKeyMappingsEvent.BUS.addListener(event -> {
            KeyMapping.Category category = KeyMapping.Category.register(ClientSideNoteblocksClient.KEYBIND_CATEGORY_ID);
            event.register(ClientSideNoteblocksClient.createToggleKeybind(category));
        });

        TickEvent.ClientTickEvent.Post.BUS.addListener(event -> ClientSideNoteblocksClient.onEndClientTick(Minecraft.getInstance()));
    }
}

package me.dacubeking.clientsidenoteblocks.neoforge;

import me.dacubeking.clientsidenoteblocks.client.ClientSideNoteblocksClient;
import me.dacubeking.clientsidenoteblocks.client.ModConfig;
import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.autoconfig.AutoConfigClient;
import me.shedaniel.autoconfig.serializer.GsonConfigSerializer;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;

@Mod(value = "clientsidenoteblocks", dist = Dist.CLIENT)
public class ClientSideNoteblocksNeoForge {
    public ClientSideNoteblocksNeoForge(IEventBus modBus, ModContainer container) {
        AutoConfig.register(ModConfig.class, GsonConfigSerializer::new);
        ClientSideNoteblocksClient.init(AutoConfig.getConfigHolder(ModConfig.class).getConfig());

        container.registerExtensionPoint(IConfigScreenFactory.class,
                (mod, parent) -> AutoConfigClient.getConfigScreen(ModConfig.class, parent).get());

        modBus.addListener(RegisterKeyMappingsEvent.class, event -> {
            KeyMapping.Category category = new KeyMapping.Category(ClientSideNoteblocksClient.KEYBIND_CATEGORY_ID);
            event.registerCategory(category);
            event.register(ClientSideNoteblocksClient.createToggleKeybind(category));
        });

        NeoForge.EVENT_BUS.addListener(ClientTickEvent.Post.class,
                event -> ClientSideNoteblocksClient.onEndClientTick(Minecraft.getInstance()));
    }
}

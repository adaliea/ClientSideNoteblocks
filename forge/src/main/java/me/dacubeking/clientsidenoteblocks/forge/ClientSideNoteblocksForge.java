package me.dacubeking.clientsidenoteblocks.forge;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;

@Mod("clientsidenoteblocks")
public final class ClientSideNoteblocksForge {
    public ClientSideNoteblocksForge(FMLJavaModLoadingContext context) {
        // Forge has no client-only @Mod, so keep client classes from loading on a dedicated server.
        if (FMLEnvironment.dist == Dist.CLIENT) {
            ForgeClient.init();
        }
    }
}

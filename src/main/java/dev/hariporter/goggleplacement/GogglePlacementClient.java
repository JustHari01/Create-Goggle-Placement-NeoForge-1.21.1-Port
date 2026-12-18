package dev.hariporter.goggleplacement;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

@Mod(value=GogglePlacementClient.MOD_ID,dist=Dist.CLIENT)
public final class GogglePlacementClient {
    public static final String MOD_ID="goggleplacementneo";
    public GogglePlacementClient(ModContainer container){
        container.registerConfig(ModConfig.Type.CLIENT,ClientPlacementConfig.SPEC,MOD_ID+"-client.toml");
        container.registerExtensionPoint(IConfigScreenFactory.class,ConfigurationScreen::new);
    }
}

package com.lester.lifesystem;

import com.lester.lifesystem.command.CommandRegalarVidas;
import com.lester.lifesystem.command.CommandVidasAdmin;
import com.lester.lifesystem.handler.PlayerEventHandler;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerStartingEvent;
import net.minecraftforge.fml.common.network.NetworkCheckHandler;
import net.minecraftforge.fml.relauncher.Side;

import java.util.Map;

@Mod(modid = LifeSystemMod.MODID, name = "Sistema de Vidas", version = "1.0.0", acceptableRemoteVersions = "*")
public class LifeSystemMod {

    public static final String MODID = "lifesystem";

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        LifeSystemConfig.load(event.getSuggestedConfigurationFile());
        MinecraftForge.EVENT_BUS.register(new PlayerEventHandler());
    }

    @Mod.EventHandler
    public void serverStarting(FMLServerStartingEvent event) {
        event.registerServerCommand(new CommandRegalarVidas());
        event.registerServerCommand(new CommandVidasAdmin());
    }

    /**
     * Este mod solo hace falta instalarlo en el servidor. Esta comprobación
     * le dice a Forge que no exija el mismo mod en el lado contrario de la
     * conexión, así que los jugadores no necesitan tener este jar en su
     * carpeta de mods (sí necesitan el mismo Forge 1.12.2, eso es aparte).
     */
    @NetworkCheckHandler
    public boolean checkModLists(Map<String, String> modList, Side side) {
        return true;
    }
}

package com.lester.lifesystem;

import com.lester.lifesystem.data.LivesSavedData;
import com.lester.lifesystem.util.ChatUtil;
import com.lester.lifesystem.util.TabDisplay;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.GameType;
import net.minecraft.world.WorldServer;
import net.minecraft.world.storage.MapStorage;
import net.minecraftforge.common.DimensionManager;

import java.util.UUID;

/**
 * Punto único por donde pasa cualquier cambio de vidas. Así nos aseguramos
 * de que el Tab y el modo de juego siempre queden coherentes con el valor
 * guardado, sea cual sea el comando o evento que lo haya provocado.
 */
public final class LivesManager {

    private LivesManager() {
    }

    private static LivesSavedData getData(MinecraftServer server) {
        // DimensionManager.getWorld(0) es la forma clásica y segura de
        // obtener el overworld en Forge 1.12.2, sea cual sea la API exacta
        // que tenga MinecraftServer en este build.
        WorldServer overworld = DimensionManager.getWorld(0);
        MapStorage storage = overworld.getPerWorldStorage();
        LivesSavedData data = (LivesSavedData) storage.getOrLoadData(LivesSavedData.class, LivesSavedData.DATA_NAME);
        if (data == null) {
            data = new LivesSavedData();
            storage.setData(LivesSavedData.DATA_NAME, data);
        }
        return data;
    }

    public static int getLives(MinecraftServer server, UUID uuid) {
        return getData(server).getLives(uuid, LifeSystemConfig.getDefaultLives());
    }

    /** EntityPlayerMP no tiene un getServer() directo en esta versión; lo sacamos del WorldServer en que está. */
    public static MinecraftServer getServer(EntityPlayerMP player) {
        return player.getServerWorld().getMinecraftServer();
    }

    public static int getLives(EntityPlayerMP player) {
        return getLives(getServer(player), player.getUniqueID());
    }

    /**
     * Se llama cuando un jugador se conecta. Si es la primera vez que lo
     * vemos, le asigna las vidas iniciales configuradas. En cualquier caso,
     * refresca su entrada en el Tab (los equipos de scoreboard no siempre
     * sobreviven a un reinicio del servidor de la misma forma, así que es
     * más seguro reponerlo en cada conexión).
     */
    public static void onPlayerJoin(EntityPlayerMP player) {
        MinecraftServer server = getServer(player);
        LivesSavedData data = getData(server);
        UUID uuid = player.getUniqueID();
        if (!data.hasEntry(uuid)) {
            data.setLives(uuid, LifeSystemConfig.getDefaultLives());
        }
        TabDisplay.update(player, data.getLives(uuid, LifeSystemConfig.getDefaultLives()));
    }

    /**
     * Cambia las vidas de un jugador al valor indicado. Actualiza el Tab y,
     * si el jugador estaba en modo espectador (vidas negativas) y el nuevo
     * valor ya no lo es, lo revive automáticamente a modo supervivencia y
     * avisa a todo el servidor. Esto cubre tanto el comando de regalar
     * vidas como cualquier comando de administrador que suba las vidas de
     * alguien que estaba en espectador.
     */
    public static void setLives(EntityPlayerMP player, int newValue) {
        MinecraftServer server = getServer(player);
        LivesSavedData data = getData(server);
        int oldValue = data.getLives(player.getUniqueID(), LifeSystemConfig.getDefaultLives());
        data.setLives(player.getUniqueID(), newValue);
        TabDisplay.update(player, newValue);

        boolean estabaEnEspectador = oldValue < 0;
        if (estabaEnEspectador && newValue >= 0 && player.interactionManager.getGameType() == GameType.SPECTATOR) {
            player.setGameType(GameType.SURVIVAL);
            ChatUtil.broadcastRevive(server, player.getName() + " ha vuelto a la partida. Le quedan " + newValue + " vidas.");
        }
    }

    public static void addLives(EntityPlayerMP player, int delta) {
        setLives(player, getLives(player) + delta);
    }

    /**
     * Se llama desde el manejador de PlayerRespawnEvent, justo cuando el
     * jugador respawnea tras morir de verdad (no al volver del End). Resta
     * una vida, avisa por chat con el tono adecuado y, si corresponde, lo
     * pasa a modo espectador.
     */
    public static void onDeathRespawn(EntityPlayerMP player) {
        MinecraftServer server = getServer(player);
        int nuevo = getLives(player) - 1;
        setLives(player, nuevo);

        String nombre = player.getName();
        if (nuevo <= -1) {
            player.setGameType(GameType.SPECTATOR);
            ChatUtil.broadcastGrave(server, nombre + " se ha quedado sin vidas y ha muerto definitivamente. Ahora es espectador.");
        } else if (nuevo == 0) {
            ChatUtil.broadcastGrave(server, nombre + " se ha quedado sin vidas restantes. Si muere de nuevo, sera definitivo.");
        } else if (nuevo == 1) {
            ChatUtil.broadcastGrave(server, "A " + nombre + " le queda 1 sola vida.");
        } else {
            ChatUtil.broadcast(server, "A " + nombre + " le quedan " + nuevo + " vidas restantes.");
        }
    }
}

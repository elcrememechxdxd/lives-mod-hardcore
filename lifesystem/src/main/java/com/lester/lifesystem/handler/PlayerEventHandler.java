package com.lester.lifesystem.handler;

import com.lester.lifesystem.LivesManager;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent;

public class PlayerEventHandler {

    @SubscribeEvent
    public void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.player instanceof EntityPlayerMP) {
            LivesManager.onPlayerJoin((EntityPlayerMP) event.player);
        }
    }

    @SubscribeEvent
    public void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        // NOTA DE COMPILACIÓN: si "isEndConquered()" no existe en tu versión
        // exacta de Forge 1.12.2, prueba con el campo "endConquered" en su
        // lugar (event.endConquered); según el build de Forge, se expone de
        // una forma u otra. El resto del código no cambia.
        if (event.isEndConquered()) {
            return;
        }
        if (event.player instanceof EntityPlayerMP) {
            LivesManager.onDeathRespawn((EntityPlayerMP) event.player);
        }
    }
}

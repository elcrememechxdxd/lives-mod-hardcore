package com.lester.lifesystem.command;

import com.lester.lifesystem.LifeSystemConfig;
import com.lester.lifesystem.LivesManager;
import com.lester.lifesystem.util.ChatUtil;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;

import java.util.List;

/**
 * /vidasadmin defecto <cantidad>              -> vidas iniciales para jugadores nuevos
 * /vidasadmin agregar <jugador> <cantidad>    -> suma vidas a un jugador
 * /vidasadmin quitar <jugador> <cantidad>     -> resta vidas a un jugador
 * /vidasadmin fijar <jugador> <cantidad>      -> fija las vidas exactas de un jugador
 * /vidasadmin fijartodos <cantidad>           -> fija las vidas de todos los jugadores conectados
 *
 * Requiere permisos de operador (nivel 2). Los jugadores normales no
 * pueden usar este comando; para ellos solo existe /regalarvidas.
 */
public class CommandVidasAdmin extends CommandBase {

    @Override
    public String getName() {
        return "vidasadmin";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return "/vidasadmin <defecto|agregar|quitar|fijar|fijartodos> ...";
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        if (args.length == 0) {
            throw new CommandException(getUsage(sender));
        }
        String sub = args[0];

        switch (sub) {
            case "defecto": {
                if (args.length != 2) throw new CommandException("/vidasadmin defecto <cantidad>");
                int cantidad = parseInt(sender, args[1]);
                LifeSystemConfig.setDefaultLives(cantidad);
                ChatUtil.info(sender, "Las vidas iniciales para jugadores nuevos ahora son " + cantidad + ".");
                break;
            }
            case "agregar": {
                if (args.length != 3) throw new CommandException("/vidasadmin agregar <jugador> <cantidad>");
                EntityPlayerMP objetivo = CommandBase.getPlayer(server, sender, args[1]);
                int cantidad = parseInt(sender, args[2]);
                LivesManager.addLives(objetivo, cantidad);
                ChatUtil.info(sender, objetivo.getName() + " ahora tiene " + LivesManager.getLives(objetivo) + " vidas.");
                break;
            }
            case "quitar": {
                if (args.length != 3) throw new CommandException("/vidasadmin quitar <jugador> <cantidad>");
                EntityPlayerMP objetivo = CommandBase.getPlayer(server, sender, args[1]);
                int cantidad = parseInt(sender, args[2]);
                LivesManager.addLives(objetivo, -cantidad);
                ChatUtil.info(sender, objetivo.getName() + " ahora tiene " + LivesManager.getLives(objetivo) + " vidas.");
                break;
            }
            case "fijar": {
                if (args.length != 3) throw new CommandException("/vidasadmin fijar <jugador> <cantidad>");
                EntityPlayerMP objetivo = CommandBase.getPlayer(server, sender, args[1]);
                int cantidad = parseInt(sender, args[2]);
                LivesManager.setLives(objetivo, cantidad);
                ChatUtil.info(sender, objetivo.getName() + " ahora tiene " + cantidad + " vidas.");
                break;
            }
            case "fijartodos": {
                if (args.length != 2) throw new CommandException("/vidasadmin fijartodos <cantidad>");
                int cantidad = parseInt(sender, args[1]);
                List<EntityPlayerMP> jugadores = server.getPlayerList().getPlayers();
                for (EntityPlayerMP jugador : jugadores) {
                    LivesManager.setLives(jugador, cantidad);
                }
                ChatUtil.info(sender, "Se han fijado " + cantidad + " vidas para los " + jugadores.size() + " jugadores conectados.");
                break;
            }
            default:
                throw new CommandException(getUsage(sender));
        }
    }

    private int parseInt(ICommandSender sender, String value) throws CommandException {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new CommandException("\"" + value + "\" no es un número válido.");
        }
    }
}

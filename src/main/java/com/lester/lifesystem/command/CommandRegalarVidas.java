package com.lester.lifesystem.command;

import com.lester.lifesystem.LivesManager;
import com.lester.lifesystem.util.ChatUtil;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;

/**
 * /regalarvidas <jugador> <cantidad>
 *
 * Cualquier jugador puede usarlo. Resta "cantidad" de sus propias vidas y
 * se las suma al jugador indicado. No se puede regalar más de lo que se
 * tiene, ni 0, ni cantidades negativas, ni a uno mismo.
 */
public class CommandRegalarVidas extends CommandBase {

    @Override
    public String getName() {
        return "regalarvidas";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0; // cualquier jugador puede usarlo
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return "/regalarvidas <jugador> <cantidad>";
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        if (!(sender instanceof EntityPlayerMP)) {
            ChatUtil.error(sender, "Solo un jugador puede regalar vidas.");
            return;
        }
        if (args.length != 2) {
            throw new CommandException(getUsage(sender));
        }

        EntityPlayerMP remitente = (EntityPlayerMP) sender;
        EntityPlayerMP objetivo = CommandBase.getPlayer(server, sender, args[0]);

        int cantidad;
        try {
            cantidad = Integer.parseInt(args[1]);
        } catch (NumberFormatException e) {
            ChatUtil.error(sender, "La cantidad tiene que ser un número.");
            return;
        }

        if (cantidad <= 0) {
            ChatUtil.error(sender, "La cantidad tiene que ser mayor que 0.");
            return;
        }
        if (objetivo.getUniqueID().equals(remitente.getUniqueID())) {
            ChatUtil.error(sender, "No puedes regalarte vidas a ti mismo.");
            return;
        }

        int vidasRemitente = LivesManager.getLives(remitente);
        if (vidasRemitente < cantidad) {
            ChatUtil.error(sender, "No tienes suficientes vidas. Tienes " + vidasRemitente + ".");
            return;
        }

        LivesManager.setLives(remitente, vidasRemitente - cantidad);
        LivesManager.addLives(objetivo, cantidad);

        server.getPlayerList().sendMessage(new TextComponentString(
                TextFormatting.GOLD + remitente.getName() + " le ha regalado " + cantidad
                        + " vida(s) a " + objetivo.getName() + "."));
    }
}

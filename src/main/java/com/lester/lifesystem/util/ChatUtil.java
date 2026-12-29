package com.lester.lifesystem.util;

import net.minecraft.command.ICommandSender;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;

public final class ChatUtil {

    private ChatUtil() {
    }

    /** Mensaje normal (vidas restantes tras respawnear). Rojo simple. */
    public static void broadcast(MinecraftServer server, String message) {
        ITextComponent component = new TextComponentString(TextFormatting.RED + message);
        server.getPlayerList().sendMessage(component);
    }

    /** Mensaje grave (1 vida, 0 vidas, muerte definitiva). Rojo + negrita + mayúsculas. */
    public static void broadcastGrave(MinecraftServer server, String message) {
        ITextComponent component = new TextComponentString(
                "" + TextFormatting.DARK_RED + TextFormatting.BOLD + message.toUpperCase());
        server.getPlayerList().sendMessage(component);
    }

    /** Mensaje de revivir. Verde para distinguirlo claramente de los avisos de muerte. */
    public static void broadcastRevive(MinecraftServer server, String message) {
        ITextComponent component = new TextComponentString(
                "" + TextFormatting.GREEN + TextFormatting.BOLD + message);
        server.getPlayerList().sendMessage(component);
    }

    /** Mensaje de error privado, solo para quien ejecutó el comando. */
    public static void error(ICommandSender sender, String message) {
        sender.sendMessage(new TextComponentString(TextFormatting.RED + message));
    }

    /** Mensaje informativo privado, solo para quien ejecutó el comando. */
    public static void info(ICommandSender sender, String message) {
        sender.sendMessage(new TextComponentString(TextFormatting.YELLOW + message));
    }
}

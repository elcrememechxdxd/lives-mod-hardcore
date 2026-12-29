package com.lester.lifesystem.util;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.util.text.TextFormatting;

/**
 * Pone, al lado del nombre de cada jugador en la lista de Tab, un corazón
 * rojo seguido del número de vidas. Se hace con equipos de scoreboard
 * (vanilla), así que no hace falta ningún mod en el cliente para verlo.
 *
 * Cada valor de vidas usa su propio equipo (por ejemplo "jv5" para 5
 * vidas, "jv-1" para -1). El jugador solo puede estar en un equipo de
 * estos a la vez; al cambiar de vidas lo movemos al equipo correcto.
 */
public final class TabDisplay {

    private static final String PREFIX = "jv";

    private TabDisplay() {
    }

    public static void update(EntityPlayerMP player, int lives) {
        Scoreboard scoreboard = player.getServerWorld().getScoreboard();
        String teamName = PREFIX + lives;
        // El nombre de un equipo de scoreboard no puede pasar de 16 caracteres.
        if (teamName.length() > 16) {
            teamName = teamName.substring(0, 16);
        }

        ScorePlayerTeam team = scoreboard.getTeam(teamName);
        if (team == null) {
            team = scoreboard.createTeam(teamName);
            team.setPrefix(TextFormatting.RED + "\u2764" + lives + " " + TextFormatting.RESET);
        }

        String playerName = player.getName();
        ScorePlayerTeam current = scoreboard.getPlayersTeam(playerName);
        if (current != team) {
            if (current != null) {
                scoreboard.removePlayerFromTeam(playerName, current);
            }
            scoreboard.addPlayerToTeam(playerName, teamName);
        }
    }
}

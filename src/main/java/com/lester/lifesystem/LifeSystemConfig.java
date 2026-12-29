package com.lester.lifesystem;

import net.minecraftforge.common.config.Configuration;

import java.io.File;

/**
 * Configuración del mod. Por ahora solo guarda las vidas iniciales con las
 * que empieza un jugador que se conecta por primera vez. Se puede cambiar
 * en caliente con el comando de administrador "/vidasadmin defecto <n>",
 * que llama a setDefaultLives() y guarda el archivo.
 */
public class LifeSystemConfig {

    private static Configuration config;
    private static int defaultLives = 10;

    public static void load(File configFile) {
        config = new Configuration(configFile);
        config.load();
        defaultLives = config.getInt(
                "vidasIniciales",
                Configuration.CATEGORY_GENERAL,
                10,
                0,
                1000,
                "Cantidad de vidas con la que empieza un jugador nuevo que nunca se ha conectado antes."
        );
        if (config.hasChanged()) {
            config.save();
        }
    }

    public static int getDefaultLives() {
        return defaultLives;
    }

    public static void setDefaultLives(int value) {
        defaultLives = value;
        config.get(Configuration.CATEGORY_GENERAL, "vidasIniciales", 10).set(value);
        config.save();
    }
}

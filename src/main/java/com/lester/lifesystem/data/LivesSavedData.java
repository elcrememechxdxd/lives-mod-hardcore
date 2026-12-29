package com.lester.lifesystem.data;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.world.storage.WorldSavedData;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Guarda cuántas vidas tiene cada jugador. Se guarda dentro de los datos
 * del mundo (overworld), así que persiste entre reinicios del servidor y
 * funciona igual en modo offline/no premium porque usamos el UUID que
 * Minecraft ya le asigna a cada jugador (en offline es un UUID derivado
 * del nombre, pero sigue siendo único y estable para ese nombre).
 */
public class LivesSavedData extends WorldSavedData {

    public static final String DATA_NAME = "lifesystem_lives";

    // UUID del jugador -> vidas restantes (puede ser negativo: -1 significa
    // "ya está en modo espectador por haber muerto con 0 vidas").
    private final Map<UUID, Integer> lives = new HashMap<>();

    public LivesSavedData() {
        super(DATA_NAME);
    }

    public LivesSavedData(String name) {
        super(name);
    }

    public boolean hasEntry(UUID uuid) {
        return lives.containsKey(uuid);
    }

    public int getLives(UUID uuid, int defaultValue) {
        Integer v = lives.get(uuid);
        return v == null ? defaultValue : v;
    }

    public void setLives(UUID uuid, int value) {
        lives.put(uuid, value);
        this.markDirty();
    }

    @Override
    public void readFromNBT(NBTTagCompound nbt) {
        lives.clear();
        NBTTagList list = nbt.getTagList("Jugadores", 10); // 10 = NBTTagCompound
        for (int i = 0; i < list.tagCount(); i++) {
            NBTTagCompound entry = list.getCompoundTagAt(i);
            long most = entry.getLong("UUIDMost");
            long least = entry.getLong("UUIDLeast");
            int vidas = entry.getInteger("Vidas");
            lives.put(new UUID(most, least), vidas);
        }
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound compound) {
        NBTTagList list = new NBTTagList();
        for (Map.Entry<UUID, Integer> entry : lives.entrySet()) {
            NBTTagCompound tag = new NBTTagCompound();
            tag.setLong("UUIDMost", entry.getKey().getMostSignificantBits());
            tag.setLong("UUIDLeast", entry.getKey().getLeastSignificantBits());
            tag.setInteger("Vidas", entry.getValue());
            list.appendTag(tag);
        }
        compound.setTag("Jugadores", list);
        return compound;
    }
}

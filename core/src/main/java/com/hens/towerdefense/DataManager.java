package com.hens.towerdefense;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.Json;

public class DataManager {

    // Nama file database kita
    private static final String SAVE_FILE = "tower_defense_save.json";

    // Fungsi Save (Menulis ke Hard Disk)
    public static void saveGame(int level, int gold) {
        PlayerSave data = new PlayerSave(level, gold);

        Json json = new Json();
        String text = json.toJson(data);

        FileHandle file = Gdx.files.local(SAVE_FILE);
        file.writeString(text, false);

        System.out.println("Game Disimpan ke: " + file.file().getAbsolutePath());
    }

    public static PlayerSave loadGame() {
        FileHandle file = Gdx.files.local(SAVE_FILE);

        // Cek apakah file ada
        if (!file.exists()) {
            System.out.println("Save file tidak ditemukan, membuat baru...");
            return new PlayerSave(1, 200); // Return default (Level 1, Gold 200)
        }

        // Baca dan ubah kembali jadi objek
        Json json = new Json();
        try {
            PlayerSave data = json.fromJson(PlayerSave.class, file.readString());
            return data;
        } catch (Exception e) {
            System.out.println("File save rusak! Mengulang dari awal.");
            return new PlayerSave(1, 200);
        }
    }

    // Cek apakah ada save file
    public static boolean hasSaveData() {
        return Gdx.files.local(SAVE_FILE).exists();
    }
}

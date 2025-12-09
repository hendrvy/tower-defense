package com.hens.towerdefense;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DatabaseManager {

    // Konfigurasi Database
    private static final String URL = "jdbc:mysql://localhost:3307/tower_defense_db";
    private static final String USER = "root"; // Default XAMPP
    private static final String PASS = "";     // Default XAMPP kosong

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.out.println("Error: Driver MySQL tidak ditemukan!");
            e.printStackTrace();
        }
    }

    // Fungsi untuk Konek
    private static Connection connect() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }

    public static void saveProgress(int slotId, int newLevel) {
        // 1. Cek level lama dulu
        PlayerSave currentSave = loadGameFromSlot(slotId);
        int currentLevel = (currentSave != null) ? currentSave.level : 1;

        // 2. Hanya simpan jika level baru LEBIH TINGGI dari level lama
        if (newLevel > currentLevel) {
            saveGameToSlot(slotId, newLevel, 0);
        }
    }

    // Simpan Game ke Slot tertentu (1, 2, atau 3)
    public static void saveGameToSlot(int slotId, int level, int gold) {
        String sql = "INSERT INTO save_slots (slot_id, level, gold, save_date) VALUES (?, ?, ?, NOW()) " +
            "ON DUPLICATE KEY UPDATE level=?, gold=?, save_date=NOW()";

        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            // Set parameter untuk INSERT
            pstmt.setInt(1, slotId);
            pstmt.setInt(2, level);
            pstmt.setInt(3, gold);

            // Set parameter untuk UPDATE
            pstmt.setInt(4, level);
            pstmt.setInt(5, gold);

            pstmt.executeUpdate();
            System.out.println("Berhasil Save ke Slot " + slotId);

        } catch (SQLException e) {
            System.out.println("Gagal Save: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Load Game dari Slot
    public static PlayerSave loadGameFromSlot(int slotId) {
        String sql = "SELECT level, gold FROM save_slots WHERE slot_id = ?";

        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, slotId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return new PlayerSave(rs.getInt("level"), rs.getInt("gold"));
            }

        } catch (SQLException e) {
            System.out.println("Gagal Load: " + e.getMessage());
        }
        return null; // Return null jika slot kosong
    }

    // Hapus Data Slot
    public static void deleteSlot(int slotId) {
        String sql = "DELETE FROM save_slots WHERE slot_id = ?";

        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, slotId);
            pstmt.executeUpdate();
            System.out.println("Slot " + slotId + " Terhapus.");

        } catch (SQLException e) {
            System.out.println("Gagal Hapus: " + e.getMessage());
        }
    }
}

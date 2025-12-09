package com.hens.towerdefense;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.ScreenUtils;

public class SaveLoadScreen implements Screen {

    private MainGame game;
    private SpriteBatch batch;
    private BitmapFont font;
    private ShapeRenderer shapeRenderer;

    private boolean isSaveMode; // TRUE = Save Screen, FALSE = Load Screen

    // Data sementara untuk ditampilkan di slot
    private PlayerSave[] slotsData = new PlayerSave[4]; // Index 1, 2, 3

    // Area Klik
    private Rectangle[] slotBounds = new Rectangle[4];
    private Rectangle[] deleteButtons = new Rectangle[4];
    private Rectangle backButton;

    // Data game saat ini (Hanya dipakai jika Mode Save)
    private int currentLevelToSave;
    private int currentGoldToSave;

    // Constructor untuk LOAD (Dari Main Menu)
    public SaveLoadScreen(MainGame game, boolean isSaveMode) {
        this(game, isSaveMode, 0, 0);
    }

    // Constructor untuk SAVE (Dari Game)
    public SaveLoadScreen(MainGame game, boolean isSaveMode, int level, int gold) {
        this.game = game;
        this.batch = game.batch;
        this.font = game.font;
        this.shapeRenderer = new ShapeRenderer();
        this.isSaveMode = isSaveMode;
        this.currentLevelToSave = level;
        this.currentGoldToSave = gold;

        float centerX = Gdx.graphics.getWidth() / 2f;
        float startY = Gdx.graphics.getHeight() - 200;

        // Buat 3 Slot
        for (int i = 1; i <= 3; i++) {
            slotBounds[i] = new Rectangle(centerX - 200, startY - (i * 120), 400, 80);
            // Tombol hapus kecil di kanan slot
            deleteButtons[i] = new Rectangle(centerX + 210, startY - (i * 120) + 20, 40, 40);
        }

        backButton = new Rectangle(centerX - 50, 50, 100, 40);

        // Ambil data terbaru dari Database saat layar dibuka
        refreshSlots();
    }

    private void refreshSlots() {
        for (int i = 1; i <= 3; i++) {
            slotsData[i] = DatabaseManager.loadGameFromSlot(i);
        }
    }

    @Override
    public void render(float delta) {
        handleInput();

        ScreenUtils.clear(0.1f, 0.1f, 0.15f, 1); // Background Gelap ala RE4

        // 1. Gambar Kotak Slot (ShapeRenderer)
        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);

        for (int i = 1; i <= 3; i++) {
            // Warna Hijau jika ada isinya, Abu jika kosong
            if (slotsData[i] != null) shapeRenderer.setColor(Color.GREEN);
            else shapeRenderer.setColor(Color.GRAY);

            // Gambar kotak slot
            shapeRenderer.rect(slotBounds[i].x, slotBounds[i].y, slotBounds[i].width, slotBounds[i].height);

            // Gambar kotak delete (Hanya jika ada data)
            if (slotsData[i] != null) {
                shapeRenderer.setColor(Color.RED);
                shapeRenderer.rect(deleteButtons[i].x, deleteButtons[i].y, deleteButtons[i].width, deleteButtons[i].height);
            }
        }

        // Kotak Back
        shapeRenderer.setColor(Color.WHITE);
        shapeRenderer.rect(backButton.x, backButton.y, backButton.width, backButton.height);

        shapeRenderer.end();

        // 2. Gambar Teks
        batch.begin();

        // Judul
        font.getData().setScale(2);
        String title = isSaveMode ? "SAVE DATA" : "LOAD DATA";
        font.setColor(Color.GREEN);
        font.draw(batch, title, Gdx.graphics.getWidth()/2f - 80, Gdx.graphics.getHeight() - 50);

        font.getData().setScale(1.2f);

        for (int i = 1; i <= 3; i++) {
            float textX = slotBounds[i].x + 20;
            float textY = slotBounds[i].y + 50;

            font.setColor(Color.WHITE);
            if (slotsData[i] != null) {
                // Tampilkan Info Save
                String info = "SLOT " + i + " | Stage: " + slotsData[i].level + " | Gold: " + slotsData[i].gold;
                font.draw(batch, info, textX, textY);

                // Teks "X" untuk delete
                font.setColor(Color.RED);
                font.draw(batch, "X", deleteButtons[i].x + 12, deleteButtons[i].y + 28);
            } else {
                font.setColor(Color.GRAY);
                font.draw(batch, "SLOT " + i + " - EMPTY", textX, textY);
            }
        }

        font.setColor(Color.WHITE);
        font.draw(batch, "BACK", backButton.x + 25, backButton.y + 28);

        batch.end();
        font.getData().setScale(1);
    }

    private void handleInput() {
        if (Gdx.input.justTouched()) {
            float mouseX = Gdx.input.getX();
            float mouseY = Gdx.graphics.getHeight() - Gdx.input.getY();

            // Cek Klik Slot
            for (int i = 1; i <= 3; i++) {
                // LOGIKA SAVE / LOAD
                if (slotBounds[i].contains(mouseX, mouseY)) {
                    if (isSaveMode) {
                        // --- MODE SAVE ---
                        // Timpa data lama dengan data game saat ini
                        DatabaseManager.saveGameToSlot(i, currentLevelToSave, currentGoldToSave);
                        refreshSlots(); // Update tampilan
                    } else {
                        // --- MODE LOAD ---
                        if (slotsData[i] != null) {
                            // Load data dari slot ini
                            PlayerSave data = slotsData[i];
                            System.out.println("Loading Slot " + i);

                            // --- UPDATE MAIN GAME ---
                            game.currentSlot = i;        // Set slot aktif
                            game.unlockedLevel = data.level; // Set level yang terbuka

                            // Masuk ke Game
                            GameScreen screen = new GameScreen(game, data.level);
                            screen.setStartGold(data.gold);
                            game.setScreen(screen);
                        }
                    }
                }

                // LOGIKA DELETE (Hapus Data)
                if (slotsData[i] != null && deleteButtons[i].contains(mouseX, mouseY)) {
                    DatabaseManager.deleteSlot(i);
                    refreshSlots(); // Update tampilan jadi EMPTY
                }
            }

            // Tombol Back
            if (backButton.contains(mouseX, mouseY)) {
                if (isSaveMode) {
                    game.setScreen(game.mainMenuScreen);
                } else {
                    // Jika mode load (dari menu), kembali ke menu
                    game.setScreen(game.mainMenuScreen);
                }
            }
        }
    }

    @Override public void show() {}
    @Override public void resize(int width, int height) {}
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}
    @Override public void dispose() { shapeRenderer.dispose(); }
}

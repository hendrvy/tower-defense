package com.hens.towerdefense;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.ScreenUtils;
import java.util.ArrayList;
import com.badlogic.gdx.audio.Sound;

public class GameScreen implements Screen {

    private MainGame game;
    private int currentLevel;
    private SpriteBatch batch;
    private BitmapFont font;

    // --- Variabel Game ---
    private static final int TOWER_BUILD_COST = 50;
    private ArrayList<Tower> towers;
    private ArrayList<Enemy> enemies;
    private WaveManager waveManager;
    private ArrayList<Path> mapPaths;
    private Texture buildSpotTexture;
    private ArrayList<BuildSpot> buildSpots;

    private int gold;
    private int baseHealth;
    private boolean isGameOver;
    private boolean isGameWon;
    private Tower selectedTower;

    // --- Variabel Pause & UI ---
    private boolean isPaused = false;
    private boolean showExitConfirm = false;
    private boolean showSettings = false;

    // Area Klik Tombol Pause
    private Rectangle resumeBtn, settingsBtn, menuBtn;
    private Rectangle saveBtn;
    private Rectangle confirmYesBtn, confirmNoBtn;
    // Area Klik Settings (Volume)
    private Rectangle musicMinus, musicPlus, sfxMinus, sfxPlus;

    private Texture mapBackgroundTexture;

    private Texture towerBuildSheet;
    private ArrayList<Texture> towerLevelSheets;
    private Texture archerIdleSheet;
    private Texture archerAttackSheet;
    private Texture projectileTexture;

    private Texture slimeWalkSheet;
    private Texture slimeDeathSheet;
    private Texture goblinWalkSheet;
    private Texture goblinDeathSheet;
    private Texture healthBarTexture;

    private Texture wolfWalkSheet;
    private Texture wolfDeathSheet;
    private Texture beeWalkSheet;
    private Texture beeDeathSheet;

    private Sound shootSound;
    private Sound slimeDeathSound;
    private Sound goblinDeathSound;
    private Sound upgradeSound;

    public GameScreen(MainGame game, int level) {
        this.game = game;
        this.currentLevel = level;
        this.batch = game.batch;
        this.font = game.font;

        gold = 200;
        baseHealth = 20;
        isGameOver = false;
        isGameWon = false;
        selectedTower = null;

        // --- Inisialisasi Tombol Pause (Pusat Layar) ---
        float centerX = Gdx.graphics.getWidth() / 2f;
        float centerY = Gdx.graphics.getHeight() / 2f;

        // Beri jarak 60 piksel antar tombol
        resumeBtn   = new Rectangle(centerX - 100, centerY + 75, 200, 40);
        saveBtn     = new Rectangle(centerX - 100, centerY + 15, 200, 40);
        settingsBtn = new Rectangle(centerX - 100, centerY - 45, 200, 40);
        menuBtn     = new Rectangle(centerX - 100, centerY - 105, 200, 40);

        // Tombol Konfirmasi
        confirmYesBtn = new Rectangle(centerX - 110, centerY - 20, 80, 40);
        confirmNoBtn  = new Rectangle(centerX + 30, centerY - 20, 80, 40);

        // Tombol Settings (Volume)
        musicMinus = new Rectangle(centerX - 80, centerY + 60, 30, 30);
        musicPlus  = new Rectangle(centerX + 80, centerY + 60, 30, 30);
        sfxMinus   = new Rectangle(centerX - 80, centerY - 0, 30, 30);
        sfxPlus    = new Rectangle(centerX + 80, centerY - 0, 30, 30);
        // -----------------------------------------------

        mapPaths = new ArrayList<>();
        if (level == 1) {
            Path path1 = new Path();
            mapBackgroundTexture = new Texture("DesignMap.png");
            path1.addWaypoint(167, 720);
            path1.addWaypoint(188, 196);
            path1.addWaypoint(428, 143);
            path1.addWaypoint(710, 585);
            path1.addWaypoint(1050, 525);
            path1.addWaypoint(1178, 1);
            mapPaths.add(path1);

            buildSpotTexture = new Texture("PlaceForTower1.png");
            buildSpots = new ArrayList<>();
            buildSpots.add(new BuildSpot(buildSpotTexture, 350, 280));
            buildSpots.add(new BuildSpot(buildSpotTexture, 370, 536));
            buildSpots.add(new BuildSpot(buildSpotTexture, 875, 419));

        } else if (level == 2) {
            Path path1 = new Path();
            mapBackgroundTexture = new Texture("DesignMap2.png");
            path1.addWaypoint(0, 600);
            path1.addWaypoint(400, 600);
            path1.addWaypoint(400, 316);
            path1.addWaypoint(487, 327);
            path1.addWaypoint(495, 203);
            path1.addWaypoint(965, 230);
            path1.addWaypoint(1018, 720);
            mapPaths.add(path1);

            buildSpotTexture = new Texture("PlaceForTower1.png");
            buildSpots = new ArrayList<>();
            buildSpots.add(new BuildSpot(buildSpotTexture, 279, 464));
            buildSpots.add(new BuildSpot(buildSpotTexture, 552, 575));
            buildSpots.add(new BuildSpot(buildSpotTexture, 831, 554));
            buildSpots.add(new BuildSpot(buildSpotTexture, 719, 375));
            buildSpots.add(new BuildSpot(buildSpotTexture, 1150, 500));
        } else if (level == 3) {
            Path path1 = new Path();
            Path path2 = new Path();
            mapBackgroundTexture = new Texture("DesignMap3.png");

            path1.addWaypoint(141, 720);
            path1.addWaypoint(140, 174);
            path1.addWaypoint(427, 174);
            path1.addWaypoint(430, 568);
            path1.addWaypoint(1280, 568);
            path2.addWaypoint(718, 0);
            path2.addWaypoint(718, 568);
            path2.addWaypoint(1280, 568);

            mapPaths.add(path1);
            mapPaths.add(path2);

            buildSpotTexture = new Texture("PlaceForTower1.png");
            buildSpots = new ArrayList<>();
            buildSpots.add(new BuildSpot(buildSpotTexture, 830, 480));
            buildSpots.add(new BuildSpot(buildSpotTexture, 568, 437));
            buildSpots.add(new BuildSpot(buildSpotTexture, 568, 257));
            buildSpots.add(new BuildSpot(buildSpotTexture, 285, 341));
            buildSpots.add(new BuildSpot(buildSpotTexture, 285, 500));

        }

        towerBuildSheet = new Texture("tower_build_anim.png");
        towerLevelSheets = new ArrayList<>();
        towerLevelSheets.add(new Texture("2.png"));
        towerLevelSheets.add(new Texture("3.png"));
        towerLevelSheets.add(new Texture("4.png"));
        towerLevelSheets.add(new Texture("5.png"));
        towerLevelSheets.add(new Texture("6.png"));
        towerLevelSheets.add(new Texture("7.png"));
        archerIdleSheet = new Texture("S_Idle.png");
        archerAttackSheet = new Texture("S_Attack.png");
        projectileTexture = new Texture("13.png");

        slimeWalkSheet = new Texture("Slime_Walk.png");
        slimeDeathSheet = new Texture("Slime_Death.png");
        goblinWalkSheet = new Texture("Goblin_Walk.png");
        goblinDeathSheet = new Texture("Goblin_Death.png");
        healthBarTexture = new Texture("white_pixel.png");
        wolfWalkSheet = new Texture("Wolf_Walk.png");
        wolfDeathSheet = new Texture("Wolf_Death.png");
        beeWalkSheet = new Texture("Bee_Walk.png");
        beeDeathSheet = new Texture("Bee_Death.png");

        shootSound = Gdx.audio.newSound(Gdx.files.internal("shoot.mp3"));
        slimeDeathSound = Gdx.audio.newSound(Gdx.files.internal("slime_death.mp3"));
        goblinDeathSound = Gdx.audio.newSound(Gdx.files.internal("goblin_death.mp3"));
        upgradeSound = Gdx.audio.newSound(Gdx.files.internal("upgrade_complete.mp3"));
        towers = new ArrayList<>();
        enemies = new ArrayList<>();

        waveManager = new WaveManager(
            currentLevel,
            mapPaths,
            healthBarTexture,
            slimeWalkSheet,
            slimeDeathSheet,
            goblinWalkSheet,
            goblinDeathSheet,
            wolfWalkSheet,
            wolfDeathSheet,
            beeWalkSheet,
            beeDeathSheet,
            slimeDeathSound,
            goblinDeathSound
        );
    }

    @Override
    public void render(float delta) {
        // --- 1. LOGIKA INPUT (Selalu jalan) ---
        handleInput();

        // --- 2. LOGIKA GAME (Hanya jalan jika TIDAK Pause & TIDAK Game Over) ---
        if (!isGameOver && !isGameWon && !isPaused) { // <-- Cek isPaused
            waveManager.update(delta, enemies);

            for (Tower tower : towers) {
                tower.volume = game.sfxVolume; // Update volume SFX
                tower.update(delta, enemies);
            }

            for (int i = enemies.size() - 1; i >= 0; i--) {
                Enemy enemy = enemies.get(i);
                enemy.volume = game.sfxVolume; // Update volume SFX
                enemy.update(delta);

                if (enemy.isReadyForRemoval) {
                    if (enemy.reachedEnd) {
                        baseHealth -= enemy.damageToBase;
                        if (baseHealth <= 0) {
                            baseHealth = 0;
                            isGameOver = true;
                        }
                    } else {
                        gold += enemy.goldValue;
                    }
                    enemies.remove(i);
                }
            }

            if (waveManager.isAllWavesCompleted(enemies) && enemies.isEmpty()) {
                isGameWon = true;
                System.out.println("SELAMAT! ANDA MENANG!");

                // --- LOGIKA SAVE PROGRESS ---
                // Jika menang level 1 -> Unlock level 2
                // Jika menang level 2 -> Unlock level 3
                int nextLevel = currentLevel + 1;
                if (nextLevel > 3) nextLevel = 3;

                // Update di Memori
                if (nextLevel > game.unlockedLevel) {
                    game.unlockedLevel = nextLevel;
                }

                // Update di Database (MySQL)
                DatabaseManager.saveProgress(game.currentSlot, game.unlockedLevel);
                // ---------------------------------
            }
// ------------------------
        }

        // --- 3. BAGIAN MENGGAMBAR ---
        ScreenUtils.clear(0, 0, 0, 1);
        batch.begin();

        // Gambar Game World
        batch.draw(mapBackgroundTexture, 0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        for (BuildSpot spot : buildSpots) spot.draw(batch);
        for (Tower tower : towers) tower.draw(batch);
        for (Enemy enemy : enemies) enemy.draw(batch);

        // UI Info Tower (Hanya jika tidak pause)
        if (selectedTower != null && !isPaused) {
            float infoX = selectedTower.position.x + 50;
            float infoY = selectedTower.position.y + 50;
            font.draw(batch, "Level: " + selectedTower.getLevel(), infoX, infoY);
            font.draw(batch, "Damage: " + selectedTower.getDamage(), infoX, infoY - 20);
            font.draw(batch, "Range: " + selectedTower.getRange(), infoX, infoY - 40);
            if (selectedTower.isUpgradable()) {
                font.draw(batch, "Upgrade: " + selectedTower.getUpgradeCost() + "G", infoX, infoY - 60);
            } else {
                font.draw(batch, "MAX LEVEL", infoX, infoY - 60);
            }
        }

        // UI Utama
        font.draw(batch, "Gold: " + gold, 20, Gdx.graphics.getHeight() - 20);
        font.draw(batch, "Base Health: " + baseHealth, 20, Gdx.graphics.getHeight() - 40);
        font.draw(batch, waveManager.getWaveInfo(), Gdx.graphics.getWidth() - 150, Gdx.graphics.getHeight() - 20);

        if (waveManager.isBetweenWaves() && !isGameWon && !isPaused) {
            font.draw(batch, String.format("Next wave: %.1f", waveManager.getWaveTimer()), Gdx.graphics.getWidth() / 2f - 70, Gdx.graphics.getHeight() - 50);
        }

        // --- LAYAR PAUSE & CONFIRMATION ---
        if (isPaused) {
            // 1. Gambar Layar Gelap (Overlay)
            batch.setColor(0, 0, 0, 0.7f); // Hitam transparan
            batch.draw(healthBarTexture, 0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
            batch.setColor(1, 1, 1, 1); // Reset warna

            if (showExitConfirm) {
                // --- DIALOG KONFIRMASI ---
                font.getData().setScale(1.5f);
                font.draw(batch, "Quit to Main Menu?", Gdx.graphics.getWidth()/2f - 100, Gdx.graphics.getHeight()/2f + 50);

                font.draw(batch, "[ YES ]", confirmYesBtn.x + 10, confirmYesBtn.y + 30);
                font.draw(batch, "[ NO ]", confirmNoBtn.x + 10, confirmNoBtn.y + 30);
                font.getData().setScale(1);
            }
            else if (showSettings) {
                // --- MENU SETTINGS (Volume) ---
                font.getData().setScale(2);
                font.draw(batch, "SETTINGS", Gdx.graphics.getWidth()/2f - 70, Gdx.graphics.getHeight()/2f + 150);

                font.getData().setScale(1.5f);
                // Music
                font.draw(batch, "Music:", Gdx.graphics.getWidth()/2f - 150, musicMinus.y + 25);
                font.draw(batch, "[-]", musicMinus.x, musicMinus.y + 25);
                font.draw(batch, "[+]", musicPlus.x, musicPlus.y + 25);
                font.draw(batch, String.valueOf((int)(game.musicVolume * 10)), musicMinus.x + 60, musicMinus.y + 25);

                // SFX
                font.draw(batch, "SFX:", Gdx.graphics.getWidth()/2f - 150, sfxMinus.y + 25);
                font.draw(batch, "[-]", sfxMinus.x, sfxMinus.y + 25);
                font.draw(batch, "[+]", sfxPlus.x, sfxPlus.y + 25);
                font.draw(batch, String.valueOf((int)(game.sfxVolume * 10)), sfxMinus.x + 60, sfxMinus.y + 25);
                font.getData().setScale(1);
            }
            else {
                // --- MENU PAUSE UTAMA ---
                font.getData().setScale(2);
                font.draw(batch, "PAUSED", Gdx.graphics.getWidth()/2f - 60, Gdx.graphics.getHeight()/2f + 140);

                font.getData().setScale(1.5f);
                font.draw(batch, "RESUME", resumeBtn.x + 60, resumeBtn.y + 30);

                // --- GAMBAR TOMBOL SAVE ---
                font.draw(batch, "SAVE GAME", saveBtn.x + 45, saveBtn.y + 30);
                // --------------------------

                font.draw(batch, "SETTINGS", settingsBtn.x + 55, settingsBtn.y + 30);
                font.draw(batch, "MAIN MENU", menuBtn.x + 45, menuBtn.y + 30);
                font.getData().setScale(1);
            }
        }

        // Layar Game Over / Win
        if (isGameOver) {
            font.getData().setScale(3);
            font.draw(batch, "GAME OVER", Gdx.graphics.getWidth() / 2f - 120, Gdx.graphics.getHeight() / 2f);
            font.getData().setScale(1.5f);
            font.draw(batch, "Click to Exit", Gdx.graphics.getWidth() / 2f - 70, Gdx.graphics.getHeight() / 2f - 60);
            font.getData().setScale(1);
        } else if (isGameWon) {
            font.getData().setScale(3);
            font.draw(batch, "YOU WIN!", Gdx.graphics.getWidth() / 2f - 100, Gdx.graphics.getHeight() / 2f);
            font.getData().setScale(1.5f);
            font.draw(batch, "Click to Exit", Gdx.graphics.getWidth() / 2f - 70, Gdx.graphics.getHeight() / 2f - 60);
            font.getData().setScale(1);
        }


        int mouseX = Gdx.input.getX();
        int mouseY = Gdx.graphics.getHeight() - Gdx.input.getY(); // Konversi Y
        font.draw(batch, "X: " + mouseX + "  Y: " + mouseY, Gdx.graphics.getWidth() / 2f - 50, 50);
        batch.end();
    }

    private void handleInput() {
        // 1. Cek Tombol ESC untuk Pause/Unpause
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            if (showExitConfirm) {
                showExitConfirm = false; // Tutup dialog confirm jika ESC ditekan
            } else if (showSettings) {
                showSettings = false; // Tutup settings jika ESC ditekan
            } else {
                isPaused = !isPaused; // Toggle Pause
            }
        }

        // 2. Jika Game Over / Menang, Klik untuk keluar
        if (isGameOver || isGameWon) {
            if (Gdx.input.justTouched()) {
                game.setScreen(game.mainMenuScreen);
            }
            return;
        }

        // 3. Input saat PAUSE
        if (isPaused) {
            if (Gdx.input.justTouched()) {
                int mouseX = Gdx.input.getX();
                int mouseY = Gdx.graphics.getHeight() - Gdx.input.getY();

                if (showExitConfirm) {
                    // Logika Dialog Konfirmasi
                    if (confirmYesBtn.contains(mouseX, mouseY)) {
                        game.setScreen(game.mainMenuScreen); // Keluar ke menu
                    } else if (confirmNoBtn.contains(mouseX, mouseY)) {
                        showExitConfirm = false; // Batal keluar
                    }
                }
                else if (showSettings) {
                    // Logika Settings (Volume)
                    if (musicMinus.contains(mouseX, mouseY)) {
                        game.musicVolume = MathUtils.clamp(game.musicVolume - 0.1f, 0, 1);
                        game.updateMusicVolume();
                    } else if (musicPlus.contains(mouseX, mouseY)) {
                        game.musicVolume = MathUtils.clamp(game.musicVolume + 0.1f, 0, 1);
                        game.updateMusicVolume();
                    } else if (sfxMinus.contains(mouseX, mouseY)) {
                        game.sfxVolume = MathUtils.clamp(game.sfxVolume - 0.1f, 0, 1);
                    } else if (sfxPlus.contains(mouseX, mouseY)) {
                        game.sfxVolume = MathUtils.clamp(game.sfxVolume + 0.1f, 0, 1);
                    } else if (resumeBtn.contains(mouseX, mouseY - 100)) { // Area tombol back yg kita gambar di posisi resume
                        showSettings = false; // Back
                    }
                }
                else {
                    if (resumeBtn.contains(mouseX, mouseY)) {
                        isPaused = false; // Lanjut main
                    }

                    else if (saveBtn.contains(mouseX, mouseY)) {
                        // Buka layar Save (isSaveMode = true)
                        // Kirim Level dan Gold saat ini
                        game.setScreen(new SaveLoadScreen(game, true, currentLevel, gold));
                    }

                    else if (settingsBtn.contains(mouseX, mouseY)) {
                        showSettings = true; // Buka settings
                    }
                    else if (menuBtn.contains(mouseX, mouseY)) {
                        showExitConfirm = true; // Tanya konfirmasi
                    }
                }
            }
            return;
        }

        // 4. Input GAMEPLAY (Build/Upgrade) - Hanya jalan jika TIDAK pause
        if (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
            int mouseX = Gdx.input.getX();
            int mouseY = Gdx.input.getY();
            int gameY = Gdx.graphics.getHeight() - mouseY;
            boolean actionTaken = false;
            boolean clickedOnUI = false;

            // Cek Tower
            for (int i = towers.size() - 1; i >= 0; i--) {
                Tower tower = towers.get(i);
                if (tower.getBounds().contains(mouseX, gameY)) {
                    if (tower == selectedTower) {
                        int currentUpgradeCost = tower.getUpgradeCost();
                        if (tower.isUpgradable() && gold >= currentUpgradeCost) {
                            tower.upgrade();
                            gold -= currentUpgradeCost;
                        }
                    } else {
                        selectedTower = tower;
                    }
                    clickedOnUI = true;
                    actionTaken = true;
                    break;
                }
            }

            // Cek BuildSpot
            if (!clickedOnUI) {
                for (BuildSpot spot : buildSpots) {
                    if (spot.isAvailable && spot.contains(mouseX, gameY) && gold >= TOWER_BUILD_COST) {
                        float towerBuildOffsetY = 15;
                        Tower newTower = new Tower(
                            towerBuildSheet, towerLevelSheets, archerIdleSheet,
                            archerAttackSheet, projectileTexture, shootSound, upgradeSound,
                            spot.position.x, spot.position.y + towerBuildOffsetY
                        );
                        // Set volume awal
                        newTower.volume = game.sfxVolume;

                        towers.add(newTower);
                        spot.isAvailable = false;
                        gold -= TOWER_BUILD_COST;
                        clickedOnUI = true;
                        break;
                    }
                }
            }

            if (!clickedOnUI) {
                selectedTower = null;
            }
        }
    }

    public void setStartGold(int loadedGold) {
        this.gold = loadedGold;
    }

    @Override
    public void dispose() {
        mapBackgroundTexture.dispose();
        towerBuildSheet.dispose();
        for (Texture sheet : towerLevelSheets) sheet.dispose();
        archerIdleSheet.dispose();
        archerAttackSheet.dispose();
        projectileTexture.dispose();
        buildSpotTexture.dispose();
        slimeWalkSheet.dispose();
        slimeDeathSheet.dispose();
        goblinWalkSheet.dispose();
        goblinDeathSheet.dispose();
        healthBarTexture.dispose();
        shootSound.dispose();
        slimeDeathSound.dispose();
        goblinDeathSound.dispose();
        upgradeSound.dispose();
        wolfWalkSheet.dispose();
        wolfDeathSheet.dispose();
        beeWalkSheet.dispose();
        beeDeathSheet.dispose();
    }

    @Override
    public void show() {
        game.playGameMusic();
    }

    @Override
    public void resize(int width, int height) { }
    @Override
    public void pause() { isPaused = true; } // Auto-pause jika window diminimize
    @Override
    public void resume() { }
    @Override
    public void hide() { }
}

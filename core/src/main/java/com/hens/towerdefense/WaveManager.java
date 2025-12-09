package com.hens.towerdefense;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.audio.Sound;
import java.util.ArrayList;
import java.util.Random;

public class WaveManager {

    private float timeSinceLastSpawn;
    private float timeBetweenWaves;
    private float waveTimer;

    private enum WaveState { SPAWNING, BETWEEN_WAVES }
    private WaveState currentState;

    private int currentWaveNumber;
    private int totalWaves; // Akan berubah tergantung level
    private ArrayList<EnemyType> spawnQueue;
    private float spawnInterval;
    private int gameLevel;

    private ArrayList<Path> paths;
    private Random random;

    // Aset
    private Texture healthBarTexture;
    private Texture slimeWalkSheet, slimeDeathSheet;
    private Texture goblinWalkSheet, goblinDeathSheet;
    private Texture wolfWalkSheet, wolfDeathSheet;
    private Texture beeWalkSheet, beeDeathSheet;

    private Sound slimeDeathSound, goblinDeathSound;

    // --- CONSTRUCTOR ---
    public WaveManager(int gameLevel, ArrayList<Path> paths, Texture healthBarTexture,
                       Texture slimeWalkSheet, Texture slimeDeathSheet,
                       Texture goblinWalkSheet, Texture goblinDeathSheet,
                       Texture wolfWalkSheet, Texture wolfDeathSheet,
                       Texture beeWalkSheet, Texture beeDeathSheet,
                       Sound slimeDeathSound, Sound goblinDeathSound) {

        this.gameLevel = gameLevel;
        this.paths = paths;
        this.random = new Random();

        this.healthBarTexture = healthBarTexture;
        this.slimeWalkSheet = slimeWalkSheet;
        this.slimeDeathSheet = slimeDeathSheet;
        this.goblinWalkSheet = goblinWalkSheet;
        this.goblinDeathSheet = goblinDeathSheet;
        this.wolfWalkSheet = wolfWalkSheet;
        this.wolfDeathSheet = wolfDeathSheet;
        this.beeWalkSheet = beeWalkSheet;
        this.beeDeathSheet = beeDeathSheet;
        this.slimeDeathSound = slimeDeathSound;
        this.goblinDeathSound = goblinDeathSound;

        if (gameLevel == 1) {
            this.totalWaves = 2; // Stage 1 cuma 2 wave
        } else if (gameLevel == 2) {
            this.totalWaves = 3; // Stage 2 ada 3 wave
        } else {
            this.totalWaves = 5; // Stage 3 ada 5 wave
        }
        // -----------------------------------------

        this.timeBetweenWaves = 5.0f;
        this.currentWaveNumber = 0;
        this.spawnQueue = new ArrayList<>();

        startNextWave();
    }

    private void addEnemies(EnemyType type, int count) {
        for (int i = 0; i < count; i++) {
            spawnQueue.add(type);
        }
    }

    public void startNextWave() {
        currentWaveNumber++;
        System.out.println("Level " + gameLevel + " - Memulai Wave " + currentWaveNumber);

        spawnQueue.clear();
        this.timeSinceLastSpawn = 0;
        this.currentState = WaveState.SPAWNING;

        if (gameLevel == 1) {
            setupStage1();
        } else if (gameLevel == 2) {
            setupStage2();
        } else {
            setupStage3();
        }
    }

    private void setupStage1() {
        switch (currentWaveNumber) {
            case 1:
                this.spawnInterval = 1.5f; // Santai
                addEnemies(EnemyType.SLIME, 5);
                break;
            case 2:
                this.spawnInterval = 1.0f; // Sedikit lebih cepat
                addEnemies(EnemyType.SLIME, 10);
                break;
        }
    }

    private void setupStage2() {
        switch (currentWaveNumber) {
            case 1:
                this.spawnInterval = 1.2f;
                addEnemies(EnemyType.SLIME, 8);
                break;
            case 2:
                this.spawnInterval = 1.0f;
                addEnemies(EnemyType.SLIME, 5);
                addEnemies(EnemyType.GOBLIN, 3); // Perkenalan Goblin
                break;
            case 3:
                this.spawnInterval = 0.8f;
                addEnemies(EnemyType.SLIME, 5);
                addEnemies(EnemyType.GOBLIN, 8); // Serangan Goblin
                break;
        }
    }

    private void setupStage3() {
        switch (currentWaveNumber) {
            case 1:
                this.spawnInterval = 1.0f;
                addEnemies(EnemyType.SLIME, 5);
                addEnemies(EnemyType.GOBLIN, 5);
                break;
            case 2:
                this.spawnInterval = 0.9f;
                // Perkenalan Wolf (Cepat)
                addEnemies(EnemyType.WOLF, 5);
                addEnemies(EnemyType.SLIME, 5);
                break;
            case 3:
                this.spawnInterval = 0.9f;
                // Perkenalan Bee (Terbang)
                addEnemies(EnemyType.BEE, 5);
                addEnemies(EnemyType.GOBLIN, 5);
                break;
            case 4:
                this.spawnInterval = 0.7f;
                // Campuran Cepat & Terbang
                addEnemies(EnemyType.WOLF, 6);
                addEnemies(EnemyType.BEE, 6);
                break;
            case 5: // BOSS WAVE (Semua keluar)
                this.spawnInterval = 0.5f; // Sangat Cepat
                addEnemies(EnemyType.SLIME, 10); // Tank di depan
                addEnemies(EnemyType.GOBLIN, 5);
                addEnemies(EnemyType.WOLF, 5);
                addEnemies(EnemyType.BEE, 5);
                break;
        }
    }

    public void update(float deltaTime, ArrayList<Enemy> enemies) {
        if (currentState == WaveState.SPAWNING) {
            if (!spawnQueue.isEmpty()) {
                timeSinceLastSpawn += deltaTime;
                if (timeSinceLastSpawn >= spawnInterval) {
                    spawnEnemy(enemies);
                    timeSinceLastSpawn = 0f;
                }
            } else if (enemies.isEmpty()) {
                currentState = WaveState.BETWEEN_WAVES;
                waveTimer = timeBetweenWaves;
                // Jika ini wave terakhir, timer 0 agar langsung menang
                if (currentWaveNumber == totalWaves) waveTimer = 0;
            }
        } else if (currentState == WaveState.BETWEEN_WAVES) {
            waveTimer -= deltaTime;
            if (waveTimer <= 0) {
                if (currentWaveNumber < totalWaves) {
                    startNextWave();
                }
            }
        }
    }

    private void spawnEnemy(ArrayList<Enemy> enemies) {
        EnemyType type = spawnQueue.remove(0);

        // Pilih jalur acak
        int pathIndex = random.nextInt(paths.size());
        Path selectedPath = paths.get(pathIndex);

        Enemy newEnemy;
        if (type == EnemyType.WOLF) {
            newEnemy = new Enemy(type, wolfWalkSheet, wolfDeathSheet, selectedPath, healthBarTexture, goblinDeathSound);
        } else if (type == EnemyType.BEE) {
            newEnemy = new Enemy(type, beeWalkSheet, beeDeathSheet, selectedPath, healthBarTexture, slimeDeathSound);
        } else if (type == EnemyType.GOBLIN) {
            newEnemy = new Enemy(type, goblinWalkSheet, goblinDeathSheet, selectedPath, healthBarTexture, goblinDeathSound);
        } else {
            newEnemy = new Enemy(type, slimeWalkSheet, slimeDeathSheet, selectedPath, healthBarTexture, slimeDeathSound);
        }
        enemies.add(newEnemy);
    }

    public String getWaveInfo() {
        return "Wave: " + currentWaveNumber + " / " + totalWaves;
    }

    // --- UBAH FUNGSI INI ---
    public boolean isAllWavesCompleted(ArrayList<Enemy> enemies) {
        // Sekarang kita bisa cek enemies.isEmpty() karena kita menerimanya sebagai parameter
        return currentWaveNumber == totalWaves &&
            currentState == WaveState.BETWEEN_WAVES &&
            spawnQueue.isEmpty() &&
            enemies.isEmpty();
    }

    public float getWaveTimer() {
        return waveTimer;
    }
    public boolean isBetweenWaves() {
        return currentState == WaveState.BETWEEN_WAVES;
    }
}

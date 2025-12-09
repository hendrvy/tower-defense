package com.hens.towerdefense;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.Gdx;

public class MainGame extends Game {

    public MainMenuScreen mainMenuScreen;
    public int currentSlot = 1;
    public int unlockedLevel = 1;
    public SettingScreen settingScreen;
    public LevelSelectScreen levelSelectScreen;
    public SpriteBatch batch;
    public BitmapFont font;
    public Music menuMusic;
    public Music gameMusic;
    public float musicVolume = 0.5f; // Default 50%
    public float sfxVolume = 0.5f;   // Default 50%

    @Override
    public void create() {
        batch = new SpriteBatch();
        font = new BitmapFont();

        menuMusic = Gdx.audio.newMusic(Gdx.files.internal("menu_music.wav"));
        gameMusic = Gdx.audio.newMusic(Gdx.files.internal("game_music.wav"));

        mainMenuScreen = new MainMenuScreen(this);
        settingScreen = new SettingScreen(this);
        levelSelectScreen = new LevelSelectScreen(this);

        updateMusicVolume();

        this.setScreen(mainMenuScreen);
    }

    public void updateMusicVolume() {
        if (menuMusic != null) menuMusic.setVolume(musicVolume);
        if (gameMusic != null) gameMusic.setVolume(musicVolume);
    }

    public void playMenuMusic() {
        if (gameMusic.isPlaying()) {
            gameMusic.stop();
        }
        menuMusic.setLooping(true);
        menuMusic.setVolume(musicVolume);
        menuMusic.play();
    }

    public void playGameMusic() {
        if (menuMusic.isPlaying()) {
            menuMusic.stop();
        }
        gameMusic.setLooping(true);
        menuMusic.setVolume(musicVolume);
        gameMusic.play();
    }
    // ----------------------------------------------------

    @Override
    public void render() {
        super.render();
    }

    @Override
    public void dispose() {
        batch.dispose();
        font.dispose();
        menuMusic.dispose();
        gameMusic.dispose();

        if (mainMenuScreen != null) mainMenuScreen.dispose();
        if (settingScreen != null) settingScreen.dispose();
    }
}

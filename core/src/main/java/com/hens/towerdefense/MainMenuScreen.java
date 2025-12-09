package com.hens.towerdefense;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.ScreenUtils;

public class MainMenuScreen implements Screen {

    private MainGame game;
    private SpriteBatch batch;
    private BitmapFont font;

    // --- Area Klik untuk Tombol ---
    private Rectangle playButton;
    private Rectangle continueButton; // <-- BARU
    private Rectangle settingsButton;
    private Rectangle exitButton;

    public MainMenuScreen(MainGame game) {
        this.game = game;
        this.batch = game.batch;
        this.font = game.font;

        float buttonWidth = 250;
        float buttonHeight = 50;
        float screenCenterX = Gdx.graphics.getWidth() / 2f - buttonWidth / 2;
        float centerY = Gdx.graphics.getHeight() / 2f;

        // Susun ulang posisi tombol
        playButton      = new Rectangle(screenCenterX, centerY + 80, buttonWidth, buttonHeight);
        continueButton  = new Rectangle(screenCenterX, centerY + 20, buttonWidth, buttonHeight); // <-- BARU
        settingsButton  = new Rectangle(screenCenterX, centerY - 40, buttonWidth, buttonHeight);
        exitButton      = new Rectangle(screenCenterX, centerY - 100, buttonWidth, buttonHeight);
    }

    @Override
    public void render(float delta) {
        handleInput();

        ScreenUtils.clear(0.1f, 0.1f, 0.2f, 1);

        batch.begin();

        font.getData().setScale(3);
        font.draw(batch, "TOWER DEFENSE", Gdx.graphics.getWidth() / 2f - 180, Gdx.graphics.getHeight() - 80);

        font.getData().setScale(2);
        font.draw(batch, "[ NEW GAME ]", playButton.x + 40, playButton.y + 40);

        // Gambar tombol Continue (Warnanya beda jika ada save data)
        if (DataManager.hasSaveData()) {
            font.setColor(0, 1, 0, 1); // Hijau jika ada save
            font.draw(batch, "[ CONTINUE ]", continueButton.x + 40, continueButton.y + 40);
            font.setColor(1, 1, 1, 1); // Putihkan lagi
        } else {
            font.setColor(0.5f, 0.5f, 0.5f, 1); // Abu-abu jika tidak ada
            font.draw(batch, "[ CONTINUE ]", continueButton.x + 40, continueButton.y + 40);
            font.setColor(1, 1, 1, 1);
        }

        font.draw(batch, "[ SETTINGS ]", settingsButton.x + 40, settingsButton.y + 40);
        font.draw(batch, "[ EXIT ]", exitButton.x + 70, exitButton.y + 40);

        batch.end();
        font.getData().setScale(1);
    }

    private void handleInput() {
        if (Gdx.input.justTouched()) {
            int mouseX = Gdx.input.getX();
            int mouseY = Gdx.graphics.getHeight() - Gdx.input.getY();

            if (playButton.contains(mouseX, mouseY)) {
                // New Game = Level 1, Gold 200 (Default di GameScreen constructor)
                game.setScreen(game.levelSelectScreen);
            }
            else if (continueButton.contains(mouseX, mouseY)) {
                // Buka layar Load (isSaveMode = false)
                game.setScreen(new SaveLoadScreen(game, false));
            }

            else if (settingsButton.contains(mouseX, mouseY)) {
                game.setScreen(game.settingScreen);
            }
            else if (exitButton.contains(mouseX, mouseY)) {
                Gdx.app.exit();
            }
        }
    }

    // --- Metode Screen lain (bisa dikosongkan) ---
    @Override
    public void show() {
        // Mainkan musik menu setiap kali layar ini muncul
        game.playMenuMusic();
    }

    @Override
    public void resize(int width, int height) { }

    @Override
    public void pause() { }

    @Override
    public void resume() { }

    @Override
    public void hide() { }

    @Override
    public void dispose() { }
}

package com.hens.towerdefense;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.ScreenUtils;

public class LevelSelectScreen implements Screen {

    private MainGame game;
    private SpriteBatch batch;
    private BitmapFont font;

    private Rectangle stage1Btn, stage2Btn, stage3Btn, backBtn;

    public LevelSelectScreen(MainGame game) {
        this.game = game;
        this.batch = game.batch;
        this.font = game.font;

        float centerX = Gdx.graphics.getWidth() / 2f;
        float centerY = Gdx.graphics.getHeight() / 2f;

        stage1Btn = new Rectangle(centerX - 100, centerY + 50, 200, 50);
        stage2Btn = new Rectangle(centerX - 100, centerY - 20, 200, 50);
        stage3Btn = new Rectangle(centerX - 100, centerY - 90, 200, 50);
        backBtn   = new Rectangle(centerX - 100, centerY - 200, 200, 50);
    }

    @Override
    public void render(float delta) {
        handleInput();

        ScreenUtils.clear(0.1f, 0.1f, 0.2f, 1);

        batch.begin();

        font.getData().setScale(2);
        font.setColor(Color.WHITE);
        font.draw(batch, "SELECT STAGE", Gdx.graphics.getWidth()/2f - 120, Gdx.graphics.getHeight() - 100);

        font.getData().setScale(1.5f);

        // --- TOMBOL STAGE 1 (Selalu Terbuka) ---
        font.setColor(Color.GREEN); // Hijau = Terbuka
        font.draw(batch, "Stage 1", stage1Btn.x + 50, stage1Btn.y + 35);

        // --- TOMBOL STAGE 2 ---
        if (game.unlockedLevel >= 2) {
            font.setColor(Color.GREEN); // Terbuka
        } else {
            font.setColor(Color.GRAY); // Terkunci
        }
        font.draw(batch, "Stage 2", stage2Btn.x + 50, stage2Btn.y + 35);

        // --- TOMBOL STAGE 3 ---
        if (game.unlockedLevel >= 3) {
            font.setColor(Color.GREEN); // Terbuka
        } else {
            font.setColor(Color.GRAY); // Terkunci
        }
        font.draw(batch, "Stage 3", stage3Btn.x + 50, stage3Btn.y + 35);

        // --- TOMBOL BACK ---
        font.setColor(Color.WHITE);
        font.draw(batch, "Back", backBtn.x + 70, backBtn.y + 35);

        batch.end();
        font.getData().setScale(1);
    }

    private void handleInput() {
        if (Gdx.input.justTouched()) {
            float mouseX = Gdx.input.getX();
            float mouseY = Gdx.graphics.getHeight() - Gdx.input.getY();

            // Stage 1 selalu bisa diklik
            if (stage1Btn.contains(mouseX, mouseY)) {
                game.setScreen(new GameScreen(game, 1));
            }
            // Stage 2 hanya jika unlockedLevel >= 2
            else if (stage2Btn.contains(mouseX, mouseY) && game.unlockedLevel >= 2) {
                game.setScreen(new GameScreen(game, 2));
            }
            // Stage 3 hanya jika unlockedLevel >= 3
            else if (stage3Btn.contains(mouseX, mouseY) && game.unlockedLevel >= 3) {
                game.setScreen(new GameScreen(game, 3));
            }
            else if (backBtn.contains(mouseX, mouseY)) {
                game.setScreen(game.mainMenuScreen);
            }
        }
    }

    public void show() {}
    public void resize(int w, int h) {}
    public void pause() {}
    public void resume() {}
    public void hide() {}
    public void dispose() {}
}

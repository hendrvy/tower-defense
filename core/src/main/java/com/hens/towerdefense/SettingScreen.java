package com.hens.towerdefense;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils; // Untuk membatasi angka
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.ScreenUtils;

public class SettingScreen implements Screen {

    private MainGame game;
    private SpriteBatch batch;
    private BitmapFont font;

    // Area tombol
    private Rectangle musicMinusBounds;
    private Rectangle musicPlusBounds;
    private Rectangle sfxMinusBounds;
    private Rectangle sfxPlusBounds;
    private Rectangle backBounds;

    public SettingScreen(MainGame game) {
        this.game = game;
        this.batch = game.batch;
        this.font = game.font;

        // Hitung posisi tengah layar
        float centerX = Gdx.graphics.getWidth() / 2f;
        float centerY = Gdx.graphics.getHeight() / 2f;

        // Buat area klik (x, y, width, height)
        musicMinusBounds = new Rectangle(centerX - 80, centerY + 50, 40, 40);
        musicPlusBounds  = new Rectangle(centerX + 80, centerY + 50, 40, 40);

        sfxMinusBounds   = new Rectangle(centerX - 80, centerY - 50, 40, 40);
        sfxPlusBounds    = new Rectangle(centerX + 80, centerY - 50, 40, 40);

        backBounds       = new Rectangle(centerX - 60, centerY - 150, 120, 40);
    }

    @Override
    public void render(float delta) {
        handleInput();

        ScreenUtils.clear(0.1f, 0.1f, 0.2f, 1);

        batch.begin();

        // Judul
        font.getData().setScale(2.5f);
        font.draw(batch, "SETTINGS", Gdx.graphics.getWidth() / 2f - 100, Gdx.graphics.getHeight() - 100);

        // --- Kontrol Musik ---
        font.getData().setScale(1.5f);
        font.draw(batch, "Music:", Gdx.graphics.getWidth() / 2f - 200, Gdx.graphics.getHeight() / 2f + 80);

        font.draw(batch, "[-]", musicMinusBounds.x, musicMinusBounds.y + 30); // Tombol Kurang
        font.draw(batch, "[+]", musicPlusBounds.x, musicPlusBounds.y + 30);   // Tombol Tambah

        // Tampilkan angka volume (0 - 10)
        int musicDisplay = (int)(game.musicVolume * 10);
        font.draw(batch, String.valueOf(musicDisplay), Gdx.graphics.getWidth() / 2f, Gdx.graphics.getHeight() / 2f + 80);

        // --- Kontrol SFX ---
        font.draw(batch, "SFX:", Gdx.graphics.getWidth() / 2f - 200, Gdx.graphics.getHeight() / 2f - 20);

        font.draw(batch, "[-]", sfxMinusBounds.x, sfxMinusBounds.y + 30);
        font.draw(batch, "[+]", sfxPlusBounds.x, sfxPlusBounds.y + 30);

        int sfxDisplay = (int)(game.sfxVolume * 10);
        font.draw(batch, String.valueOf(sfxDisplay), Gdx.graphics.getWidth() / 2f, Gdx.graphics.getHeight() / 2f - 20);

        // --- Tombol Back ---
        font.draw(batch, "[ BACK ]", backBounds.x, backBounds.y + 30);

        batch.end();

        font.getData().setScale(1); // Reset skala font
    }

    private void handleInput() {
        if (Gdx.input.justTouched()) {
            float mouseX = Gdx.input.getX();
            float mouseY = Gdx.graphics.getHeight() - Gdx.input.getY();

            // Logic Musik
            if (musicMinusBounds.contains(mouseX, mouseY)) {
                game.musicVolume -= 0.1f;
                if (game.musicVolume < 0) game.musicVolume = 0;
                game.updateMusicVolume(); // Update langsung agar terdengar
            }
            if (musicPlusBounds.contains(mouseX, mouseY)) {
                game.musicVolume += 0.1f;
                if (game.musicVolume > 1) game.musicVolume = 1;
                game.updateMusicVolume();
            }

            // Logic SFX
            if (sfxMinusBounds.contains(mouseX, mouseY)) {
                game.sfxVolume -= 0.1f;
                if (game.sfxVolume < 0) game.sfxVolume = 0;
                // SFX tidak perlu update langsung, nanti dipakai saat sound.play()
            }
            if (sfxPlusBounds.contains(mouseX, mouseY)) {
                game.sfxVolume += 0.1f;
                if (game.sfxVolume > 1) game.sfxVolume = 1;
            }

            // Pastikan angka presisi (menghindari 0.799999)
            game.musicVolume = MathUtils.clamp(game.musicVolume, 0, 1);
            game.sfxVolume = MathUtils.clamp(game.sfxVolume, 0, 1);

            // Logic Back
            if (backBounds.contains(mouseX, mouseY)) {
                game.setScreen(game.mainMenuScreen);
            }
        }
    }

    // Method kosong
    public void show() {}
    public void resize(int width, int height) {}
    public void pause() {}
    public void resume() {}
    public void hide() {}
    public void dispose() {}
}

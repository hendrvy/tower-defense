package com.hens.towerdefense;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

public class BuildSpot {

    public Vector2 position;
    private Texture availableTexture; // Gambar palu (PlaceForTower1.png)
    public boolean isAvailable;       // Apakah spot ini masih kosong?
    private Rectangle bounds;         // Area klik

    public BuildSpot(Texture availableTexture, float x, float y) {
        this.availableTexture = availableTexture;
        this.position = new Vector2(x, y);
        this.isAvailable = true; // Mulai dalam keadaan tersedia

        // Tentukan area klik (bounds) berdasarkan ukuran tekstur
        float width = availableTexture.getWidth();
        float height = availableTexture.getHeight();
        this.bounds = new Rectangle(x - width / 2, y - height / 2, width, height);
    }

    // Fungsi untuk mengecek apakah sebuah titik (klik) ada di dalam bounds
    public boolean contains(float x, float y) {
        return bounds.contains(x, y);
    }

    public void draw(SpriteBatch batch) {
        // Hanya gambar spot jika masih tersedia (available)
        if (isAvailable) {
            batch.draw(
                availableTexture,
                position.x - availableTexture.getWidth() / 2,
                position.y - availableTexture.getHeight() / 2
            );
        }
    }
}

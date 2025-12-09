package com.hens.towerdefense;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;

public class Projectile {
    private Texture texture;
    public Vector2 position;
    private Vector2 targetPosition; // Posisi tujuan (musuh)
    private Enemy targetEnemy;      // Musuh yang dituju
    private float speed;
    private int damage;
    public boolean hit;             // Menandakan apakah sudah mengenai target

    // Constructor
    public Projectile(Texture texture, Vector2 startPosition, Enemy targetEnemy, float speed, int damage) {
        this.texture = texture;
        this.position = new Vector2(startPosition);
        this.targetEnemy = targetEnemy;
        this.targetPosition = new Vector2(targetEnemy.position); // Target posisi awal musuh saat ditembak
        this.speed = speed;
        this.damage = damage;
        this.hit = false;
    }

    public void update(float deltaTime) {
        // Jika proyektil sudah mengenai target, tidak perlu update lagi
        if (hit) return;

        // Jika target musuh sudah mati atau hilang, anggap proyektil hilang juga
        if (targetEnemy.health <= 0 || targetEnemy.currentState == Enemy.State.DYING) {
            hit = true;
            return;
        }

        // Update targetPosition ke posisi musuh saat ini (agar proyektil mengejar)
        targetPosition.set(targetEnemy.position);

        // Hitung arah ke target
        Vector2 direction = new Vector2(targetPosition).sub(position).nor(); // 'nor()' membuat panjang vektor jadi 1

        // Gerakkan proyektil
        position.add(direction.scl(speed * deltaTime));

        // Cek apakah proyektil sudah dekat dengan target (mengenai target)
        if (position.dst(targetPosition) < 5f) { // Jarak kurang dari 5 piksel dianggap sudah kena
            hit = true;
            targetEnemy.health -= damage; // Berikan damage
            System.out.println("Musuh terkena! Health sisa: " + targetEnemy.health);
        }
    }

    public void draw(SpriteBatch batch) {
        if (!hit) { // Hanya gambar jika belum mengenai target
            batch.draw(texture, position.x, position.y);
        }
    }
}

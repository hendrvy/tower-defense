package com.hens.towerdefense;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle; // <-- Impor Rectangle
import com.badlogic.gdx.math.Vector2;
import java.util.ArrayList;
import com.badlogic.gdx.audio.Sound;

public class Tower {

    private enum State {
        BUILDING,
        UPGRADING,
        IDLE,
        ATTACKING
    }
    private State currentState;
    private float stateTime;

    // --- Atribut ---
    public Vector2 position;
    private int level; // <-- BARU: Level tower
    public float volume = 1.0f;
    private int maxLevel;
    private float range;
    private float fireRate;
    private float fireCooldown;
    private int damage; // <-- Pindahkan ke sini jika belum
    private int upgradeCost; // <-- TAMBAHKAN INI
    private Enemy currentTarget;
    private Rectangle bounds; // <-- BARU: Area klik

    private ArrayList<Projectile> activeProjectiles;
    private Texture projectileTexture;
    private Sound shootSound;
    private Sound upgradeSound;

    // --- Animasi Base Tower ---
    private Animation<TextureRegion> buildAnimation;
    private ArrayList<TextureRegion> idleBaseTextures; // <-- BARU: Daftar animasi

    // --- Animasi Unit Pemanah ---
    private Animation<TextureRegion> idleAnimation;
    private Animation<TextureRegion> attackAnimation;

    // Ukuran frame
    private final int BASE_FRAME_WIDTH = 70;
    private final int BASE_FRAME_HEIGHT = 130;
    private final int UNIT_FRAME_WIDTH = 48;
    private final int UNIT_FRAME_HEIGHT = 48;

    // --- Constructor DIROMBAK ---
    public Tower(Texture buildSheet, ArrayList<Texture> levelSheets, Texture idleSheet, Texture attackSheet, Texture projectileTexture, Sound shootSound, Sound upgradeSound, float x, float y) {
        this.position = new Vector2(x, y);
        this.range = 250f;
        this.fireRate = 1f;
        this.damage = 20; // Damage awal (Level 1)
        this.upgradeCost = 75; // Biaya untuk upgrade ke Level 2.damage = 20;
        this.fireCooldown = 0f;
        this.projectileTexture = projectileTexture;
        this.shootSound = shootSound;
        this.upgradeSound = upgradeSound;
        this.activeProjectiles = new ArrayList<>();
        this.currentState = State.BUILDING;
        this.stateTime = 0f;
        this.level = 0;
        this.maxLevel = levelSheets.size();

        // Buat area klik untuk upgrade (bounds)
        this.bounds = new Rectangle(
            x - BASE_FRAME_WIDTH / 2,
            y - BASE_FRAME_HEIGHT / 2,
            BASE_FRAME_WIDTH,
            BASE_FRAME_HEIGHT
        );

        // --- Buat Animasi Pemanah (48x48) ---
        idleAnimation = createAnimation(idleSheet, 4, 0.15f, UNIT_FRAME_WIDTH, UNIT_FRAME_HEIGHT, Animation.PlayMode.LOOP);
        attackAnimation = createAnimation(attackSheet, 6, 0.1f, UNIT_FRAME_WIDTH, UNIT_FRAME_HEIGHT, Animation.PlayMode.LOOP);

        // --- Buat Animasi Base (70x130) ---
        buildAnimation = createAnimation(buildSheet, 4, 0.2f, BASE_FRAME_WIDTH, BASE_FRAME_HEIGHT, Animation.PlayMode.NORMAL);

        // Buat daftar animasi idle untuk setiap level
        idleBaseTextures = new ArrayList<>();
        for (Texture sheet : levelSheets) {
            // Ambil HANYA frame terakhir (indeks 3) dari setiap sheet
            TextureRegion[][] tmp = TextureRegion.split(sheet, BASE_FRAME_WIDTH, BASE_FRAME_HEIGHT);
            TextureRegion staticIdleFrame = tmp[0][3]; // [0] = baris pertama, [3] = frame ke-4
            idleBaseTextures.add(staticIdleFrame);
        }
    }

    public int getUpgradeCost() {
        return upgradeCost;
    }
    public int getLevel() {
        return level;
    }
    public int getDamage() {
        return damage;
    }
    public float getRange() {
        return range;
    }
// -------------------------

    // Fungsi helper (tidak berubah)
    private Animation<TextureRegion> createAnimation(Texture sheet, int frameCount, float frameDuration, int frameWidth, int frameHeight, Animation.PlayMode playMode) {
        TextureRegion[][] tmp = TextureRegion.split(sheet, frameWidth, frameHeight);
        TextureRegion[] frames = new TextureRegion[frameCount];
        for (int i = 0; i < frameCount; i++) {
            frames[i] = tmp[0][i];
        }
        Animation<TextureRegion> anim = new Animation<>(frameDuration, frames);
        anim.setPlayMode(playMode);
        return anim;
    }

    // --- Fungsi Update (sedikit diubah) ---
    public void update(float deltaTime, ArrayList<Enemy> enemies) {
        stateTime += deltaTime;

        if (currentState == State.BUILDING) {
            if (buildAnimation.isAnimationFinished(stateTime)) {
                currentState = State.IDLE;
                level = 1; // Selesai dibangun -> jadi Level 1
                stateTime = 0f;
            }
            return;
        }

        if (currentState == State.UPGRADING) {
            // Cek apakah animasi "membangun" (yang kita pakai untuk upgrade) sudah selesai
            if (buildAnimation.isAnimationFinished(stateTime)) {
                level++;
                currentState = State.IDLE; // Kembali ke idle
                stateTime = 0f; // Reset timer untuk animasi idle
                upgradeSound.play(this.volume);

                // Tingkatkan stats setiap naik level
                this.range += 25f;
                this.fireRate -= 0.1f;
                this.damage += 15;
                this.upgradeCost = (int) (this.upgradeCost * 1.5f);
                // -------------------------

                System.out.println("UPGRADE SELESAI! Biaya next: " + this.upgradeCost);

                System.out.println("Range: " + this.range + ", FireRate: " + this.fireRate + ", Damage: " + this.damage);
                // -------------------------
            }
            return;
        }

        if (fireCooldown > 0) {
            fireCooldown -= deltaTime;
        }
        findTarget(enemies);
        if (currentTarget != null) {
            if (currentState == State.IDLE) stateTime = 0f;
            currentState = State.ATTACKING;
            if (fireCooldown <= 0) shoot();
        } else {
            if (currentState == State.ATTACKING) stateTime = 0f;
            currentState = State.IDLE;
        }
        for (int i = activeProjectiles.size() - 1; i >= 0; i--) {
            Projectile p = activeProjectiles.get(i);
            p.update(deltaTime);
            if (p.hit) activeProjectiles.remove(i);
        }
    }

    private void findTarget(ArrayList<Enemy> enemies) {
        if (currentTarget != null) {
            float distance = position.dst(currentTarget.position);
            if (distance > range || currentTarget.health <= 0) {
                currentTarget = null;
            }
        }
        if (currentTarget == null) {
            float closestDistance = range;
            for (Enemy enemy : enemies) {
                float distance = position.dst(enemy.position);
                if (distance <= closestDistance) {
                    closestDistance = distance;
                    currentTarget = enemy;
                }
            }
        }
    }

    private void shoot() {
        fireCooldown = fireRate;
        stateTime = 0f;
        shootSound.play(this.volume, 1.5f, 0f);
        Projectile newProjectile = new Projectile(projectileTexture, position, currentTarget, 200f, damage);
        activeProjectiles.add(newProjectile);
    }

    // --- Fungsi Draw (diperbarui) ---
    public void draw(SpriteBatch batch) {
        TextureRegion currentBaseFrame;

        if (currentState == State.BUILDING || currentState == State.UPGRADING) {
            currentBaseFrame = buildAnimation.getKeyFrame(stateTime);
        } else {
            currentBaseFrame = idleBaseTextures.get(level - 1);
        }

        batch.draw(
            currentBaseFrame,
            position.x - BASE_FRAME_WIDTH / 2,
            position.y - BASE_FRAME_HEIGHT / 2
        );

        boolean isRoofedLevel = (level == 3 || level == 6);

        if ((currentState == State.IDLE || currentState == State.ATTACKING) && !isRoofedLevel) {
            Animation<TextureRegion> currentUnitAnimation;
            if (currentState == State.ATTACKING) {
                currentUnitAnimation = attackAnimation;
            } else {
                currentUnitAnimation = idleAnimation;
            }
            TextureRegion currentUnitFrame = currentUnitAnimation.getKeyFrame(stateTime, true);

            float unitX = position.x - UNIT_FRAME_WIDTH / 2;
            float unitY = position.y - UNIT_FRAME_HEIGHT / 2 + -10;

            // Gambar unitnya di sini
            batch.draw(currentUnitFrame, unitX, unitY);
        }
        for (Projectile p : activeProjectiles) {
            p.draw(batch);
        }
    }
    public Rectangle getBounds() {
        return bounds;
    }
    public boolean isUpgradable() {
        return currentState != State.BUILDING &&
            currentState != State.UPGRADING && // <-- TAMBAHKAN INI
            level < maxLevel;
    }

    public void upgrade() {
        if (isUpgradable()) {
            currentState = State.UPGRADING;
            stateTime = 0f;
            System.out.println("Tower mulai upgrade ke Level " + (level + 1));

        }
    }
}

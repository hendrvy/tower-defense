package com.hens.towerdefense;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.audio.Sound;

public class Enemy {

    public enum State { WALKING, DYING }
    public State currentState;
    private float stateTime;

    public Vector2 position;
    public float speed;
    public int health;
    public boolean isReadyForRemoval = false;
    public int goldValue;
    public int damageToBase;
    public boolean reachedEnd;
    public float volume = 1.0f;

    private int maxHealth;
    private Texture healthBarTexture;
    private Sound deathSound;

    private Animation<TextureRegion> walkAnimation;
    private Animation<TextureRegion> deathAnimation;

    private Path path;
    private int currentWaypointIndex;
    private Vector2 targetWaypoint;

    // --- CONSTRUCTOR ---
    public Enemy(EnemyType type, Texture walkSheet, Texture deathSheet, Path path, Texture healthBarTexture, Sound deathSound) {
        this.path = path;
        this.currentWaypointIndex = 0;
        this.targetWaypoint = path.getWaypoint(currentWaypointIndex);
        this.position = new Vector2(targetWaypoint);

        this.healthBarTexture = healthBarTexture;
        this.deathSound = deathSound;
        this.currentState = State.WALKING;
        this.stateTime = 0f;
        this.reachedEnd = false;

        // Variabel untuk ukuran frame
        int frameWidth;
        int frameHeight;
        int walkFrameCount;
        int deathFrameCount;

        // --- Atur Stats berdasarkan Tipe Musuh ---
        switch (type) {
            case GOBLIN:
                this.speed = 60f;
                this.health = 150;
                this.goldValue = 15;
                this.damageToBase = 2;
                frameWidth = 48;
                frameHeight = 48;
                walkFrameCount = 6;
                deathFrameCount = 6;
                break;

            case WOLF:
                this.speed = 85f;
                this.health = 80;
                this.goldValue = 20;
                this.damageToBase = 3;
                frameWidth = 48;
                frameHeight = 48;
                walkFrameCount = 6;
                deathFrameCount = 6;
                break;

            case BEE:
                this.speed = 70f;
                this.health = 60;
                this.goldValue = 25;
                this.damageToBase = 2;
                frameWidth = 48;
                frameHeight = 48;
                walkFrameCount = 6;
                deathFrameCount = 6;
                break;

            case SLIME:
            default:
                this.speed = 45f;
                this.health = 100;
                this.goldValue = 10;
                this.damageToBase = 1;
                frameWidth = 32;
                frameHeight = 32;
                walkFrameCount = 6;
                deathFrameCount = 8;
                break;
        }

        this.maxHealth = this.health;

        walkAnimation = createAnimation(walkSheet, walkFrameCount, 0.1f, frameWidth, frameHeight, Animation.PlayMode.LOOP);
        deathAnimation = createAnimation(deathSheet, deathFrameCount, 0.1f, frameWidth, frameHeight, Animation.PlayMode.NORMAL);
    }

    // --- FUNGSI HELPER ---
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

    // --- Fungsi Update ---
    public void update(float deltaTime) {
        stateTime += deltaTime;

        if (health <= 0 && currentState == State.WALKING) {
            currentState = State.DYING;
            stateTime = 0f;
            deathSound.play(this.volume);
        }

        switch (currentState) {
            case WALKING:
                if (targetWaypoint == null) {
                    isReadyForRemoval = true;
                    reachedEnd = true;
                    return;
                }
                Vector2 direction = targetWaypoint.cpy().sub(position).nor();
                position.add(direction.scl(speed * deltaTime));
                if (position.dst(targetWaypoint) < 2f) {
                    currentWaypointIndex++;
                    targetWaypoint = path.getWaypoint(currentWaypointIndex);
                }
                break;
            case DYING:
                if (deathAnimation.isAnimationFinished(stateTime)) {
                    isReadyForRemoval = true;
                }
                break;
        }
    }

    // --- Fungsi Draw ---
    public void draw(SpriteBatch batch) {
        TextureRegion currentFrame;
        if (currentState == State.WALKING) {
            currentFrame = walkAnimation.getKeyFrame(stateTime, true);
        } else {
            currentFrame = deathAnimation.getKeyFrame(stateTime);
        }

        int frameWidth = currentFrame.getRegionWidth();

        if (currentState == State.WALKING && health < maxHealth) {
            float barWidth = frameWidth * 0.8f;
            float barHeight = 4;
            float barX = position.x + (frameWidth * 0.1f);
            float barY = position.y + currentFrame.getRegionHeight() + 5;

            float healthPercentage = (float) health / (float) maxHealth;

            batch.setColor(com.badlogic.gdx.graphics.Color.RED);
            batch.draw(healthBarTexture, barX, barY, barWidth, barHeight);
            batch.setColor(com.badlogic.gdx.graphics.Color.GREEN);
            batch.draw(healthBarTexture, barX, barY, barWidth * healthPercentage, barHeight);
            batch.setColor(com.badlogic.gdx.graphics.Color.WHITE);
        }

        if (!isReadyForRemoval) {
            batch.draw(currentFrame, position.x, position.y);
        }
    }
}

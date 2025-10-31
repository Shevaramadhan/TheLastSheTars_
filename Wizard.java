import greenfoot.*;

/**
 * Karakter Wizard — Hero dengan serangan jarak jauh (fireball).
 * Mengimplementasikan IRangedAttack dan menangani Game Over sendiri:
 * - tunggu animasi mati selesai
 * - tampilkan "GAME OVER" (sekali)
 * - 2 detik kemudian kembali ke StartMenuWorld
 */
public class Wizard extends Hero implements IRangedAttack {

    // === Konstanta animasi ===
    private static final int WALK_FRAME_COUNT = 7;
    private static final int IDLE_FRAME_COUNT = 8;
    private static final int ATTACK_FRAME_COUNT = 16;
    private static final int HURT_FRAME_COUNT = 4;
    private static final int DIE_FRAME_COUNT = 4;

    private static final int WALK_ANIM_SPEED = 3;
    private static final int IDLE_ANIM_SPEED = 6;
    private static final int ATTACK_ANIM_SPEED = 2;
    private static final int HURT_ANIM_SPEED = 5;
    private static final int DIE_ANIM_SPEED = 10;

    private static final int ATTACK_SPAWN_FRAME = 8; // frame ke berapa fireball muncul

    // === Gambar animasi ===
    private GreenfootImage[] walkFramesRight, walkFramesLeft;
    private GreenfootImage[] idleFramesRight, idleFramesLeft;
    private GreenfootImage[] attackFramesRight, attackFramesLeft;
    private GreenfootImage[] hurtFramesRight, hurtFramesLeft;
    private GreenfootImage[] dieFramesRight, dieFramesLeft;

    // === State dan variabel animasi ===
    private boolean isMoving = false;
    private boolean isAttacking = false;
    private boolean isHurt = false;
    private boolean hasSpawnedFireball = false;
    private boolean isDeadLocal = false; // flag internal untuk animasi mati

    private int walkCurrentFrame = 0, walkAnimCounter = 0;
    private int idleCurrentFrame = 0, idleAnimCounter = 0;
    private int attackCurrentFrame = 0, attackAnimCounter = 0;
    private int hurtCurrentFrame = 0, hurtAnimCounter = 0;
    private int dieCurrentFrame = 0, dieAnimCounter = 0;
    
    private GreenfootSound walkSound = new GreenfootSound("Walk.mp3"); // Ganti nama file jika perlu
    private boolean isWalkSoundPlaying = false;

    // === Game Over control ===
    private int gameOverDelay = -1;       // -1 = belum mulai countdown
    private boolean gameOverShown = false;

    // === Constructor ===
    public Wizard() {
        super(60, 4, 8); // HP 60, speed 4, damage 10
        loadAnimations();
        // safety: jika load gagal, beri default image
        if (idleFramesRight != null && idleFramesRight.length > 0) {
            setImage(idleFramesRight[0]);
        } else {
            setImage(new GreenfootImage(40, 40));
        }
    }

    // === Act utama ===
    @Override
    public void act() {
        super.act();

        // Jika sudah mati, mainkan animasi kematian dan handle Game Over
        if (!isAlive) {
            animateDeath();
            return;
        }

        // Jika sedang hurt, mainkan animasi hurt terlebih dahulu
        if (isHurt) {
            animateHurt();
            return;
        }

        // Jika sedang menyerang, mainkan animasi serang
        if (isAttacking) {
            animateAttack();
            return;
        }

        // Jika tidak kondisi khusus, gerak seperti biasa
        // (move dipanggil oleh super.act() -> move())
    }

    // === Pergerakan dasar ===
    @Override
    public void move() {
        if (isAttacking || isHurt || !isAlive) return;

        int dx = 0, dy = 0;
        isMoving = false;

        if (Greenfoot.isKeyDown("left")) { dx -= speed; facing = "left"; isMoving = true; }
        if (Greenfoot.isKeyDown("right")) { dx += speed; facing = "right"; isMoving = true; }
        if (Greenfoot.isKeyDown("up")) { dy -= speed; isMoving = true; }
        if (Greenfoot.isKeyDown("down")) { dy += speed; isMoving = true; }

        setLocationWithBoundaries(getX() + dx, getY() + dy);
        animateWalkIdle();

        if (Greenfoot.isKeyDown("space")) {
            attack();
        }
    }

    // === Logika serangan ===
    @Override
    public void attack() {
        if (!isAttacking && !isHurt && isAlive) {
            startAttack();
        }
    }

    private void startAttack() {
        isAttacking = true;
        isMoving = false;
        attackCurrentFrame = 0;
        attackAnimCounter = 0;
        hasSpawnedFireball = false;
        Greenfoot.playSound("Charge.mp3");
    }

    private void animateAttack() {
        attackAnimCounter++;
        if (attackAnimCounter >= ATTACK_ANIM_SPEED) {
            attackAnimCounter = 0;

            // Spawn fireball pada frame tertentu
            if (attackCurrentFrame == ATTACK_SPAWN_FRAME && !hasSpawnedFireball) {
                shootProjectile(); // pakai method dari interface
                hasSpawnedFireball = true;
            }

            attackCurrentFrame++;
            if (attackCurrentFrame >= ATTACK_FRAME_COUNT) {
                isAttacking = false;
                attackCurrentFrame = 0;
            } else {
                GreenfootImage frame = facing.equals("right")
                    ? attackFramesRight[attackCurrentFrame]
                    : attackFramesLeft[attackCurrentFrame];
                if (frame != null) setImage(frame);
            }
        }
    }

    // === Implementasi IRangedAttack ===
    @Override
    public void shootProjectile() {
        if (getWorld() == null) return;
        int spawnX = getX() + (facing.equals("right") ? 40 : -40);

        // Jika Fireball constructor menerima (owner, movingRight) seperti versimu:
        Fireball fb = new Fireball(this, facing.equals("right"));
        // Jika kamu mengubah Fireball supaya menerima damage/speed/aoe,
        // ganti pemanggilan di sini sesuai signature baru.
        getWorld().addObject(fb, spawnX, getY());
    }

    @Override
    public int getProjectileDamage() {
        return 8; // nilai default, Fireball bisa juga punya internal damage
    }

    @Override
    public int getProjectileSpeed() {
        return 8;
    }

    // === Animasi jalan & diam ===
    private void animateWalkIdle() {
        if (isMoving) {
            walkAnimCounter++;
            if (walkAnimCounter >= WALK_ANIM_SPEED) {
                walkAnimCounter = 0;
                walkCurrentFrame = (walkCurrentFrame + 1) % WALK_FRAME_COUNT;
                GreenfootImage frame = facing.equals("right")
                    ? walkFramesRight[walkCurrentFrame]
                    : walkFramesLeft[walkCurrentFrame];
                if (frame != null) setImage(frame);
            }
        } else {
            idleAnimCounter++;
            if (idleAnimCounter >= IDLE_ANIM_SPEED) {
                idleAnimCounter = 0;
                idleCurrentFrame = (idleCurrentFrame + 1) % IDLE_FRAME_COUNT;
                GreenfootImage frame = facing.equals("right")
                    ? idleFramesRight[idleCurrentFrame]
                    : idleFramesLeft[idleCurrentFrame];
                if (frame != null) setImage(frame);
            }
        }
    }

    // === Animasi terluka ===
    @Override
    protected void onHurt() {
        if (!isAlive || isHurt) return;
        isHurt = true;
        isAttacking = false;
        hurtCurrentFrame = 0;
        hurtAnimCounter = 0;
        Greenfoot.playSound("Hurt.mp3");
    }

    private void animateHurt() {
        hurtAnimCounter++;
        if (hurtAnimCounter >= HURT_ANIM_SPEED) {
            hurtAnimCounter = 0;
            hurtCurrentFrame++;
            if (hurtCurrentFrame >= HURT_FRAME_COUNT) {
                isHurt = false;
                hurtCurrentFrame = 0;
            } else {
                GreenfootImage frame = facing.equals("right")
                    ? hurtFramesRight[hurtCurrentFrame]
                    : hurtFramesLeft[hurtCurrentFrame];
                if (frame != null) setImage(frame);
            }
        }
    }

    // === Animasi kematian & Game Over handling ===
    @Override
    protected void onDeath() {
        // dipanggil dari Hero.takeDamage -> die() -> onDeath()
        // kita cuma set flag local dan biarkan animateDeath mengurus sisanya
        isDeadLocal = true;
        dieCurrentFrame = 0;
        dieAnimCounter = 0;
        Greenfoot.playSound("Death.mp3");
    }

    private void animateDeath() {
        // play death animation frames
        if (dieCurrentFrame < DIE_FRAME_COUNT) {
            dieAnimCounter++;
            if (dieAnimCounter >= DIE_ANIM_SPEED) {
                dieAnimCounter = 0;
                GreenfootImage frame = facing.equals("right")
                    ? dieFramesRight[dieCurrentFrame]
                    : dieFramesLeft[dieCurrentFrame];
                if (frame != null) setImage(frame);
                dieCurrentFrame++;
            }
            return;
        }

        // animasi selesai: tunjukkan last frame
        GreenfootImage lastFrame = facing.equals("right")
            ? dieFramesRight[DIE_FRAME_COUNT - 1]
            : dieFramesLeft[DIE_FRAME_COUNT - 1];
        if (lastFrame != null) setImage(lastFrame);

        // beri tahu Hero/World bahwa animasi mati sudah selesai
        deathAnimationFinished = true; // field ada di Hero

        // show "GAME OVER" ONCE and start countdown
        if (!gameOverShown && getWorld() != null) {
            showGameOverText();
            gameOverShown = true;
            gameOverDelay = 120; // 2 detik (jika 60 fps)
        }

        // countdown -> pindah ke StartMenuWorld
        if (gameOverDelay > 0) {
            gameOverDelay--;
        } else if (gameOverDelay == 0) {
            // guard world not null
            if (getWorld() != null) {
                Greenfoot.setWorld(new StartMenuWorld());
            }
        }
    }

    private void showGameOverText() {
        if (getWorld() == null) return;
        GreenfootImage text = new GreenfootImage("GAME OVER", 60, Color.RED, new Color(0, 0, 0, 0));
        Actor gameOverText = new Actor() {};
        gameOverText.setImage(text);
        getWorld().addObject(gameOverText, getWorld().getWidth() / 2, 100);
    }

    // === Load Animasi ===
    private void loadAnimations() {
        walkFramesRight = loadFrames("Walk.png", WALK_FRAME_COUNT);
        walkFramesLeft = mirrorFrames(walkFramesRight);
        idleFramesRight = loadFrames("Idle.png", IDLE_FRAME_COUNT);
        idleFramesLeft = mirrorFrames(idleFramesRight);
        attackFramesRight = loadFrames("Magic_sphere.png", ATTACK_FRAME_COUNT);
        attackFramesLeft = mirrorFrames(attackFramesRight);
        hurtFramesRight = loadFrames("Wizard_Hurt.png", HURT_FRAME_COUNT);
        hurtFramesLeft = mirrorFrames(hurtFramesRight);
        dieFramesRight = loadFrames("Wizard_dead.png", DIE_FRAME_COUNT);
        dieFramesLeft = mirrorFrames(dieFramesRight);
    }

    private GreenfootImage[] loadFrames(String filename, int frameCount) {
        GreenfootImage sheet = new GreenfootImage(filename);
        int frameWidth = sheet.getWidth() / frameCount;
        int frameHeight = sheet.getHeight();
        GreenfootImage[] frames = new GreenfootImage[frameCount];
        for (int i = 0; i < frameCount; i++) {
            frames[i] = new GreenfootImage(frameWidth, frameHeight);
            frames[i].drawImage(sheet, -i * frameWidth, 0);
        }
        return frames;
    }

    private GreenfootImage[] mirrorFrames(GreenfootImage[] frames) {
        GreenfootImage[] mirrored = new GreenfootImage[frames.length];
        for (int i = 0; i < frames.length; i++) {
            mirrored[i] = new GreenfootImage(frames[i]);
            mirrored[i].mirrorHorizontally();
        }
        return mirrored;
    }
}

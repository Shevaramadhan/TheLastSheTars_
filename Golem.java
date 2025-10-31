import greenfoot.*;
import java.util.Random;

/**
 * Golem — Boss enemy. Menggunakan frame terpisah:
 * Golem_idle1..4, Golem_walk1..8, Golem_rocket1..9, Golem_shield1..8,
 * Golem_melee1..7, Golem_laser1..7, Golem_heal1..10, Golem_dead1..14
 *
 * Implementasi: turunan Enemy & IRangedAttack
 */
public class Golem extends Enemy implements IRangedAttack {
    // === KONSTANTA ===
    private static final int MAX_HP = 150;

    // --- Anim arrays ---
    private GreenfootImage[] idle, walk, rocket, shield, melee, laser, heal, dead;

    // --- anim control ---
    private int frameIndex = 0;
    private int animTimer = 0;
    private int animDelayIdle = 8;
    private int animDelayWalk = 6;
    private int animDelayAttack = 5;

    // --- state flags ---
    private boolean isAttacking = false;
    private boolean isDead = false;
    private boolean invincible = false;
    private int invincibleTimer = 0;
    private boolean healedOnce = false;
    private boolean isFiringLaser = false;  // 🔥 Tambahan penting
    private int laserTimer = 0;             // 🔥 Tambahan penting
    private final int LASER_DURATION = 100; // misal 100 frame (≈2 detik) 

    // --- gameplay params ---
    private final int ATTACK_COOLDOWN_BASE = 90;
    private int attackCooldown = 0;

    private Random rng = new Random();
    
    // === 🎵 SFX ===
    private GreenfootSound sfxSpawn = new GreenfootSound("Boss1.mp3");
    private GreenfootSound sfxDeath = new GreenfootSound("Boss_death.mp3");
    private GreenfootSound sfxMelee = new GreenfootSound("Melee.mp3");

    public Golem() {
        super(MAX_HP, 2, 10, 500);
        loadAnimations();
        setImage(idle[0]);
        // 🔊 Mainkan SFX spawn saat Golem muncul
        sfxSpawn.play();
    }

    @Override
    public void act() {
        if (!isAlive) return;

        // === Efek shield ===
        if (invincible) {
            invincibleTimer--;
            if (invincibleTimer <= 0) invincible = false;
        }

        // === Kematian ===
        if (health <= 0 && !isDead) onDeath();

        // === Heal otomatis ===
        if (!healedOnce && health > 0 && health <= (MAX_HP * 0.25)) beginHeal();

        // === Sedang mati ===
        if (isDead) {
            performDeathStep();
            return;
        }

        // === Jika sedang laser ===
        if (isFiringLaser) {
            performLaserStep();
            return;
        }

        // === Sedang animasi attack biasa ===
        if (isAttacking) {
            performAttackStep();
            return;
        }

        if (attackCooldown > 0) attackCooldown--;

        move();
    }

    // -------------------------
    // Movement
    // -------------------------
    @Override
    public void move() {
        // 🔹 Cegah gerakan selama laser aktif
        if (isAttacking || isDead || isFiringLaser) return;

        Hero h = findHero();
        if (h == null) {
            animateIdle();
            return;
        }

        faceTarget();
        double distance = getDistanceTo(h);

        if (distance > attackRange - 20) {
            int dx = h.getX() - getX();
            int dy = h.getY() - getY();
            double dist = Math.sqrt(dx*dx + dy*dy);
            if (dist != 0) {
                int nx = getX() + (int)(speed * dx / dist);
                int ny = getY() + (int)(speed * dy / dist);
                setLocation(nx, ny);
            }
            animateWalk();
        } else {
            animateIdle();
            attack();
        }
    }

    // -------------------------
    // Attack
    // -------------------------
    @Override
    public void attack() {
        if (isDead || isAttacking || isFiringLaser) return;
        if (attackCooldown > 0) return;

        Hero h = findHero();
        if (h == null) return;

        faceTarget();
        if (getDistanceTo(h) > attackRange) return;

        chooseAttack();
        attackCooldown = ATTACK_COOLDOWN_BASE;
    }

    private enum AttackType { NONE, ROCKET, LASER, MELEE, SHIELD, HEAL }
    private AttackType currentAttack = AttackType.NONE;
    private int attackFramePointer = 0;

    private void chooseAttack() {
        int r = rng.nextInt(100);
        if (r < 10) beginLaser();
        else if (r < 50) beginRocket();
        else if (r < 70) beginShield();
        else beginMelee();
    }

    private void beginRocket() {
        currentAttack = AttackType.ROCKET;
        isAttacking = true;
        attackFramePointer = 0;
        setImageFacing(rocket[0]);
    }

    private void beginLaser() {
        currentAttack = AttackType.LASER;
        isAttacking = true;
        isFiringLaser = true;  // 🔥 tandai sedang laser
        laserTimer = LASER_DURATION;
        attackFramePointer = 0;
        setImageFacing(laser[0]);
    }

    private void beginMelee() {
        currentAttack = AttackType.MELEE;
        isAttacking = true;
        attackFramePointer = 0;
        setImageFacing(melee[0]);
    }

    private void beginShield() {
        currentAttack = AttackType.SHIELD;
        isAttacking = true;
        invincible = true;
        invincibleTimer = 2 * 60;
        attackFramePointer = 0;
        setImageFacing(shield[0]);
    }

    private void beginHeal() {
        currentAttack = AttackType.HEAL;
        isAttacking = true;
        healedOnce = true;
        attackFramePointer = 0;
        setImageFacing(heal[0]);
    }

    // -------------------------
    // Perform attack
    // -------------------------
    private void performAttackStep() {
        animTimer++;
        if (animTimer % animDelayAttack != 0) return;
        animTimer = 0;

        GreenfootImage[] anim = switch (currentAttack) {
            case ROCKET -> rocket;
            case LASER -> laser;
            case MELEE -> melee;
            case SHIELD -> shield;
            case HEAL -> heal;
            default -> idle;
        };

        if (attackFramePointer < anim.length) {
            setImageFacing(anim[attackFramePointer]);
            if (attackFramePointer == anim.length / 2) triggerAttackEffect();
            attackFramePointer++;
        } else {
            // Jika laser, tetap diam sampai durasi selesai
            if (currentAttack == AttackType.LASER) return;
            isAttacking = false;
            currentAttack = AttackType.NONE;
        }
    }

    // 🔥 Tambahan — kontrol animasi laser agar Golem diam selama animasi berlangsung
    private void performLaserStep() {
        animTimer++;
        if (animTimer % animDelayAttack != 0) return;
        animTimer = 0;

        if (laser != null && attackFramePointer < laser.length) {
            setImageFacing(laser[attackFramePointer]);
            if (attackFramePointer == laser.length / 2) triggerAttackEffect();
            attackFramePointer++;
        }

        laserTimer--;
        if (laserTimer <= 0 || attackFramePointer >= laser.length) {
            isFiringLaser = false;
            isAttacking = false;
            currentAttack = AttackType.NONE;
        }
    }

    private void triggerAttackEffect() {
        switch (currentAttack) {
            case ROCKET -> spawnTwoRockets();
            case LASER -> spawnLaser();
            case MELEE -> {doMeleeDamage(); sfxMelee.play();
            }
            case HEAL -> {
                health += (int)(MAX_HP * 0.5);
                if (health > MAX_HP) health = MAX_HP;
            }
            default -> {}
        }
    }

    private void performDeathStep() {
        animTimer++;
        if (animTimer % animDelayAttack != 0) return;
        if (dead == null) { getWorld().removeObject(this); return; }
        if (frameIndex < dead.length) {
            setImage(dead[frameIndex]);
            frameIndex++;
        } else {
            if (getWorld() != null) getWorld().removeObject(this);
        }
    }

    // -------------------------
    // Projectile & Damage
    // -------------------------
    private void spawnTwoRockets() {
        Hero target = findHero();
        if (target == null || getWorld() == null) return;

        int offsetX = (facing.equals("right") ? 1 : -1) * (getImage().getWidth() / 2 + 2);
        getWorld().addObject(new Rocket(target, getX() + offsetX, getY() - 20), getX() + offsetX, getY() - 20);
        getWorld().addObject(new Rocket(target, getX() + offsetX, getY() + 20), getX() + offsetX, getY() + 20);
    }

    // Ganti method spawnLaser() yang lama di Golem.java dengan ini:

// di dalam method spawnLaser() di Golem.java

private void spawnLaser() {
    Hero target = findHero();
    if (target == null || getWorld() == null) return;

    int offsetY = -getImage().getHeight() / 7; 
    int startX = getX();
    int startY = getY() + offsetY;

    double angleRad = Math.atan2(target.getY() - startY, target.getX() - startX);
    int angleDegrees = (int) Math.toDegrees(angleRad);
    
    // Perhatikan perubahan di sini: kita mengirimkan posisi awal (startX, startY)
    Laser laser = new Laser(angleDegrees, startX, startY);
    
    // ... sisa kode untuk menghitung spawnX dan spawnY ...
    int originalLaserWidth = 150; 
    int scaleFactor = 5;         
    int finalLaserLength = originalLaserWidth * scaleFactor;
    int shiftDistance = finalLaserLength / 2;
    int spawnX = startX + (int) (Math.cos(angleRad) * shiftDistance);
    int spawnY = startY + (int) (Math.sin(angleRad) * shiftDistance);
    
    getWorld().addObject(laser, spawnX, spawnY);
}

    private void doMeleeDamage() {
        Hero h = findHero();
        if (h != null && getDistanceTo(h) <= 100) h.takeDamage(attackDamage);
    }

    // -------------------------
    // Animasi dasar
    // -------------------------
    private void animateIdle() {
        if (idle == null) return;
        animTimer++;
        if (animTimer % animDelayIdle != 0) return;
        frameIndex = (frameIndex + 1) % idle.length;
        setImageFacing(idle[frameIndex]);
    }

    private void animateWalk() {
        if (walk == null) return;
        animTimer++;
        if (animTimer % animDelayWalk != 0) return;
        frameIndex = (frameIndex + 1) % walk.length;
        setImageFacing(walk[frameIndex]);
    }

    private void setImageFacing(GreenfootImage img) {
        if (img == null) return;
        if (facing.equals("right")) setImage(img);
        else {
            GreenfootImage mirrored = new GreenfootImage(img);
            mirrored.mirrorHorizontally();
            setImage(mirrored);
        }
    }

    private GreenfootImage[] loadFrames(String baseName, int count) {
        GreenfootImage[] frames = new GreenfootImage[count];
        for (int i = 0; i < count; i++) {
            frames[i] = new GreenfootImage(baseName + (i + 1) + ".png");
            frames[i].scale(frames[i].getWidth() * 3, frames[i].getHeight() * 3);
        }
        return frames;
    }

    private void loadAnimations() {
        idle = loadFrames("Golem_idle", 4);
        walk = loadFrames("Golem_walk", 8);
        rocket = loadFrames("Golem_rocket", 9);
        shield = loadFrames("Golem_shield", 8);
        melee = loadFrames("Golem_melee", 7);
        laser = loadFrames("Golem_laser", 7);
        heal = loadFrames("Golem_heal", 10);
        dead = loadFrames("Golem_dead", 14);
    }

    @Override
    public void takeDamage(int damage) {
        if (!isAlive || invincible) return;
        super.takeDamage(damage);
    }

    @Override
    protected void onDeath() {
        sfxDeath.play(); // 🔊 mainkan SFX mati
          // 🔇 hentikan SFX spawn saat Golem mati
    if (sfxSpawn != null && sfxSpawn.isPlaying()) {
        sfxSpawn.stop();
    }
        isDead = true;
        isAttacking = false;
        frameIndex = 0;
        animTimer = 0;
    }

    @Override
    public void shootProjectile() {
        spawnTwoRockets();
    }

    @Override
    public int getProjectileDamage() { return 50; }

    @Override
    public int getProjectileSpeed() { return 5; }
}

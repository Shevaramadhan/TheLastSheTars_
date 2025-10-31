import greenfoot.*;

/**
 * Archer — karakter hero dengan serangan jarak jauh (panah).
 * Mengimplementasikan IRangedAttack untuk menembak Arrow ke arah musuh.
 * Sekarang sudah memiliki sistem Game Over seperti Samurai & Wizard.
 */
public class Archer extends Hero implements IRangedAttack {
    // --- Animasi ---
    private GreenfootImage[] idle, walk, attack, hurt, dead;
    private GreenfootImage[] idleLeft, walkLeft, attackLeft, hurtLeft, deadLeft;

    // --- Status ---
    private boolean isShooting = false;
    private boolean isHurt = false;
    private boolean isDead = false;
    private int frame = 0;
    private int animationDelay = 6;
    private int animationTimer = 0;

    // --- Attack logic ---
    private int attackFrame = 0;
    private int attackTimer = 0;
    private int attackSpeed = 4;
    private int shootCooldown = 0;
    private int shootCooldownTime = 5;

    // --- Projectile setting ---
    private int projectileSpeed = 10;
    private int projectileDamage = 5;
    private int arrowOffsetX = 30;
    private int arrowOffsetY = 10;
    private int archerScale = 150;
    private int attackRange = 350;

    private int hurtFrame = 0;
    private int hurtTimer = 0;
    private int deadFrame = 0;
    private int deadTimer = 0;

    // --- Game Over handler ---
    private boolean gameOverShown = false;
    private int gameOverDelay = 30; // delay sebelum kembali ke main menu
    private GreenfootSound walkSound = new GreenfootSound("Walk.mp3"); // Ganti nama file jika perlu
    private boolean isWalkSoundPlaying = false;

    public Archer() {
        super(60, 4, 6);
        loadAnimations();
        setImage(idle[0]);
        scaleArcher(archerScale);
    }

    @Override
    public void act() {
        if (isDead) {
            animateDeath();
            return;
        }
        if (isHurt) {
            animateHurt();
            return;
        }

        move();
    }

    @Override
    public void takeDamage(int amount) {
        if (isDead || isHurt) return;
        super.takeDamage(amount);
        Greenfoot.playSound("Hurt.mp3");
        if (getHealth() > 0) {
            isHurt = true;
            frame = 0;
        } else {
            onDeath();
        }
    }

    @Override
    protected void onDeath() {
        isDead = true;
        frame = 0;
        deadFrame = 0;
        deadTimer = 0;
        Greenfoot.playSound("Death.mp3");
    }

    @Override
    public void move() {
        if (isShooting) {
            animateAttack();
            return;
        }

        boolean moving = handleMovement();
        animate(moving);

        if (shootCooldown > 0) shootCooldown--;
        attack();
    }

    private boolean handleMovement() {
        boolean moving = false;
        int x = getX(), y = getY();

        if (Greenfoot.isKeyDown("left")) { x -= speed; facing = "left"; moving = true; }
        if (Greenfoot.isKeyDown("right")) { x += speed; facing = "right"; moving = true; }
        if (Greenfoot.isKeyDown("up")) { y -= speed; moving = true; }
        if (Greenfoot.isKeyDown("down")) { y += speed; moving = true; }

        setLocationWithBoundaries(x, y);
        return moving;
    }

    @Override
    public void attack() {
        if (Greenfoot.isKeyDown("space") && shootCooldown <= 0) {
            Enemy target = findNearestEnemy();
            if (target != null) {
                facing = (target.getX() > getX()) ? "right" : "left";
            }

            isShooting = true;
            attackFrame = 0;
            attackTimer = 0;
            shootCooldown = shootCooldownTime;
            Greenfoot.playSound("Arrow.mp3");
        }
    }

    private void animate(boolean moving) {
        animationTimer++;
        if (animationTimer % animationDelay != 0) return;
        animationTimer = 0;

        GreenfootImage[] frames = moving ?
                (facing.equals("right") ? walk : walkLeft)
                : (facing.equals("right") ? idle : idleLeft);

        frame = (frame + 1) % frames.length;
        setImage(frames[frame]);
    }

    private void animateAttack() {
        attackTimer++;
        if (attackTimer % attackSpeed != 0) return;
        attackTimer = 0;

        GreenfootImage[] anim = facing.equals("right") ? attack : attackLeft;

        if (attackFrame < anim.length) {
            setImage(anim[attackFrame]);

            if (attackFrame == anim.length / 2) {
                shootProjectile();
            }

            attackFrame++;
        } else {
            isShooting = false;
            attackFrame = 0;
        }
    }

    private void animateHurt() {
        GreenfootImage[] anim = facing.equals("right") ? hurt : hurtLeft;
        if (frame < anim.length) {
            setImage(anim[frame]);
            frame++;
        } else {
            isHurt = false;
            frame = 0;
        }
    }

  
private void animateDeath() {
    deadTimer++;
    if (deadTimer % 8 != 0) return;
    GreenfootImage[] anim = facing.equals("right") ? dead : deadLeft;

    if (deadFrame < anim.length) {
        setImage(anim[deadFrame]);
        deadFrame++;
        return;
    }

    // Setelah animasi mati selesai
    setImage(anim[anim.length - 1]);

    if (!gameOverShown) {
        gameOverShown = true;
        showGameOverText(); // tampilkan tulisan Game Over di atas tengah
        return;
    }

    // Tunggu sebentar sebelum balik ke menu
    if (gameOverDelay > 0) {
        gameOverDelay--;
    } else {
        if (getWorld() != null) {
            Greenfoot.setWorld(new StartMenuWorld()); // ganti sesuai nama kelas main menu kamu
        }
    }
}

/**
 * Menampilkan tulisan "GAME OVER" di tengah atas layar
 */
private void showGameOverText() {
    if (getWorld() == null) return;

    GreenfootImage text = new GreenfootImage("GAME OVER", 80, Color.RED, new Color(0,0,0,0));
    Actor gameOverText = new Actor() {
        { setImage(text); }
    };

    // posisi di atas tengah
    getWorld().addObject(gameOverText, getWorld().getWidth() / 2, 100);
}



    // === Implementasi IRangedAttack ===
    @Override
    public void shootProjectile() {
        Enemy target = findNearestEnemy();
        if (target == null || getWorld() == null) return;

        int spawnX = getX() + (facing.equals("right") ? arrowOffsetX : -arrowOffsetX);
        int spawnY = getY() + arrowOffsetY;

        HArrow harrow = new HArrow(target, projectileSpeed, projectileDamage, facing);
        getWorld().addObject(harrow, spawnX, spawnY);
    }

    @Override
    public int getProjectileDamage() { return projectileDamage; }

    @Override
    public int getProjectileSpeed() { return projectileSpeed; }

    private Enemy findNearestEnemy() {
        if (getWorld() == null) return null;
        java.util.List<Enemy> enemies = getWorld().getObjects(Enemy.class);
        if (enemies.isEmpty()) return null;

        Enemy nearest = null;
        double minDist = Double.MAX_VALUE;
        for (Enemy e : enemies) {
            double d = Math.hypot(e.getX() - getX(), e.getY() - getY());
            if (d < minDist) {
                minDist = d;
                nearest = e;
            }
        }
        return nearest;
    }

    // === Animasi loader ===
    private void loadAnimations() {
        idle = loadFrames("Archer_idle", 5);
        idleLeft = mirrorFrames(idle);
        walk = loadFrames("Archer_walk", 8);
        walkLeft = mirrorFrames(walk);
        attack = loadFrames("Archer_attack", 11);
        attackLeft = mirrorFrames(attack);
        hurt = loadFrames("Archer_hurt", 5);
        hurtLeft = mirrorFrames(hurt);
        dead = loadFrames("Archer_dead", 6);
        deadLeft = mirrorFrames(dead);
    }

    private GreenfootImage[] loadFrames(String baseName, int count) {
        GreenfootImage[] frames = new GreenfootImage[count];
        for (int i = 0; i < count; i++) {
            frames[i] = new GreenfootImage(baseName + (i + 1) + ".png");
        }
        return frames;
    }

    private GreenfootImage[] mirrorFrames(GreenfootImage[] src) {
        GreenfootImage[] out = new GreenfootImage[src.length];
        for (int i = 0; i < src.length; i++) {
            out[i] = new GreenfootImage(src[i]);
            out[i].mirrorHorizontally();
        }
        return out;
    }

    private void scaleArcher(int percent) {
        for (GreenfootImage[] set : new GreenfootImage[][]{idle, walk, attack, hurt, dead,
                idleLeft, walkLeft, attackLeft, hurtLeft, deadLeft}) {
            for (GreenfootImage img : set) {
                int w = img.getWidth() * percent / 100;
                int h = img.getHeight() * percent / 100;
                img.scale(w, h);
            }
        }
    }
}

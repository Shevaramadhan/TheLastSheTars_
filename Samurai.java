import greenfoot.*;

public class Samurai extends Hero {
    private GreenfootImage[] idleImages, walkImages;
    private GreenfootImage[] attack1Images, attack2Images, attack3Images;
    private GreenfootImage[] idleImagesLeft, walkImagesLeft;
    private GreenfootImage[] attack1ImagesLeft, attack2ImagesLeft, attack3ImagesLeft;
    private GreenfootImage[] hurtImages, hurtImagesLeft;
    private GreenfootImage[] deadImages, deadImagesLeft;

    private int frame = 0;
    private int animationDelay = 3;
    private int animationTimer = 0;

    // --- status ---
    private boolean isAttacking = false;
    private boolean isHurt = false;
    private boolean isDead = false;

    // --- attack system (pakai combo window seperti dulu) ---
    private int currentAttack = 0;
    private int attackFrame = 0;
    private int attackAnimationTimer = 0;   
    private int attackAnimationSpeed = 4;  // cepat lagi
    private int comboWindow = 0;
    private final int MAX_COMBO_WINDOW = 20; // 0.3 detik
    private int gameOverDelay = 30; // 120 tick = 2

    // --- animasi hurt/dead ---
    private int hurtFrame = 0;
    private int hurtTimer = 0;
    private int deadFrame = 0;
    private int deadTimer = 0;
    
    private GreenfootSound walkSound = new GreenfootSound("Walk.mp3"); // Ganti nama file jika perlu
    private boolean isWalkSoundPlaying = false;

    public Samurai() {
        super(80, 4, 10);
        loadAnimations();
        setImage(idleImages[0]);
    }

    @Override
    public void act() {
        // meskipun isAlive false, tetap mainkan animasi death
        if (isDead) { animateDeath(); return; }
        if (isHurt) { animateHurt(); return; }

        move();
    }

    @Override
    public void move() {
        if (isAttacking) {
            animateAttack();
            
            // TAMBAHKAN INI: Berhenti jalan jika menyerang
            stopWalkSound();
            
        } else {
            boolean moving = handleMovement();
            animate(moving);
            
            // TAMBAHKAN LOGIKA INI:
            if (moving) {
                playWalkSound();
            } else {
                stopWalkSound();
            }
            
            attack();

            if (comboWindow > 0) {
                comboWindow--;
                if (comboWindow == 0) currentAttack = 0;
            }
        }
    }

    @Override
    public void attack() {
        // === PERBAIKAN DI SINI ===
        // Ganti 'getKey()' menjadi 'isKeyDown()'
        if (Greenfoot.isKeyDown("space")) {
        // =========================
            if (currentAttack == 0) startAttack(1);
            else if (comboWindow > 0) startAttack(currentAttack + 1);
        }
    }

    private void startAttack(int attackNumber) {
        isAttacking = true;
        currentAttack = attackNumber;
        attackFrame = 0;
        attackAnimationTimer = 0;
        comboWindow = 0;
        Greenfoot.playSound("SwordA.mp3");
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

    private void animate(boolean moving) {
        animationTimer++;
        if (animationTimer % animationDelay != 0) return;
        animationTimer = 0;

        int oldX = getX(), oldY = getY();
        GreenfootImage[] frames = moving
                ? (facing.equals("right") ? walkImages : walkImagesLeft)
                : (facing.equals("right") ? idleImages : idleImagesLeft);
        frame = (frame + 1) % frames.length;
        setImage(frames[frame]);
        setLocation(oldX, oldY);
    }

    /**
     * Memainkan suara jalan (loop) jika belum diputar.
     */
    private void playWalkSound() {
        if (!isWalkSoundPlaying) {
            walkSound.playLoop();
            isWalkSoundPlaying = true;
        }
    }

    /**
     * Menghentikan suara jalan jika sedang diputar.
     */
    private void stopWalkSound() {
        if (isWalkSoundPlaying) {
            walkSound.stop();
            isWalkSoundPlaying = false;
        }
    }
    
    
    
    
private void animateAttack() {
    attackAnimationTimer++;
    if (attackAnimationTimer % attackAnimationSpeed != 0) return;
    attackAnimationTimer = 0;

    GreenfootImage[] anim = null, animLeft = null;
    switch (currentAttack) {
        case 1 -> { anim = attack1Images; animLeft = attack1ImagesLeft; }
        case 2 -> { anim = attack2Images; animLeft = attack2ImagesLeft; }
        case 3 -> { anim = attack3Images; animLeft = attack3ImagesLeft; }
    }

    int oldX = getX(), oldY = getY();

    if (attackFrame < anim.length) {
        setImage(facing.equals("right") ? anim[attackFrame] : animLeft[attackFrame]);

        // 💥 DAMAGE LOGIC di tengah animasi (Area Attack Depan Saja)
        if (attackFrame == anim.length / 2) {
            int attackRadius = 100; // jangkauan area pedang
            java.util.List<Enemy> enemies = getObjectsInRange(attackRadius, Enemy.class);

            for (Enemy e : enemies) {
                int dx = e.getX() - getX();
                if ((facing.equals("right") && dx > 0) ||
                    (facing.equals("left") && dx < 0)) {

                    e.takeDamage(damage);
                }
            }
        }

        attackFrame++;
    } else {
        isAttacking = false;
        attackFrame = 0;

        if (currentAttack == 3) {
            currentAttack = 0;
            comboWindow = 0;
        } else {
            comboWindow = MAX_COMBO_WINDOW;
        }
    }

    setLocation(oldX, oldY);
}





    // --- animasi hurt ---
    private void animateHurt() {
        hurtTimer++;
        if (hurtTimer % 8 != 0) return;
        GreenfootImage[] anim = facing.equals("right") ? hurtImages : hurtImagesLeft;

        if (hurtFrame < anim.length) {
            setImage(anim[hurtFrame]);
            hurtFrame++;
        } else {
            isHurt = false;
            hurtFrame = 0;
        }
    }

    // --- animasi death ---
  private void animateDeath() {
    deadTimer++;
    if (deadTimer % 10 != 0) return; // kecepatan animasi

    GreenfootImage[] anim = facing.equals("right") ? deadImages : deadImagesLeft;

    if (deadFrame < anim.length) {
    setImage(anim[deadFrame]);
    deadFrame++;
} else {
    setImage(anim[anim.length - 1]);

    // Pastikan tulisan GAME OVER ditampilkan satu kali
    if (gameOverDelay == 25) { // tampil sekali di awal fase delay
        GreenfootImage gameOverImg = new GreenfootImage("GAME OVER", 60, Color.RED, new Color(0,0,0,0));
        Actor gameOverText = new Actor() {};
        gameOverText.setImage(gameOverImg);
        getWorld().addObject(gameOverText, getWorld().getWidth() / 2, 120);
    }

    // Kurangi waktu delay (2 detik saja)
    gameOverDelay--;

    if (gameOverDelay <= 0) {
        Greenfoot.setWorld(new StartMenuWorld());
    }
}
}





    @Override
    protected void onHurt() {
        isHurt = true;
        hurtFrame = 0;
        hurtTimer = 0;
        Greenfoot.playSound("Hurt.mp3");
        stopWalkSound();

    }

    @Override
    protected void onDeath() {
        isDead = true;
        deadFrame = 0;
        deadTimer = 0;
        Greenfoot.playSound("Death.mp3");
        stopWalkSound();
    }

    private void loadAnimations() {
        idleImages = loadFrames("samurai_idle.png", 6);
        idleImagesLeft = mirrorFrames(idleImages);
        walkImages = loadFrames("samurai_walk.png", 8);
        walkImagesLeft = mirrorFrames(walkImages);
        attack1Images = loadFrames("samurai_attack1.png", 6);
        attack1ImagesLeft = mirrorFrames(attack1Images);
        attack2Images = loadFrames("samurai_attack2.png", 4);
        attack2ImagesLeft = mirrorFrames(attack2Images);
        attack3Images = loadFrames("samurai_attack3.png", 3);
        attack3ImagesLeft = mirrorFrames(attack3Images);
        hurtImages = loadFrames("samurai_hurt.png", 2);
        hurtImagesLeft = mirrorFrames(hurtImages);
        deadImages = loadFrames("samurai_dead.png", 3);
        deadImagesLeft = mirrorFrames(deadImages);
    }

    private GreenfootImage[] loadFrames(String file, int count) {
        GreenfootImage sheet = new GreenfootImage(file);
        int w = sheet.getWidth() / count;
        int h = sheet.getHeight();
        GreenfootImage[] frames = new GreenfootImage[count];
        for (int i = 0; i < count; i++) {
            frames[i] = getSubImage(sheet, i * w, 0, w, h);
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

    private GreenfootImage getSubImage(GreenfootImage sheet, int x, int y, int w, int h) {
        GreenfootImage sub = new GreenfootImage(w, h);
        sub.drawImage(sheet, -x, -y);
        return sub;
    }
}

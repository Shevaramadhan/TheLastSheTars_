import greenfoot.*;

/**
 * SkeletonArcher — musuh jarak jauh yang menembakkan panah ke posisi terakhir hero berdiri.
 * Menggunakan proyektil (Arrow) untuk menyerang Hero dari jarak aman.
 */
public class SkeletonArcher extends Enemy implements IRangedAttack {

    private int spawnDelay = 30;
    private GreenfootImage[] idleImages, walkImages, shootImages;
    private GreenfootImage[] idleImagesLeft, walkImagesLeft, shootImagesLeft;
    private GreenfootImage[] hurtImages, hurtImagesLeft, deadImages, deadImagesLeft;

    private int frame = 0;
    private int animationDelay = 6;
    private int animationTimer = 0;
    private int currentAttack = 0;
    private int hurtFrame = 0;
    private int deadFrame = 0;

    private boolean isShooting = false;
    private boolean isHurt = false;
    private boolean isDead = false;

    private int shootFrame = 0;
    private int shootTimer = 0;
    private int attackCooldown = 0;

    // Konstanta serangan
    private final int ATTACK_COOLDOWN_TIME = 150;
    private final int SHOOT_SPEED = 6;
    private final int PROJECTILE_DAMAGE = 3;
    private final int PROJECTILE_SPEED = 6;
    private final int ATTACK_RANGE_RANGED = 300;

    // Target terakhir hero
    private int targetX;
    private int targetY;

    public SkeletonArcher() {
        super(15, 2, 5, 500); // health=12, speed=2, damage=3, range=400
        loadAnimations();
        setImage(idleImages[0]);
    }

    @Override
    public void act() {
        if (spawnDelay > 0) { spawnDelay--; animate(false); return; }
        if (isDead) { animateDeath(); return; }
        if (isHurt) { animateHurt(); return; }
        super.act();
    }

    @Override
    public void move() {
        if (isShooting) { animateShoot(); return; }
        if (attackCooldown > 0) attackCooldown--;

        Hero hero = findHero();
        if (hero == null) { animate(false); return; }

        faceTarget();
        double distance = getDistanceTo(hero);

        if (distance > attackRange) {
            moveToward(hero);
            animate(true);
        } else if (distance < 10) {
            moveAwayFrom(hero);
            animate(true);
        } else {
            animate(false);
            attack();
        }
    }

    private void moveToward(Hero hero) {
        int dx = hero.getX() - getX();
        int dy = hero.getY() - getY();
        double distance = Math.sqrt(dx * dx + dy * dy);
        if (distance == 0) return;
        int newX = getX() + (int)(speed * dx / distance);
        int newY = getY() + (int)(speed * dy / distance);
        setLocation(newX, newY);
    }

    private void moveAwayFrom(Hero hero) {
        int dx = hero.getX() - getX();
        int direction = dx > 0 ? -1 : 1;
        setLocation(getX() + direction * speed, getY());
    }

    @Override
    public void attack() {
        if (attackCooldown > 0 || isShooting) return;

        Hero hero = findHero();
        if (hero == null) return;
        if (getDistanceTo(hero) > attackRange) return;

        // Simpan posisi hero terakhir
        targetX = hero.getX();
        targetY = hero.getY();

        isShooting = true;
        shootFrame = 0;
        shootTimer = 0;
        attackCooldown = ATTACK_COOLDOWN_TIME;
        
        // TAMBAHKAN BARIS INI:
        Greenfoot.playSound("Arrow.mp3");
    }

    private void animateShoot() {
        shootTimer++;
        if (shootTimer % SHOOT_SPEED != 0) return;
        shootTimer = 0;

        GreenfootImage[] anim = facing.equals("right") ? shootImages : shootImagesLeft;

        if (shootFrame < anim.length) {
            setImage(anim[shootFrame]);
            // Tembakkan panah di tengah animasi
            if (shootFrame == anim.length / 2) {
                shootProjectile();
            }
            shootFrame++;
        } else {
            isShooting = false;
            shootFrame = 0;
        }
    }

 @Override
public void shootProjectile() {
    if (getWorld() == null) return;
    Hero hero = findHero();
    if (hero == null) return;

    int targetX = hero.getX();
    int targetY = hero.getY();
    int startX = getX();
    int startY = getY() - 20; // sedikit di dada archer
    boolean facingRight = facing.equals("right");

    Arrow arrow = new Arrow(this, facingRight, PROJECTILE_DAMAGE, PROJECTILE_SPEED,
                            startX, startY, targetX, targetY);
    getWorld().addObject(arrow, startX, startY);
}




    @Override
    public int getProjectileDamage() { return PROJECTILE_DAMAGE; }

    @Override
    public int getProjectileSpeed() { return PROJECTILE_SPEED; }

    private void animate(boolean isMoving) {
        animationTimer++;
        if (animationTimer % animationDelay != 0) return;
        animationTimer = 0;

        GreenfootImage[] frames = isMoving
            ? (facing.equals("right") ? walkImages : walkImagesLeft)
            : (facing.equals("right") ? idleImages : idleImagesLeft);

        frame = (frame + 1) % frames.length;
        setImage(frames[frame]);
    }

    private void animateHurt() {
        GreenfootImage[] anim = facing.equals("right") ? hurtImages : hurtImagesLeft;
        setImage(anim[0]);
        isHurt = false;
    }

    private void animateDeath() {
        GreenfootImage[] anim = facing.equals("right") ? deadImages : deadImagesLeft;
        setImage(anim[deadFrame]);
        deadFrame++;
        if (deadFrame >= anim.length && getWorld() != null) {
            getWorld().removeObject(this);
        }
    }

    @Override
    public void takeDamage(int damage) {
        if (isDead || isHurt) return;
        health -= damage;
        if (health <= 0) onDeath();
        else isHurt = true;
    }

    @Override
    protected void onDeath() {
        isDead = true;
        isAlive = false;
        deadFrame = 0;
        // TAMBAHKAN BARIS INI:
        Greenfoot.playSound("Skeleton_death.mp3");
    }

    private void loadAnimations() {
        idleImages = loadFrames("Sarcher_Idle.png", 7);
        idleImagesLeft = mirrorFrames(idleImages);
        walkImages = loadFrames("Sarcher_Walk.png", 8);
        walkImagesLeft = mirrorFrames(walkImages);
        shootImages = loadFrames("Sarcher_Shot1.png", 15);
        shootImagesLeft = mirrorFrames(shootImages);
        hurtImages = loadFrames("Sarcher_Hurt.png", 2);
        hurtImagesLeft = mirrorFrames(hurtImages);
        deadImages = loadFrames("Sarcher_dead.png", 5);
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

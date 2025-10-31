import greenfoot.*;  // (World, Actor, GreenfootImage, Greenfoot and MouseInfo)

/**
 * Write a description of class CMinotaur here.
 * 
 * @author (your name) 
 * @version (a version number or a date)
 */
public class CMinotaur extends Enemy
{
    
  

    private int spawnDelay = 30; // 0.5 detik diam dulu saat spawn

    // Animasi kanan/kiri
    private GreenfootImage[] idleImages, walkImages;
    private GreenfootImage[] attack1Images, attack2Images, attack3Images;;
    private GreenfootImage[] idleImagesLeft, walkImagesLeft;
    private GreenfootImage[] attack1ImagesLeft, attack2ImagesLeft, attack3ImagesLeft;
    private GreenfootImage[] hurtImages, hurtImagesLeft;
    private GreenfootImage[] deadImages, deadImagesLeft;

    // Variabel animasi
    private int frame = 0;
    private int animationDelay = 6;
    private int animationTimer = 0;

    // Status
    private boolean isAttacking = false;
    private boolean isHurt = false;
    private boolean isDead = false; // tetap dipakai, tapi disinkronkan dgn isAlive
    private int currentAttack = 0;
    private int attackFrame = 0;
    private int attackTimer = 0;
    private int attackCooldown = 0;

    private int hurtFrame = 0;
    private int hurtTimer = 0;
    private int deadFrame = 0;
    private int deadTimer = 0;

    // Konstanta waktu
    private final int ATTACK_COOLDOWN_TIME = 60;  // 1 detik antar serangan baru
    private final int POST_ATTACK_DELAY = 30;     // 0.5 detik jeda antar animasi serangan
    private final int ATTACK_SPEED = 6;           // frame delay per animasi attack

    public CMinotaur() {
        super(45, 2, 11, 90); // health=15, speed=2, damage=2, range=60
        loadAnimations();
        setImage(idleImages[0]);
    }

    @Override
    public void act() {
        // tunggu beberapa frame dulu biar animasi normal
        if (spawnDelay > 0) {
            spawnDelay--;
            animate(false);
            return;
        }

        // sinkronisasi awal setelah spawn
        if (spawnDelay == 0) {
            animationTimer = Greenfoot.getRandomNumber(animationDelay);
            attackCooldown = Greenfoot.getRandomNumber(ATTACK_COOLDOWN_TIME / 2);
            spawnDelay = -1;
            animate(false);
            return;
        }

        // status check
        if (isDead) { animateDeath(); return; }
        if (isHurt) { animateHurt(); return; }

        super.act(); // panggil logika move() dari Enemy
    }

    // =========================================================
    // === Gerak & Serangan
    // =========================================================
    @Override
    public void move() {
        if (isAttacking) { animateAttack(); return; }
        if (attackCooldown > 0) attackCooldown--;

        Hero hero = findHero();
        if (hero == null) { animate(false); return; }

        faceTarget();
        double distance = getDistanceTo(hero);

        if (distance > attackRange - 10) {
            moveToward(hero);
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

    @Override
    public void attack() {
        if (attackCooldown > 0 || isAttacking) return;

        Hero hero = findHero();
        if (hero == null) return;
        if (getDistanceTo(hero) > attackRange) return;

        // random attack 1–3
        currentAttack = Greenfoot.getRandomNumber(3) + 1;
        isAttacking = true;
        attackFrame = 0;
        attackTimer = 0;
        attackCooldown = ATTACK_COOLDOWN_TIME;
        
        Greenfoot.playSound("Minotaur_attack.mp3");
    }

    // =========================================================
    // === Animasi utama
    // =========================================================
    private void animate(boolean isMoving) {
        animationTimer++;
        if (animationTimer % animationDelay != 0) return;
        animationTimer = 0;

        int oldX = getX(), oldY = getY();
        GreenfootImage[] frames = isMoving
                ? (facing.equals("right") ? walkImages : walkImagesLeft)
                : (facing.equals("right") ? idleImages : idleImagesLeft);
        frame = (frame + 1) % frames.length;
        setImage(frames[frame]);
        setLocation(oldX, oldY);
    }

    private void animateAttack() {
        attackTimer++;
        if (attackTimer % ATTACK_SPEED != 0) return;
        attackTimer = 0;

        GreenfootImage[] anim = switch (currentAttack) {
            case 1 -> (facing.equals("right") ? attack1Images : attack1ImagesLeft);      
            case 2 -> (facing.equals("right") ? attack2Images : attack2ImagesLeft);
            case 3 -> (facing.equals("right") ? attack3Images : attack3ImagesLeft);
            default -> null;
        };

        int oldX = getX(), oldY = getY();

        if (attackFrame < anim.length) {
            setImage(anim[attackFrame]);

            // damage di tengah animasi
            if (attackFrame == anim.length / 2) {
                Hero hero = findHero();
                if (hero != null && getDistanceTo(hero) <= attackRange) {
                    hero.takeDamage(attackDamage);
                }
            }

            attackFrame++;
        } else {
            isAttacking = false;
            attackFrame = 0;
            attackCooldown = POST_ATTACK_DELAY;
        }

        setLocation(oldX, oldY);
    }

    private void animateHurt() {
        hurtTimer++;
        if (hurtTimer % 8 != 0) return;
        GreenfootImage[] anim = facing.equals("right") ? hurtImages : hurtImagesLeft;

        if (hurtFrame < anim.length) {
            setImage(anim[hurtFrame]);
            hurtFrame++;
        } else {
            hurtFrame = 0;
            isHurt = false;
        }
    }

    private void animateDeath() {
        deadTimer++;
        if (deadTimer % 8 != 0) return;
        GreenfootImage[] anim = facing.equals("right") ? deadImages : deadImagesLeft;

        if (deadFrame < anim.length) {
            setImage(anim[deadFrame]);
            deadFrame++;
        } else {
            getWorld().removeObject(this);
        }
    }

    // =========================================================
    // === Damage system
    // =========================================================
    @Override
    public void takeDamage(int damage) {
        if (isDead || isHurt) return;

        health -= damage;
        if (health > 0) {
            isHurt = true;
            hurtFrame = 0;
            hurtTimer = 0;

            // knockback
            int knockback = 20;
            int newX = getX() + (facing.equals("right") ? -knockback : knockback);
            setLocation(newX, getY());
        } else {
            onDeath(); // aktifkan animasi mati
        }
    }

    @Override
    protected void onDeath() {
        // sinkronkan dengan superclass
        isDead = true;
        isAlive = false;
        deadFrame = 0;
        deadTimer = 0;
        
        Greenfoot.playSound("Minotaur_death.mp3");
    }

    // =========================================================
    // === Load animasi
    // =========================================================
    private void loadAnimations() {
        idleImages = loadFrames("cminotaur_idle.png", 10);
        idleImagesLeft = mirrorFrames(idleImages);
        walkImages = loadFrames("cminotaur_walk.png",12);
        walkImagesLeft = mirrorFrames(walkImages);
        attack1Images = loadFrames("cminotaur_attack1.png", 5);
        attack1ImagesLeft = mirrorFrames(attack1Images);
        attack2Images = loadFrames("cminotaur_attack2.png", 5);
        attack2ImagesLeft = mirrorFrames(attack1Images);
        attack3Images = loadFrames("cminotaur_attack3.png", 5);
        attack3ImagesLeft = mirrorFrames(attack1Images);
        hurtImages = loadFrames("cminotaur_hurt.png", 3);
        hurtImagesLeft = mirrorFrames(hurtImages);
        deadImages = loadFrames("cminotaur_dead.png", 5);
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




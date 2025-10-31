import greenfoot.*;
import java.util.List;

/**
 * Kelas Fireball - proyektil sihir dengan damage area (AOE)
 * dan deteksi tabrakan yang lebih akurat.
 */
public class Fireball extends Actor {

    private static final int FRAME_COUNT = 9;
    private static final int ANIM_SPEED = 4;
    private GreenfootImage[] frames;
    private int currentFrame = 0;
    private int animCounter = 0;

    // Gerakan
    private int speed = 8;
    private Actor owner;
    private int damage = 8;
    private int aoeRadius = 60; // radius damage area

    public Fireball(Actor owner, boolean movingRight) {
        this.owner = owner;
        loadAnimation();

        if (!movingRight) {
            mirrorAllFrames();
            speed = -speed;
        }
        setImage(frames[0]);
    }

    public void act() {
        if (getWorld() == null) return;
        moveFireball();
        animate();
        checkCollisionAndDamage();
    }

    private void moveFireball() {
        setLocation(getX() + speed, getY());
        if (isAtEdge() && getWorld() != null) {
            getWorld().removeObject(this);
        }
    }

    private void animate() {
        animCounter++;
        if (animCounter >= ANIM_SPEED) {
            animCounter = 0;
            currentFrame = (currentFrame + 1) % FRAME_COUNT;
            if (frames != null && frames.length > 0)
                setImage(frames[currentFrame]);
        }
    }

    /**
     * Cek tabrakan akurat & beri damage area
     */
  private void checkCollisionAndDamage() {
    if (getWorld() == null) return;

    // ambil semua musuh yang bisa kena tabrakan langsung
    List<IDamageable> targets = getObjectsInRange(30, IDamageable.class);
    boolean hitSomething = false;

    for (IDamageable target : targets) {
        if (target == owner) continue;
        hitSomething = true;
    }

    // jika mengenai siapa pun
    if (hitSomething) {
        applyAreaDamage(); // 💥 beri damage area
        if (getWorld() != null) getWorld().removeObject(this);
        return;
    }

    // hapus jika keluar layar
    if (isAtEdge() && getWorld() != null) {
        getWorld().removeObject(this);
    }
}



    /**
     * Memberikan damage ke semua musuh di sekitar lokasi tumbukan.
     */
    private void applyAreaDamage() {
        if (getWorld() == null) return;
        List<IDamageable> nearbyEnemies = getObjectsInRange(aoeRadius, IDamageable.class);

        for (IDamageable enemy : nearbyEnemies) {
            Actor targetActor = (Actor) enemy;
            if (targetActor == owner) continue; // skip pemilik
            enemy.takeDamage(damage);
        }

        // efek visual kecil (opsional)
        GreenfootImage blast = new GreenfootImage(aoeRadius * 2, aoeRadius * 2);
        blast.setColor(new Color(255, 100, 0, 80));
        blast.fillOval(0, 0, aoeRadius * 2, aoeRadius * 2);
        Actor explosion = new Actor() {{ setImage(blast); }};
        getWorld().addObject(explosion, getX(), getY());
        Greenfoot.delay(1);
        getWorld().removeObject(explosion);
    }

    private void loadAnimation() {
        frames = new GreenfootImage[FRAME_COUNT];
        GreenfootImage sheet = new GreenfootImage("Charge_1.png");

        int frameWidth = sheet.getWidth() / FRAME_COUNT;
        int frameHeight = sheet.getHeight();

        for (int i = 0; i < FRAME_COUNT; i++) {
            frames[i] = new GreenfootImage(frameWidth, frameHeight);
            frames[i].drawImage(sheet, -i * frameWidth, 0);
        }
    }

    private void mirrorAllFrames() {
        if (frames == null) return;
        for (GreenfootImage f : frames) {
            if (f != null) f.mirrorHorizontally();
        }
    }
}

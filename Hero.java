import greenfoot.*;

/**
 * Abstract class Hero — dasar semua karakter pemain (seperti Samurai).
 * Sekarang sudah mengimplementasikan IDamageable supaya bisa ikut sistem damage umum.
 */
public abstract class Hero extends Actor implements IDamageable {

    // --- Atribut dasar ---
    protected int health;
    protected int speed;
    protected int damage;
    protected boolean isAlive = true;
    protected String facing = "right";
    protected int maxHealth; 
    protected boolean deathAnimationFinished = false;


    // --- Batas wilayah gerak (sesuai peta) ---
    protected final int TOP_BOUNDARY = 130;
    protected final int BOTTOM_BOUNDARY = 350;

    // --- Konstruktor ---
    public Hero(int health, int speed, int damage) {
        this.health = health;
        this.maxHealth = health;
        this.speed = speed;
        this.damage = damage;
    }

    // --- Method utama ---
    @Override
    public void act() {
        if (!isAlive) return; // tidak bertindak kalau sudah mati
        move();
    }

    // --- Method abstrak (diisi oleh subclass seperti Samurai) ---
    public abstract void move();
    public abstract void attack();

    // --- Pembatas gerak ---
    protected void setLocationWithBoundaries(int x, int y) {
        // batas atas dan bawah
        if (y < TOP_BOUNDARY) y = TOP_BOUNDARY;
        if (y > BOTTOM_BOUNDARY) y = BOTTOM_BOUNDARY;

        // batas kiri-kanan
      /*  int halfWidth = getImage().getWidth() / 2;
        if (x < halfWidth) x = halfWidth;
        if (x > getWorld().getWidth() - halfWidth) {
            x = getWorld().getWidth() - halfWidth;
        }*/

        setLocation(x, y);
    }

    // =======================================================
    // === Implementasi dari interface IDamageable ============
    // =======================================================

    @Override
    public void takeDamage(int amount) {
        if (!isAlive) return;
        health -= amount;

        if (health <= 0) {
            health = 0;
            die();
        } else {
            onHurt();
            System.out.println("Attempting to add DamageNumber...");
        }
        
        if (getWorld() != null) { // Pastikan masih di world
             // Buat objek DamageNumber baru
             DamageNumber dmgNum = new DamageNumber(amount);
             // Tambahkan ke world di posisi Hero saat ini
             // Mungkin perlu sedikit offset agar pas di atas kepala
             getWorld().addObject(dmgNum, getX(), getY() - 30); // Sesuaikan Y offset
        }
        // ==========================

        if (health <= 0) {
            health = 0;
            die();
        } else {
            onHurt();
        }
    }

    @Override
    public int getHealth() {
        return health;
    }

    @Override
    public boolean isDead() {
        return !isAlive;
    }

    // =======================================================
    // === Metode tambahan Hero ===============================
    // =======================================================

    protected void die() {
        isAlive = false;
        onDeath(); // animasi mati bisa diatur di subclass (Samurai)
    }

    // --- Hook methods (diisi di subclass) ---
    protected void onHurt() {}
    protected void onDeath() {}

    // --- Getter umum ---
    public int getDamage() {
        return damage;
    }

    public boolean isAlive() {
        return isAlive;
    }
    public int getMaxHealth() {
         // Pastikan variabel maxHealth sudah ada di atas dan diset di constructor
         return this.maxHealth;
    }
    
    public boolean isDeathAnimationDone() {
    return !isAlive && deathAnimationFinished;
}

}

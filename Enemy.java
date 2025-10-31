import greenfoot.*;  // (World, Actor, GreenfootImage, Greenfoot and MouseInfo)

/**
 * Abstract class Enemy — dasar untuk semua musuh.
 * @version (Refactor - Perbaikan Constructor & takeDamage v2) // Versi diperbarui
 */
public abstract class Enemy extends Actor implements IMoveable, IAttackable, IDamageable
{
    protected int health;
    protected int maxHealth; // Pastikan ini ada
    protected int speed;
    protected int attackDamage;
    protected int attackRange;
    protected boolean isAlive = true;
    protected String facing = "left";
    protected EnemyHealthBar myHealthBar;

    /**
     * Constructor Enemy
     */
    public Enemy(int health, int speed, int attackDamage, int attackRange) {
        this.health = health;
        // === PERBAIKAN 1: Inisialisasi maxHealth ===
        this.maxHealth = health; // Set maxHealth ke HP awal
        // ==========================================
        this.speed = speed;
        this.attackDamage = attackDamage;
        this.attackRange = attackRange;
    }

    /**
     * Dipanggil saat ditambahkan ke World. Membuat HealthBar.
     */
    @Override
    protected void addedToWorld(World world) {
        // Cek null world untuk keamanan
        if (world == null) return;
        myHealthBar = new EnemyHealthBar(this);
        // Tambahkan di posisi awal, offset diatur oleh EnemyHealthBar.yOffset
        world.addObject(myHealthBar, getX(), getY() - 50); // Sesuaikan Y offset awal
    }

    /**
     * Metode Act utama.
     */
   @Override
public void act() {
    if (!isAlive) return; // kalau sudah mati jangan apa-apa

    // 🔥 Tambahan baru:
    // Jika hero sudah mati, semua musuh berhenti menyerang & masuk kondisi idle
    Hero hero = findHero();
    if (hero == null || !hero.isAlive()) {
        // Panggil animasi idle dasar (jika class musuh punya)
        try {
            java.lang.reflect.Method idleMethod = this.getClass().getDeclaredMethod("animate", boolean.class);
            idleMethod.setAccessible(true);
            idleMethod.invoke(this, false); // false artinya tidak bergerak
        } catch (Exception e) {
            // kalau musuh tidak punya animasi idle, abaikan
        }
        return; // hentikan semua aksi lainnya
    }

    // lanjutkan logika normal
    move();
}


    // --- Kontrak Abstract ---
    public abstract void move();
    public abstract void attack();

    // --- Implementasi IDamageable ---
    /**
     * Mengurangi HP, memanggil onHurt/onDeath, dan menampilkan angka damage.
     */
    @Override // Menandakan implementasi dari IDamageable
    public void takeDamage(int damage) {
        if (!isAlive) return; // Jangan damage jika sudah mati

        // === DEBUG PRINT: HP Sebelum ===
        // System.out.println("Enemy takeDamage called! Amount: " + damage + ", Current HP: " + health);

        health -= damage; // Kurangi HP
        System.out.println("Enemy HP after damage: " + health);

        // === DEBUG PRINT: HP Sesudah ===
        // System.out.println("Enemy HP after damage: " + health);

        // --- Munculkan Angka Damage ---
        if (getWorld() != null) {
             DamageNumber dmgNum = new DamageNumber(damage);
             // === DEBUG PRINT: Menambah Angka ===
             
             getWorld().addObject(dmgNum, getX(), getY() - 40); // Sesuaikan Y offset
             System.out.println(">>> Enemy Spawned DamageNumber: " + damage);
        }
        // -----------------------------

        if (health <= 0) {
            health = 0;
            onDeath(); // Panggil hook kematian
            // Hapus println yang salah tempat
        } else {
            // === PERBAIKAN 2: Panggil onHurt() ===
            System.out.println(">>> Enemy getWorld() is NULL when trying to spawn DamageNumber!"); // DEBUG TAMBAHAN
            onHurt(); // Panggil hook terluka jika tidak mati
            // ===================================
        }
    }

    @Override // Menandakan implementasi dari IDamageable
    public int getHealth() {
        return health;
    }

    /**
     * Mengembalikan HP maksimum (untuk HealthBar).
     * Pastikan interface IDamageable juga punya getMaxHealth().
     */
    @Override // Menandakan implementasi dari IDamageable (jika ada di interface)
    public int getMaxHealth() {
        return this.maxHealth; // Baca dari variabel
    }

    @Override // Menandakan implementasi dari IDamageable
    public boolean isDead() {
        return !isAlive;
    }

    // --- Fungsi Bantu ---
    protected Hero findHero() {
        if (getWorld() == null) return null;
        return (Hero) getWorld().getObjects(Hero.class).stream().findFirst().orElse(null);
    }
    protected double getDistanceTo(Hero hero) {
        if (hero == null) return Double.MAX_VALUE;
        int dx = hero.getX() - getX();
        int dy = hero.getY() - getY();
        return Math.sqrt(dx * dx + dy * dy);
    }
    protected void faceTarget() {
        Hero hero = findHero();
        if (hero == null) return;
        facing = (hero.getX() > getX()) ? "right" : "left";
    }

    // --- Logika Kematian ---
    /** Hook method, di-override anak untuk animasi mati */
    protected void onDeath() {
        die(); // Default panggil die()
    }
    /** Hook method, di-override anak untuk animasi hurt */
    protected void onHurt() {
        // Kosong di sini
    }
    /** Menyetel status mati & hapus objek */
    protected void die() {
        if (!isAlive) return;
        isAlive = false;
        // Hapus health bar
        if (myHealthBar != null && myHealthBar.getWorld() != null) {
            getWorld().removeObject(myHealthBar);
        }
        // Hapus diri sendiri
        if (getWorld() != null) {
            getWorld().removeObject(this);
        }
    }
}
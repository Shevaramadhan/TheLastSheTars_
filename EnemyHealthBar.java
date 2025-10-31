import greenfoot.*;  // (World, Actor, GreenfootImage, Greenfoot and MouseInfo)
// (Tidak perlu import Color jika sudah pakai greenfoot.Color)

/**
 * HealthBar ini menampilkan HP dari Enemy target dan mengikutinya.
 * Dibuat secara otomatis oleh Enemy saat ditambahkan ke World.
 *
 * @author (Nama Kamu)
 * @version (Final - Otomatis)
 */
public class EnemyHealthBar extends Actor
{
    // === Variabel Pengaturan Tampilan (Bisa diubah) ===
    private int barWidth = 50;  // Lebar bar (lebih kecil untuk musuh)
    private int barHeight = 8;  // Tinggi bar (lebih tipis)
    private int yOffset = 50;   // Jarak vertikal DARI PUSAT Enemy (sesuaikan agar pas di atas kepala)
    private Color borderColor = Color.BLACK;
    private Color backgroundColor = Color.GRAY;
    private Color healthColor = Color.GREEN; // Warna HP musuh
    protected int maxHealth;
    
    

    // === Variabel Internal ===
    private GreenfootImage barImage; // Kanvas gambar
    private Enemy targetEnemy;       // Referensi ke musuh yg diawasi

    /**
     * Constructor EnemyHealthBar. Membutuhkan target Enemy.
     */
    public EnemyHealthBar(Enemy target)
    {
        // Pastikan target tidak null saat constructor dipanggil
        if (target == null) {
             System.err.println("EnemyHealthBar Error: Target Enemy cannot be null!");
             this.targetEnemy = null;
             // Buat gambar kosong saja agar tidak error
             barImage = new GreenfootImage(1, 1);
        } else {
             this.targetEnemy = target;
             barImage = new GreenfootImage(barWidth, barHeight);
             updateBar();    // Gambar awal
             // Posisi awal akan diatur oleh addedToWorld
        }
        setImage(barImage);
    }

    /**
     * Dipanggil saat Actor ditambahkan ke World.
     * Atur posisi awal agar langsung pas.
     */
    @Override
    public void addedToWorld(World world) {
        followTarget(); // Atur posisi awal saat ditambahkan
    }


    /**
     * Metode Act - Update bar dan posisi setiap frame.
     */
    public void act()
    {
        // Cek apakah target masih valid (ada di world)
        // Pengecekan targetEnemy != null penting jika constructor gagal
        if (targetEnemy != null && targetEnemy.getWorld() != null) {
            updateBar();
            followTarget(); // Terus update posisi
        } else {
            // Jika target hilang (mati & dihapus), hapus diri sendiri
            if (getWorld() != null) {
                getWorld().removeObject(this);
            }
        }
    }
    
    /**
     * Menggambar ulang bar HP berdasarkan HP target.
     */
    private void updateBar()
    {
        // Pastikan target masih ada
        if (targetEnemy == null) return;

        int currentHealth = targetEnemy.getHealth(); // Panggil getter Enemy
        int maxHealth = targetEnemy.getMaxHealth();   // Panggil getter Enemy

        // Pencegahan error
        if (currentHealth < 0) currentHealth = 0;
        if (maxHealth <= 0) maxHealth = 1; // Hindari division by zero

        System.out.println("EnemyHealthBar Update - Current: " + currentHealth + ", Max: " + maxHealth);
        // Hitung lebar bar HP
        int healthWidth = (int) (((double)currentHealth / maxHealth) * barWidth);
        System.out.println("  -> Calculated Width: " + healthWidth);

        // Pastikan lebar tidak negatif atau terlalu besar (jika HP > Max HP)
        if (healthWidth < 0) healthWidth = 0;
        if (healthWidth > barWidth) healthWidth = barWidth;


        // Gambar ulang
        barImage.clear(); // Hapus gambar lama
        barImage.setColor(backgroundColor); // Latar belakang abu-abu
        barImage.fillRect(0, 0, barWidth, barHeight);
        barImage.setColor(healthColor); // HP saat ini (hijau)
        barImage.fillRect(0, 0, healthWidth, barHeight);
        barImage.setColor(borderColor); // Border hitam
        barImage.drawRect(0, 0, barWidth - 1, barHeight - 1); // -1 agar border pas
        setImage(barImage); // Tampilkan gambar baru
    }

    /**
     * Mengatur posisi HealthBar agar mengikuti target Enemy.
     */
    private void followTarget()
    {
        // Pastikan target masih ada dan masih di world
        if (targetEnemy == null || targetEnemy.getWorld() == null) return;

        // Atur posisi di atas kepala target (sesuaikan yOffset)
        setLocation(targetEnemy.getX(), targetEnemy.getY() - yOffset);
    }
}
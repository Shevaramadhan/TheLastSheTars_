import greenfoot.*;  // (World, Actor, GreenfootImage, Greenfoot and MouseInfo)
// Tidak perlu 'import java.awt.Color;' jika pakai greenfoot.Color

/**
 * HealthBar ini menampilkan HP dari Actor target (Hero).
 * Dia akan menggambar ulang dirinya sendiri setiap frame.
 *
 * @author (Nama Kamu)
 * @version (Versi 15.2 - Final)
 */
public class HealthBar extends Actor
{
    // === Variabel Pengaturan Tampilan (Bisa diubah) ===
    private int barWidth = 200; // Lebar total bar HP
    private int barHeight = 20; // Tinggi total bar HP
    private Color borderColor = Color.BLACK; // Warna border (pakai greenfoot.Color)
    private Color backgroundColor = Color.GRAY; // Warna latar belakang (pakai greenfoot.Color)
    private Color healthColor = Color.RED; // Warna HP saat ini (pakai greenfoot.Color)

    // === Variabel Internal ===
    private GreenfootImage barImage; // Gambar tempat kita menggambar
    private Hero targetHero; // Target kita adalah Hero (sudah rename dari Player)

    /**
     * Constructor HealthBar.
     * Membutuhkan Hero mana yang harus 'diawasi'.
     */
    public HealthBar(Hero target) // Parameter diganti ke Hero
    {
        this.targetHero = target; // Simpan referensi ke Hero

        // Buat gambar kosong seukuran bar
        barImage = new GreenfootImage(barWidth, barHeight);

        // Atur gambar Actor ini ke gambar bar yg baru dibuat
        setImage(barImage);

        // Gambar bar HP untuk pertama kalinya
        updateBar();
    }

    /**
     * Metode Act - berjalan terus menerus.
     * Tugas utamanya adalah menggambar ulang bar HP.
     */
    public void act()
    {
        // Jika target Hero kita belum hilang (belum mati/dihapus)
        // dan masih ada di world
        if (targetHero != null && targetHero.getWorld() != null) {
            updateBar(); // Perbarui tampilan bar
        } else {
            // Jika Hero sudah hilang, hapus HealthBar ini juga
            if (getWorld() != null) { // Pastikan HealthBar masih di world
                getWorld().removeObject(this);
            }
        }
    }

    /**
     * Metode utama untuk menggambar ulang bar HP.
     */
    private void updateBar()
    {
        // Pastikan target masih valid
        if (targetHero == null) return;

        // 1. Dapatkan HP saat ini dan HP maks dari Hero target
        int currentHealth = targetHero.getHealth();
        int maxHealth = targetHero.getMaxHealth();

        // Pastikan HP tidak negatif
        if (currentHealth < 0) currentHealth = 0;
        // Pastikan maxHealth tidak nol untuk menghindari division by zero
        if (maxHealth <= 0) maxHealth = 1; // Atau nilai default lain

        // 2. Hitung lebar bagian 'merah' (HP saat ini)
        int healthWidth = (int) (((double)currentHealth / maxHealth) * barWidth);

        // 3. Gambar ulang
        barImage.clear(); // Hapus gambar lama
        barImage.setColor(backgroundColor); // Latar belakang abu-abu
        barImage.fillRect(0, 0, barWidth, barHeight);
        barImage.setColor(healthColor); // HP saat ini (merah)
        barImage.fillRect(0, 0, healthWidth, barHeight);
        barImage.setColor(borderColor); // Border hitam
        barImage.drawRect(0, 0, barWidth - 1, barHeight - 1); // -1 agar border pas
        setImage(barImage); // Tampilkan gambar baru
    }
}
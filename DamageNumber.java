import greenfoot.*;  // (World, Actor, GreenfootImage, Greenfoot and MouseInfo)
// Butuh java.awt.Color untuk transparansi

/**
 * Menampilkan angka damage yang melayang ke atas lalu menghilang.
 * @version (DamageNumber v1)
 */
public class DamageNumber extends Actor
{
    private int damageAmount;
    private int lifespan = 60; // Berapa lama angka terlihat (60 tick = 1 detik)
    private int initialY;
    private int transparency = 255; // Mulai solid (tidak transparan)

    /**
     * Constructor untuk DamageNumber.
     * @param amount Jumlah damage yang ditampilkan.
     */
    public DamageNumber(int amount)
    {
        this.damageAmount = amount;
        System.out.println("DamageNumber CREATED with amount: " + amount);
        updateImage(); // Buat gambar angka
    }

    /**
     * Dipanggil saat Actor ditambahkan ke World.
     * Simpan posisi Y awal.
     */
    @Override
    public void addedToWorld(World world) {
        initialY = getY(); // Simpan Y awal untuk efek melayang
        System.out.println("DamageNumber ADDED to world at (" + getX() + "," + getY() + ")");
    }

    /**
     * Act - Mengatur animasi melayang dan menghilang.
     */
    public void act()
    {
        System.out.println("DamageNumber act(). Lifespan: " + lifespan + ", PosY: " + getY());
        lifespan--; // Kurangi sisa waktu hidup

        if (lifespan <= 0) {
            // Waktu habis, hapus angka
            getWorld().removeObject(this);
        } else {
            // Efek Melayang: Naik sedikit setiap frame
            setLocation(getX(), getY() - 1);

            // Efek Menghilang (Fade Out): Kurangi transparansi
            // Hitung seberapa cepat transparansi berkurang
            int fadeSpeed = 255 / 30; // Akan hilang dalam 30 tick terakhir
            if (lifespan < 30) { // Mulai menghilang di 30 tick terakhir
                 transparency -= fadeSpeed;
                 if (transparency < 0) transparency = 0;
                 // Perbarui gambar dengan transparansi baru
                 updateImage();
            }
        }
    }

    /**
     * Membuat atau memperbarui gambar angka dengan transparansi saat ini.
     */
    private void updateImage() {
         // Buat gambar teks angka damage
         // Ukuran font 24, warna MERAH, latar belakang transparan
         GreenfootImage img = new GreenfootImage("" + damageAmount, 24, Color.RED, new Color(0,0,0,0));

         // Atur transparansi gambar
         img.setTransparency(transparency);

         // Set gambar Actor
         setImage(img);
    }
}
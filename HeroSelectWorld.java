import greenfoot.*;  // (World, Actor, GreenfootImage, Greenfoot and MouseInfo)

/**
 * Layar untuk memilih karakter Hero.
 * @version (HeroSelect v1.2 - Menambah Archer) // Versi diperbarui
 */
public class HeroSelectWorld extends World
{
    // Variabel Static untuk Menyimpan Pilihan
    public static String selectedHeroType = "Wizard"; // Default ke Wizard
    private GreenfootSound clickSound = new GreenfootSound("Click.mp3");
    private boolean wasPressed = false;
    /**
     * Constructor untuk HeroSelectWorld.
     */
    public HeroSelectWorld()
    {
        super(1000, 600, 1); // Sesuaikan ukuran
        prepare();
    }

    /**
     * Menyiapkan layar dengan ikon pilihan hero.
     */
    private void prepare()
    {
        // Tampilkan Teks Instruksi
        showText("Pilih Karaktermu:", getWidth() / 2, 100);

        // === Tambahkan Ikon Pilihan ===

        // Posisi Ikon Wizard (Kiri)
        // Posisi X di 1/4 layar
        addObject(new WizardIcon(), getWidth() / 4, getHeight() / 2);
        showText("Wizard", getWidth() / 4, getHeight() / 2 + 80); // Teks di bawah ikon

        // === TAMBAHAN BARU ===
        // Posisi Ikon Archer (Tengah)
        // Posisi X di 2/4 (tengah) layar
        addObject(new ArcherIcon(), getWidth() / 2, getHeight() / 2);
        showText("Archer", getWidth() / 2, getHeight() / 2 + 80);
        // =====================

        // Posisi Ikon Samurai (Kanan)
        // Posisi X di 3/4 layar
        addObject(new SamuraiIcon(), getWidth() * 3 / 4, getHeight() / 2);
        showText("Samurai", getWidth() * 3 / 4, getHeight() / 2 + 80);
    }
     public void act() {
        // Deteksi klik (mouse atau touchpad)
        boolean isPressed = Greenfoot.mousePressed(null);
        
        // Hanya mainkan suara sekali per klik
        if (isPressed && !wasPressed) {
            clickSound.play();
        }

        wasPressed = isPressed;
    }
}
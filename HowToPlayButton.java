import greenfoot.*;  // (World, Actor, GreenfootImage, Greenfoot and MouseInfo)

/**
 * Tombol transparan untuk layar "How to Play".
 * @version (Menu v2)
 */
public class HowToPlayButton extends Actor
{
    // === Sesuaikan Ukuran Area Klik ===
    private int buttonWidth = 300; // Perkiraan lebar tombol di gambar
    private int buttonHeight = 50; // Perkiraan tinggi tombol di gambar

    public HowToPlayButton()
    {
        // Buat gambar transparan seukuran tombol
        GreenfootImage transparentImage = new GreenfootImage(buttonWidth, buttonHeight);

        // (Opsional) Aktifkan 3 baris di bawah ini untuk melihat area klik (debug)
        // Color debugColor = new Color(0, 255, 0, 100); // Hijau semi-transparan
        // transparentImage.setColor(debugColor);
        // transparentImage.fill();

        setImage(transparentImage);
    }

    public void act()
    {
        if (Greenfoot.mouseClicked(this))
        {
            // KODE LAMA:
            // Greenfoot.setWorld(new HowToPlayWorld());
            
            // KODE BARU:
            // Tambahkan Aktor Panel ke World yang sedang aktif (StartMenuWorld)
            // di posisi tengah
            World currentWorld = getWorld();
            currentWorld.addObject(new HowToPlayPanel(), currentWorld.getWidth() / 2, currentWorld.getHeight() / 2);
        }
    }
}
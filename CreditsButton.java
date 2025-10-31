import greenfoot.*;  // (World, Actor, GreenfootImage, Greenfoot and MouseInfo)

/**
 * Tombol transparan untuk layar "Credits".
 * @version (Menu v2)
 */
public class CreditsButton extends Actor
{
    // === Sesuaikan Ukuran Area Klik ===
    private int buttonWidth = 280; // Perkiraan lebar tombol di gambar
    private int buttonHeight = 50; // Perkiraan tinggi tombol di gambar

    public CreditsButton()
    {
        GreenfootImage transparentImage = new GreenfootImage(buttonWidth, buttonHeight);

         //(Opsional) Aktifkan debug warna jika perlu
         //Color debugColor = new Color(0, 0, 255, 100); // Biru semi-transparan
         //transparentImage.setColor(debugColor);
         //transparentImage.fill();

        setImage(transparentImage);
    }

    public void act()
    {
        if (Greenfoot.mouseClicked(this))
        {
            // KODE LAMA:
            // Greenfoot.setWorld(new CreditsWorld());
            
            // KODE BARU:
            // Tambahkan Aktor Panel ke World yang sedang aktif (StartMenuWorld)
            World currentWorld = getWorld();
            currentWorld.addObject(new CreditsPanel(), currentWorld.getWidth() / 2, currentWorld.getHeight() / 2);
        }
    }
}
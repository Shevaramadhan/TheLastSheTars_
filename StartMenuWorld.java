import greenfoot.*;  // (World, Actor, GreenfootImage, Greenfoot and MouseInfo)

/**
 * Layar menu awal permainan "The Last SheTars".
 * @version (StartMenu v2 - GUI Baru)
 */
public class StartMenuWorld extends World
{
    private GreenfootSound clickSound = new GreenfootSound("Click.mp3");
    private boolean wasPressed = false;
    /**
     * Constructor untuk StartMenuWorld.
     */
    public StartMenuWorld()
    {
        // Atur ukuran layar sesuai gambar latar (misal 1000x600)
        super(1000, 600, 1); // <-- Sesuaikan ukuran ini jika gambar latarmu beda
        MusicManager.playMusic("MainMenubgm.mp3");
        // Siapkan latar belakang dan tombol
        prepare();
    }

    /**
     * Menyiapkan menu dengan latar belakang baru dan tombol.
     */
    private void prepare()
    {
        // === 1. Atur Latar Belakang ===
        GreenfootImage background = new GreenfootImage("BG.png");
        background.scale(getWidth(), getHeight());
        setBackground(background);

        // === 2. Tambahkan Tombol Transparan ===

        // Posisi "START ADVENTURE"
        // Ubah angka 430 ini (tinggi)
        addObject(new StartButton(), getWidth() / 2, 330); 

        // Posisi "HOW TO PLAY"
        // Ubah angka 510 ini (tinggi)
        addObject(new HowToPlayButton(), getWidth() / 2, 420);

        // Posisi "CREDITS"
        // Ubah angka 590 ini (tinggi)
        addObject(new CreditsButton(), getWidth() / 2, 500);
    }
    @Override
    public void act()
    {
        // Pastikan musik tetap hidup
        MusicManager.playMusic("MainMenubgm.mp3");
        boolean isPressed = Greenfoot.mousePressed(null);
        if (isPressed && !wasPressed) {
            clickSound.play();
        }

        wasPressed = isPressed;
    }
}
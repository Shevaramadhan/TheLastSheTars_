import greenfoot.*;  // (World, Actor, GreenfootImage, Greenfoot and MouseInfo)
// Kita butuh java.awt.Color untuk transparansi


/**
 * Layar Pause Menu. Muncul saat 'ESC' ditekan.
 * @version (PauseMenu v1)
 */
public class PauseMenu extends World
{
    private World previousWorld; // Untuk "mengingat" world game sebelumnya
    private GreenfootSound clickSound = new GreenfootSound("Click.mp3");
    private boolean wasPressed = false;
    /**
     * Constructor PauseMenu.
     * @param previousWorld World game (MyWorld, MyWorld2, dll.) yang sedang dijeda.
     */
    public PauseMenu(World previousWorld)
    {
        // Buat world seukuran world game
        super(previousWorld.getWidth(), previousWorld.getHeight(), 1);
        this.previousWorld = previousWorld; // Simpan referensi ke world game

        // === Buat Latar Belakang Semi-Transparan ===
        // 1. Ambil screenshot dari world game (latar + aktor)
        GreenfootImage background = new GreenfootImage(previousWorld.getWidth(), previousWorld.getHeight());
        background.drawImage(previousWorld.getBackground(), 0, 0); // Gambar latar game
        for (Object obj : previousWorld.getObjects(null)) { // Gambar semua aktor
             Actor actor = (Actor) obj;
             GreenfootImage img = actor.getImage();
             if (img != null) {
                  // Gambar aktor di posisinya (dikurangi setengah lebar/tinggi)
                  background.drawImage(img, actor.getX() - img.getWidth()/2, actor.getY() - img.getHeight()/2);
             }
        }
        // 2. Gelapkan screenshot itu
        background.setColor(new Color(0, 0, 0, 150)); // Hitam 150/255 transparansi
        background.fillRect(0, 0, getWidth(), getHeight());
        setBackground(background); // Set sebagai latar pause

        // === Siapkan Tombol Menu ===
        prepare();
    }

    /**
     * Menambahkan tombol-tombol ke layar pause.
     */
    private void prepare()
    {
        int centerX = getWidth() / 2;
        int centerY = getHeight() / 2;

        // Tambahkan "kotak menu kecil" (sebagai Aktor)
        PausePanel panel = new PausePanel();
        addObject(panel, centerX, centerY);

        // Tambahkan tombol-tombol (posisi relatif terhadap panel)
        // 'previousWorld' diteruskan ke ResumeButton agar dia tahu ke mana harus kembali
        addObject(new ResumeButton(previousWorld), centerX, centerY - 40);
        addObject(new ReplayButton(), centerX, centerY + 10);
        addObject(new ReturnToMenuButton(), centerX, centerY + 60);

        // Pastikan tombol di atas panel
        setPaintOrder(ResumeButton.class, ReplayButton.class, ReturnToMenuButton.class, PausePanel.class);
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
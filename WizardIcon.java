import greenfoot.*;  // (World, Actor, GreenfootImage, Greenfoot and MouseInfo)

/**
 * Ikon pilihan untuk karakter Wizard, sekarang dengan animasi idle.
 * @version (HeroSelect v1.2)
 */
public class WizardIcon extends Actor {

    // --- Variabel Animasi Idle (SESUAIKAN!) ---
    private static final String IDLE_FILENAME = "Idle.png"; // Ganti nama file asetmu
    private static final int IDLE_FRAME_COUNT = 8; // Ganti jumlah frame asetmu
    private static final int ANIM_SPEED = 8; // Kecepatan animasi (makin besar makin lambat)

    private GreenfootImage[] idleFrames;
    private int currentFrame = 0;
    private int animCounter = 0;

    /**
     * Constructor - Memuat animasi idle.
     */
    public WizardIcon() {
        loadAnimation();
        // Set gambar awal jika load berhasil
        if (idleFrames != null && idleFrames.length > 0) {
            setImage(idleFrames[0]);
        } else {
             // Fallback jika gagal load
             setImage(new GreenfootImage("Idle.png")); // Atau gambar statis lain
        }
    }

    /**
     * Act - Mainkan animasi dan cek klik mouse.
     */
    public void act() {
        // Mainkan animasi idle
        animateIdle();

        // Cek klik mouse (logika lama tetap ada)
        if (Greenfoot.mouseClicked(this)) {
            System.out.println("Wizard Dipilih!");
            HeroSelectWorld.selectedHeroType = "Wizard";
            MyWorld gameWorld = new MyWorld();
            Greenfoot.setWorld(gameWorld);
        }
    }

    /**
     * Memainkan animasi idle.
     */
    private void animateIdle() {
        // Jangan animasikan jika gagal load
        if (idleFrames == null || idleFrames.length == 0) return;

        animCounter++;
        if (animCounter >= ANIM_SPEED) {
            animCounter = 0;
            currentFrame = (currentFrame + 1) % IDLE_FRAME_COUNT; // Looping
            setImage(idleFrames[currentFrame]);
        }
    }

    /**
     * Memuat frame animasi dari spritesheet.
     */
    private void loadAnimation() {
        // Implementasi loadFrames (sama seperti di Wizard/Werewolf)
        if (IDLE_FRAME_COUNT <= 0) { idleFrames = new GreenfootImage[0]; return; }
        try {
            GreenfootImage sheet = new GreenfootImage(IDLE_FILENAME);
            if (sheet.getWidth() == 0 || sheet.getHeight() == 0 || sheet.getWidth() % IDLE_FRAME_COUNT != 0) {
                 System.err.println("Load error Icon: Invalid dimensions or mismatch for " + IDLE_FILENAME);
                 idleFrames = new GreenfootImage[0]; return;
            }
            int frameWidth = sheet.getWidth() / IDLE_FRAME_COUNT;
            int frameHeight = sheet.getHeight();
            if (frameWidth <= 0 || frameHeight <= 0) { idleFrames = new GreenfootImage[0]; return; }

            idleFrames = new GreenfootImage[IDLE_FRAME_COUNT];
            for (int i = 0; i < IDLE_FRAME_COUNT; i++) {
                idleFrames[i] = new GreenfootImage(frameWidth, frameHeight);
                idleFrames[i].drawImage(sheet, -i * frameWidth, 0);
            }
        } catch (IllegalArgumentException e) {
             System.err.println("Load CRITICAL error Icon: File not found or invalid - " + IDLE_FILENAME);
             idleFrames = new GreenfootImage[0];
        }
    }
}
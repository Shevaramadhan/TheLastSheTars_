import greenfoot.*;  // (World, Actor, GreenfootImage, Greenfoot and MouseInfo)

/**
 * Ikon pilihan untuk karakter Samurai, sekarang dengan animasi idle.
 * @version (HeroSelect v1.2)
 */
public class SamuraiIcon extends Actor {

    // --- Variabel Animasi Idle (SESUAIKAN!) ---
    private static final String IDLE_FILENAME = "samurai_idle.png"; // Ganti nama file asetmu
    private static final int IDLE_FRAME_COUNT = 6; // Ganti jumlah frame asetmu
    private static final int ANIM_SPEED = 9; // Kecepatan animasi

    private GreenfootImage[] idleFrames;
    private int currentFrame = 0;
    private int animCounter = 0;

    /**
     * Constructor - Memuat animasi idle.
     */
    public SamuraiIcon() {
        loadAnimation();
        if (idleFrames != null && idleFrames.length > 0) {
            setImage(idleFrames[0]);
        } else {
             setImage(new GreenfootImage("samurai_idle.png")); // Ganti dgn gambar statis Samurai
        }
    }

    /**
     * Act - Mainkan animasi dan cek klik mouse.
     */
    public void act() {
        animateIdle();

        if (Greenfoot.mouseClicked(this)) {
            System.out.println("Samurai Dipilih!");
            HeroSelectWorld.selectedHeroType = "Samurai";
            MyWorld gameWorld = new MyWorld();
            Greenfoot.setWorld(gameWorld);
        }
    }

    /**
     * Memainkan animasi idle.
     */
    private void animateIdle() {
        if (idleFrames == null || idleFrames.length == 0) return;
        animCounter++;
        if (animCounter >= ANIM_SPEED) {
            animCounter = 0;
            currentFrame = (currentFrame + 1) % IDLE_FRAME_COUNT;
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
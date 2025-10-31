import greenfoot.*;  // (World, Actor, GreenfootImage, Greenfoot and MouseInfo)

/**
 * Ikon pilihan untuk karakter Archer, dengan animasi idle.
 * Memuat frame dari file individual (misal: Archer_idle1.png).
 * @version (HeroSelect v1.3 - Load Individual Files)
 */
public class ArcherIcon extends Actor {

    // --- Variabel Animasi Idle (Berdasarkan contoh Archer.java) ---
    private static final String IDLE_BASENAME = "Archer_idle"; // Nama dasar file
    private static final int IDLE_FRAME_COUNT = 5; // Jumlah frame (sesuai loadAnimations di contoh Archer)
    private static final int ANIM_SPEED = 8; // Kecepatan animasi

    private GreenfootImage[] idleFrames;
    private GreenfootImage[] idle;
    private int currentFrame = 0;
    private int animCounter = 0;
    private String facing = "right"; // Ikon hadap kanan

    /**
     * Constructor - Memuat animasi idle.
     */
    public ArcherIcon() {
        loadAnimations(); // Panggil loader file individual
        if (idleFrames != null && idleFrames.length > 0 && idleFrames[0] != null) {
            setImage(idleFrames[0]);
        } else {
             System.err.println("Gagal memuat animasi Ikon Archer!");
             setImage(new GreenfootImage(50, 80)); // Kotak kosong
        }
    }

    /**
     * Act - Mainkan animasi dan cek klik mouse.
     */
    public void act() {
        // Mainkan animasi idle
        animateIdle();

        // Cek klik mouse
        if (Greenfoot.mouseClicked(this)) {
            System.out.println("Archer Dipilih!");
            HeroSelectWorld.selectedHeroType = "Archer";
            MyWorld gameWorld = new MyWorld();
            Greenfoot.setWorld(gameWorld);
        }
    }

    /**
     * Memainkan animasi idle.
     * (Diambil dari logika animate(false) di contoh Archer)
     */
    private void animateIdle() {
        // Cek 'idleFrames' sudah benar
        if (idleFrames == null || idleFrames.length == 0) return;

        animCounter++;
        if (animCounter % ANIM_SPEED != 0) return; // Gunakan modulo dan speed

        // === PERBAIKAN DI SINI ===
        // Gunakan variabel 'idleFrames' yang sudah diisi, bukan 'idle'
        GreenfootImage[] frames = idleFrames;
        // =========================
        
        // Cek lagi untuk keamanan (meskipun tidak perlu jika cek pertama lolos)
        if (frames == null || frames.length == 0) return; 

        currentFrame = (currentFrame + 1) % frames.length; // Looping
        
        // Atur gambar Actor ke frame yang benar
        if (frames[currentFrame] != null) {
             setImage(frames[currentFrame]);
        }
    }

    /**
     * Memuat aset animasi idle.
     * (Diambil dari loadAnimations() di contoh Archer)
     */
    private void loadAnimations() {
        // Panggil helper 'loadFrames' versi file individual
        idleFrames = loadFrames(IDLE_BASENAME, IDLE_FRAME_COUNT);
        // Kita tidak perlu mirror/left frames untuk ikon
    }

    /**
     * Helper untuk memuat frame dari file individual (misal: Archer_idle1.png, ...)
     * (Diambil dari contoh Archer.java)
     */
    private GreenfootImage[] loadFrames(String baseName, int count) {
        GreenfootImage[] frames = new GreenfootImage[count];
        System.out.println("Loading animation: " + baseName); // Debug
        for (int i = 0; i < count; i++) {
            // Buat nama file: "Archer_idle" + "1" + ".png" -> "Archer_idle1.png"
            String filename = baseName + (i + 1) + ".png";
            try {
                 frames[i] = new GreenfootImage(filename);
                 // (Kode scale/ukuran dihapus agar sesuai contoh)
            } catch (IllegalArgumentException e) {
                 System.err.println("Error loading image: " + filename + " - " + e.getMessage());
                 // Tambahkan gambar placeholder jika file tidak ada
                 frames[i] = new GreenfootImage(50, 80); // Kotak error
                 frames[i].setColor(Color.RED);
                 frames[i].fill();
            }
        }
        return frames;
    }
}
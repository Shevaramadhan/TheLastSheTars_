import greenfoot.*;  // (World, Actor, GreenfootImage, Greenfoot and MouseInfo)

/**
 * Dunia utama permainan, Level 1 (dengan sistem WAVE + tampilan Level dan Game Over).
 */
public class MyWorld extends World {
    private Hero hero;

    // === Sistem Wave ===
    private int wave = 0;
    private int enemiesSpawned = 0;
    private boolean waveInProgress = false;
    private boolean waitingForNextWave = false;
    private int waveCountdown = 180; // 3 detik (60 fps)
    private boolean levelComplete = false;

    // === Tulisan level ===
    private Actor levelText;  

    public MyWorld() {
        super(1100, 550, 1);
        MusicManager.playMusic("Level1.mp3");
        setPaintOrder(HealthBar.class, EnemyHealthBar.class, DamageNumber.class, Hero.class, Enemy.class, Fireball.class, Arrow.class);
        prepare();
    }

    private void prepare() {
        // --- Latar belakang ---
        GreenfootImage background = new GreenfootImage("level1.jpg");
        background.scale(getWidth(), getHeight());
        setBackground(background);

        // --- Hero dari pemilihan sebelumnya ---
        // Baca pilihan hero (pastikan HeroSelectWorld.selectedHeroType sudah disetel)
        String selectedType = HeroSelectWorld.selectedHeroType; 

        // Buat objek Hero yang sesuai berdasarkan pilihan
        if (selectedType != null && selectedType.equals("Samurai")) {
            hero = new Samurai();
        } else if (selectedType != null && selectedType.equals("Archer")) {
            // === TAMBAHAN BARU ===
            hero = new Archer(); // Pastikan class Archer.java sudah ada
            // =====================
        } else {
            // Default ke Wizard jika pilihan null, "Wizard", atau lainnya
            hero = new Wizard(); 
        }

        addObject(hero, 100, 450);
        addObject(new HealthBar(hero), 110, 20);

        // === Tambahkan tulisan "LEVEL 1" di atas tengah layar ===
        GreenfootImage levelImg = new GreenfootImage("LEVEL 1", 36, Color.WHITE, new Color(0, 0, 0, 0));
        levelText = new Actor() {};
        levelText.setImage(levelImg);
        addObject(levelText, getWidth() / 2, 50);

        // Mulai wave pertama
        startNextWave();
    }

    @Override
    public void act() {
        // === TAMBAHKAN LOGIKA PAUSE DI SINI ===
        if ("escape".equals(Greenfoot.getKey()))
        {
            // Buat dunia PauseMenu, kirim 'this' (dunia ini)
            Greenfoot.setWorld(new PauseMenu(this));
            return; // Hentikan act() frame ini
        }
        // Jika level sudah selesai, hentikan
        if (levelComplete) return;

        // === 1️⃣ Cek kondisi HERO mati ===
       // === 1️⃣ Cek kondisi HERO mati ===
if (hero != null && !hero.isAlive()) {
    // Biarkan Samurai mengurus animasi dan transisi Game Over-nya sendiri
    return;
}

        // === 2️⃣ Handle countdown sebelum wave dimulai ===
        if (waitingForNextWave) {
            if (waveCountdown > 0) {
                int secondsLeft = waveCountdown / 60;
                showText("Wave " + (wave + 1) + " starts in " + secondsLeft + "...", getWidth() / 2, getHeight() / 2);
                waveCountdown--;
            } else {
                showText("", getWidth() / 2, getHeight() / 2);
                waitingForNextWave = false;
                waveInProgress = true;
                wave++;
                spawnWave(wave);
                showText("Wave " + wave + "!", getWidth() / 2, getHeight() / 2);
                Greenfoot.delay(60);
                showText("", getWidth() / 2, getHeight() / 2);
            }
            return;
        }

        // === 3️⃣ Jika wave sedang berlangsung ===
        if (waveInProgress) {
            if (getObjects(Enemy.class).isEmpty()) {
                waveInProgress = false;
                if (wave < 3) startNextWave();
                else completeLevel();
            }
        }
    }

    /** Mulai persiapan wave berikutnya */
    private void startNextWave() {
        waitingForNextWave = true;
        waveCountdown = 180; // 3 detik
    }

    /** Spawn musuh sesuai wave */
    private void spawnWave(int waveNumber) {
        int baseY = 350;
        switch (waveNumber) {
            case 1 -> {
                for (int i = 0; i < 3; i++) addObject(new Skeleton(), 800 + (i * 80), baseY);
                addObject(new SkeletonArcher(), 900, baseY - 100);
            }
            case 2 -> {
                for (int i = 0; i < 3; i++) addObject(new Skeleton(), 800 + (i * 70), baseY);
                addObject(new SkeletonArcher(), 900, baseY - 120);
                addObject(new SkeletonArcher(), 950, baseY - 80);
                addObject(new WWerewolf(), 1000, baseY);
            }
            case 3 -> {
                for (int i = 0; i < 5; i++) addObject(new Skeleton(), 800 + (i * 60), baseY);
                for (int i = 0; i < 3; i++) addObject(new SkeletonArcher(), 900 + (i * 60), baseY - 100);
                addObject(new WWerewolf(), 950, baseY);
                addObject(new WWerewolf(), 1000, baseY - 80);
            }
        }
    }

    /** Selesaikan level */
    private void completeLevel() {
        levelComplete = true;
        showText("LEVEL COMPLETE!", getWidth() / 2, getHeight() / 2);
        Greenfoot.delay(120);

        // 🩸 Pulihkan HP Hero ke penuh sebelum lanjut
        hero.health = hero.getMaxHealth();

        MyWorld2 next = new MyWorld2(hero);
        Greenfoot.setWorld(next);
    }
}

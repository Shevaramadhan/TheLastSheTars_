import greenfoot.*;  // (World, Actor, GreenfootImage, Greenfoot and MouseInfo)

/**
 * MyWorld2 — Level 2 dengan sistem WAVE (aman saat transisi dari MyWorld1).
 */
public class MyWorld2 extends World {
    private Hero hero; // referensi hero yang dikirim dari level sebelumnya

    // wave control
    private int wave = 0;
    private boolean waveInProgress = false;
    private boolean waitingForNextWave = false;
    private int waveCountdown = 180; // 3 detik (60 fps)
    private boolean levelComplete = false;

    // buat supaya prepare() hanya dijalankan sekali AFTER world aktif
    private boolean initialized = false;

    // actor untuk menampung tulisan "LEVEL 2"
    private Actor levelText;

    public MyWorld2(Hero playerHero) {
        super(1100, 550, 1);
        this.hero = playerHero;
        MusicManager.playMusic("Level2.mp3");
        setPaintOrder(HealthBar.class, EnemyHealthBar.class, DamageNumber.class, 
                      Hero.class, Enemy.class, Fireball.class, Arrow.class);
    }

    @Override
    public void act() {
        // === LOGIKA PAUSE ===
        if ("escape".equals(Greenfoot.getKey())) {
            Greenfoot.setWorld(new PauseMenu(this));
            return;
        }

        // Jalankan prepare() satu kali
        if (!initialized) {
            prepare();
            initialized = true;
            return;
        }

        // hentikan kalau level sudah complete
        if (levelComplete) return;

        // === 1️⃣ Cek kondisi HERO mati ===
        if (hero != null && !hero.isAlive()) {
            // ❗Biarkan karakter mengurus animasi dan transisi Game Over sendiri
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

    private void prepare() {
        // Atur latar belakang
        GreenfootImage bg = new GreenfootImage("level2.png");
        bg.scale(getWidth(), getHeight());
        setBackground(bg);

        // Reset HP hero penuh lagi
        if (hero != null) {
            hero.health = hero.getMaxHealth();
            hero.isAlive = true;
            hero.deathAnimationFinished = false;
            addObject(hero, 100, 450);
        }

        addObject(new HealthBar(hero), 110, 20);

        // Tambah tulisan LEVEL 2 di atas layar
        GreenfootImage levelImg = new GreenfootImage("LEVEL 2", 36, Color.WHITE, new Color(0,0,0,0));
        levelText = new Actor() {};
        levelText.setImage(levelImg);
        addObject(levelText, getWidth() / 2, 50);

        // Mulai wave pertama
        startNextWave();
    }

    private void startNextWave() {
        waitingForNextWave = true;
        waveCountdown = 180;
    }

    private void spawnWave(int waveNumber) {
        int baseY = 350;
        switch (waveNumber) {
            case 1 -> {
                for (int i = 0; i < 3; i++) addObject(new SSkeleton(), 800 + (i * 80), baseY);
                addObject(new SkeletonArcher(), 900, baseY - 100);
                addObject(new WWerewolf(), 950, baseY);
            }
            case 2 -> {
                for (int i = 0; i < 3; i++) addObject(new SSkeleton(), 800 + (i * 70), baseY);
                addObject(new WWerewolf(), 920, baseY - 20);
                addObject(new WWerewolf(), 980, baseY + 20);
                addObject(new RWerewolf(), 1040, baseY - 40);
            }
            case 3 -> {
                addObject(new WWerewolf(), 900, baseY);
                addObject(new WWerewolf(), 980, baseY - 10);
                for (int i = 0; i < 3; i++) addObject(new RWerewolf(), 920 + (i * 60), baseY - 80);
                addObject(new WGorgon(), 1040, baseY - 120);
            }
        }
        System.out.println("Spawned wave " + waveNumber + " on MyWorld2");
    }

    private void completeLevel() {
        levelComplete = true;
        showText("LEVEL COMPLETE!", getWidth() / 2, getHeight() / 2);
        Greenfoot.delay(120);

        if (hero != null) {
            hero.health = hero.getMaxHealth();
            hero.isAlive = true;
        }

        MyWorld3 next = new MyWorld3(hero);
        Greenfoot.setWorld(next);
    }
}

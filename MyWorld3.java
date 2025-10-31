import greenfoot.*;

/**
 * MyWorld3 — Level 3 (Final Stage)
 * Struktur sama seperti MyWorld2, hanya berbeda di komposisi musuh dan Game Win.
 */
public class MyWorld3 extends World {

    private Hero hero;

    private int wave = 0;
    private boolean waveInProgress = false;
    private boolean waitingForNextWave = false;
    private int waveCountdown = 180; // 3 detik
    private boolean levelComplete = false;
    private boolean initialized = false;

    private Actor levelText;

    public MyWorld3(Hero playerHero) {
        super(1100, 550, 1);
        this.hero = playerHero;
        MusicManager.playMusic("Level3.mp3");
        setPaintOrder(HealthBar.class, EnemyHealthBar.class, DamageNumber.class,
                      Hero.class, Enemy.class, Fireball.class, Arrow.class);
    }

    public void act() {
        // Tombol pause (opsional)
        if ("escape".equals(Greenfoot.getKey())) {
            Greenfoot.setWorld(new PauseMenu(this));
            return;
        }

        if (!initialized) {
            prepare();
            initialized = true;
            return;
        }

        if (levelComplete) return;

        // Wave system
        if (waitingForNextWave) {
            if (waveCountdown > 0) {
                int secondsLeft = waveCountdown / 60;
                showText("Wave " + (wave + 1) + " starts in " + secondsLeft + "...",
                        getWidth() / 2, getHeight() / 2);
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

        // kalau wave sedang aktif
        if (waveInProgress) {
            if (getObjects(Enemy.class).isEmpty()) {
                waveInProgress = false;
                if (wave < 3) {
                    startNextWave();
                } else {
                    completeLevel();
                }
            }
        }
    }

    /** Persiapan awal Level 3 */
    private void prepare() {
        GreenfootImage bg = new GreenfootImage("level3.png");
        bg.scale(getWidth(), getHeight());
        setBackground(bg);

        // Reset hero
        if (hero != null) {
            hero.health = hero.getMaxHealth();
            hero.isAlive = true;
            hero.deathAnimationFinished = false;
            addObject(hero, 100, 450);
            addObject(new HealthBar(hero), 110, 20);
        }

        // Label level
        GreenfootImage levelImg = new GreenfootImage("LEVEL 3", 36, Color.WHITE, new Color(0, 0, 0, 0));
        levelText = new Actor() {};
        levelText.setImage(levelImg);
        addObject(levelText, getWidth() / 2, 50);

        startNextWave();
    }

    private void startNextWave() {
        waitingForNextWave = true;
        waveCountdown = 180;
    }

    /** Spawn musuh tiap wave */
    private void spawnWave(int waveNumber) {
        int baseY = 350;
        switch (waveNumber) {
            case 1 -> {
                for (int i = 0; i < 3; i++) addObject(new HWerewolf(), 850 + (i * 70), baseY);
                addObject(new HGorgon(), 1000, baseY - 60);
                addObject(new HGorgon(), 940, baseY - 100);
                addObject(new CMinotaur(), 1080, baseY);
            }
            case 2 -> {
                for (int i = 0; i < 3; i++) addObject(new HGorgon(), 900 + (i * 70), baseY - 60);
                for (int i = 0; i < 3; i++) addObject(new CMinotaur(), 920 + (i * 70), baseY);
                addObject(new AMinotaur(), 980, baseY - 40);
                addObject(new AMinotaur(), 1060, baseY - 60);
            }
            case 3 -> {
                addObject(new Golem(), 950, baseY - 80); // Final Boss
            }
        }
        System.out.println("Wave " + waveNumber + " spawned in Level 3");
    }

    /** Ketika semua wave selesai */
    private void completeLevel() {
        levelComplete = true;
        showText("GAME WIN!", getWidth() / 2, getHeight() / 2);

        GreenfootImage winImg = new GreenfootImage("GAME WIN!", 70, Color.GREEN, new Color(0, 0, 0, 0));
        Actor winText = new Actor() {};
        winText.setImage(winImg);
        addObject(winText, getWidth() / 2, 150);

        Greenfoot.delay(150); // tunggu sebentar
        Greenfoot.setWorld(new StartMenuWorld());
    }
}

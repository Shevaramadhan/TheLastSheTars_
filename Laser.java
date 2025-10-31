import greenfoot.*;

public class Laser extends Actor {
    // ... variabel animasi lainnya ...
    private GreenfootImage[] frames;
    private int frameIndex = 0;
    private int animCounter = 0;
    private final int animSpeed = 3;
    private boolean damageApplied = false;
    private final int DAMAGE_PERCENT = 20;
    
    // Variabel baru untuk hitbox matematis
    private int startX, startY;
    private int laserLength;
    private GreenfootSound sfxLaser = new GreenfootSound("Laser.mp3");

    public Laser(int angle, int startX, int startY) {
        this.startX = startX;
        this.startY = startY;
        
        loadFrames();
        if (frames.length > 0) {
            setImage(frames[0]); 
            setRotation(angle);
        }
        sfxLaser.play();
    }

    @Override
    public void act() {
        if (getWorld() == null) return;
        animate();
        if (getWorld() == null) return;
        if (!damageApplied) {
            checkHit();
        }
    }

    private void animate() {
        // ... (kode animasi Anda tidak berubah) ...
        animCounter++;
        if (animCounter < animSpeed) return;
        animCounter = 0;
        frameIndex++;
        if (frameIndex >= frames.length) {
            getWorld().removeObject(this);
            return;
        }
        setImage(frames[frameIndex]);
    }

    private void loadFrames() {
        // ... (kode loadFrames Anda tidak berubah, tapi kita simpan panjangnya) ...
        int count = 26;
        frames = new GreenfootImage[count];
        for (int i = 0; i < count; i++) {
            frames[i] = new GreenfootImage("Laser" + (i + 1) + ".png");
            // Ganti angka 5 ini jika Anda mengubah skala panjangnya
            int newWidth = frames[i].getWidth() * 5; 
            int newHeight = (int)(frames[i].getHeight() * 1.5);
            frames[i].scale(newWidth, newHeight);
        }
        // Simpan panjang laser setelah di-scale
        if (frames.length > 0) {
            this.laserLength = frames[0].getWidth();
        }
    }

    /**
     * Memeriksa tabrakan menggunakan matematika garis-lingkaran.
     */
    private void checkHit() {
    // 1. Dapatkan daftar semua Hero yang ada di dunia
    java.util.List<Hero> heroes = getWorld().getObjects(Hero.class);

    // 2. Periksa apakah daftar tersebut tidak kosong (artinya Hero ada)
    if (heroes.isEmpty()) {
        return; // Jika tidak ada Hero, hentikan method ini
    }

    // 3. Ambil Hero pertama dari daftar (karena biasanya hanya ada satu)
    Hero h = heroes.get(0);

    // 4. Lanjutkan dengan logika yang sudah ada
    if (h == null || h.isDead()) return;

    // Tentukan radius hitbox Hero (setengah dari lebarnya)
    int heroRadius = h.getImage().getWidth() / 2;
    // ... sisa kode Anda di bawahnya tidak perlu diubah ...
    
    // Dapatkan titik akhir laser menggunakan trigonometri
    double angleRad = Math.toRadians(getRotation());
    int endX = startX + (int)(Math.cos(angleRad) * laserLength);
    int endY = startY + (int)(Math.sin(angleRad) * laserLength);

    // Periksa apakah hitbox lingkaran Hero bersinggungan dengan garis laser
    if (isIntersectingLine(startX, startY, endX, endY, h.getX(), h.getY(), heroRadius)) {
        int dmg = (int)(h.getHealth() * (DAMAGE_PERCENT / 100.0));
        if (dmg < 1) dmg = 1;
        
        h.takeDamage(dmg);
        damageApplied = true;
        }
    }
    
    /**
     * Fungsi matematika untuk memeriksa persinggungan antara segmen garis dan lingkaran.
     * (Anda tidak perlu memahami detail matematikanya, cukup gunakan saja).
     */
    private boolean isIntersectingLine(int x1, int y1, int x2, int y2, int cx, int cy, int r) {
        int dx = x2 - x1;
        int dy = y2 - y1;
        int fx = x1 - cx;
        int fy = y1 - cy;
        
        double a = (double)(dx * dx + dy * dy);
        double b = 2 * (double)(fx * dx + fy * dy);
        double c = (double)(fx * fx + fy * fy) - (double)(r * r);
        
        double discriminant = b * b - 4 * a * c;
        if (discriminant < 0) {
            return false; // Tidak ada persinggungan nyata
        }
        
        discriminant = Math.sqrt(discriminant);
        double t1 = (-b - discriminant) / (2 * a);
        double t2 = (-b + discriminant) / (2 * a);

        // Jika ada persinggungan antara 0 dan 1, itu berarti pada segmen garis
        return (t1 >= 0 && t1 <= 1) || (t2 >= 0 && t2 <= 1);
    }
}
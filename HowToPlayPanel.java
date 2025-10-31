import greenfoot.*;  // (World, Actor, GreenfootImage, Greenfoot and MouseInfo)
// Butuh java.awt.Color untuk transparansi

/**
 * Aktor pop-up yang menampilkan instruksi "How to Play".
 * Menggambar sendiri semua teks dan tombol "Kembali".
 * @version (SimpleMenu v1)
 */
public class HowToPlayPanel extends Actor
{
    // Tentukan area tombol "Kembali" (relatif terhadap panel)
    // Kita akan gambar tombol di Y = 320, lebar 120, tinggi 40
    private int backButtonY = 320;
    private int backButtonWidth = 120;
    private int backButtonHeight = 40;
    private int panelWidth = 700;
    private int panelHeight = 400;

    /**
     * Constructor: Membuat seluruh tampilan pop-up.
     */
    public HowToPlayPanel()
    {
        // 1. Buat kanvas utama (seukuran panel)
        GreenfootImage panel = new GreenfootImage(panelWidth, panelHeight);

        // 2. Gambar latar panel (abu-abu gelap)
        panel.setColor(new Color(50, 50, 50, 220));
        panel.fill();
        panel.setColor(Color.WHITE);
        panel.drawRect(0, 0, panel.getWidth()-1, panel.getHeight()-1); // Border

        // 3. Gambar Teks (langsung ke panel)
        panel.setColor(Color.WHITE);
        panel.setFont(new Font("Arial", true, false, 36)); // Judul
        drawCenteredString(panel,   "CARA BERMAIN", panelWidth/3, 40);

        panel.setFont(new Font("Arial", false, false, 20)); // Teks biasa
        drawCenteredString(panel, "Gunakan [Panah] [Up,Down,Right,Left] untuk Bergerak", panelWidth/2, 120);
        drawCenteredString(panel, "Tekan [Spasi] untuk Menyerang", panelWidth/2, 160);
        drawCenteredString(panel, "Kalahkan semua musuh untuk pindah level", panelWidth/2, 200);
        drawCenteredString(panel, "Tekan [ESC] untuk Jeda (Pause) Game", panelWidth/2, 240);

        // 4. Gambar Tombol "Kembali" (langsung ke panel)
        int backButtonX = panelWidth/2 - backButtonWidth/2; // Posisi X tombol
        panel.setColor(new Color(100, 100, 100)); // Latar tombol
        panel.fillRect(backButtonX, backButtonY, backButtonWidth, backButtonHeight);
        panel.setColor(Color.WHITE);
        drawCenteredString(panel, "Kembali", panelWidth/2, backButtonY + 25); // Teks tombol

        // 5. Set gambar final
        setImage(panel);
    }

    /**
     * Helper untuk menggambar teks di tengah.
     */
    private void drawCenteredString(GreenfootImage img, String text, int x, int y) {
        // Buat gambar teks sementara untuk mengukur lebarnya
        GreenfootImage textImg = new GreenfootImage(text, 20, Color.WHITE, new Color(0,0,0,0)); // Ukuran font tidak terlalu penting di sini
        textImg.setFont(img.getFont()); // Salin font dari panel
        int textWidth = textImg.getWidth();
        int textHeight = textImg.getHeight(); // Kurang akurat, tapi cukup
        // Gambar teks ke panel di posisi X - (lebar/2)
        img.drawString(text, x - (textWidth / 2), y);
    }

    /**
     * Act: Cek apakah tombol "Kembali" diklik.
     */
    public void act()
    {
        if (Greenfoot.mouseClicked(this))
        {
            MouseInfo mouse = Greenfoot.getMouseInfo();

            // Hitung posisi klik relatif terhadap Aktor (panel)
            // (0,0) Aktor ada di tengah, jadi (getX(), getY())
            int clickX = mouse.getX() - getX() + panelWidth/2;
            int clickY = mouse.getY() - getY() + panelHeight/2;

            // Hitung batas area tombol "Kembali"
            int backButtonX_Start = panelWidth/2 - backButtonWidth/2;
            int backButtonX_End = backButtonX_Start + backButtonWidth;
            int backButtonY_Start = backButtonY;
            int backButtonY_End = backButtonY_Start + backButtonHeight;

            // Cek apakah klik berada di dalam area tombol "Kembali"
            if (clickX >= backButtonX_Start && clickX <= backButtonX_End &&
                clickY >= backButtonY_Start && clickY <= backButtonY_End)
            {
                // Jika ya, hapus panel ini
                getWorld().removeObject(this);
            }
        }
    }
}
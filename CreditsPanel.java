import greenfoot.*;  // (World, Actor, GreenfootImage, Greenfoot and MouseInfo)
// Butuh java.awt.Color untuk transparansi

/**
 * Aktor pop-up yang menampilkan kredit game.
 * Menggambar sendiri semua teks dan tombol "Kembali".
 * @version (SimpleMenu v1)
 */
public class CreditsPanel extends Actor
{
    // === Sesuaikan Ukuran Panel ===
    private int panelWidth = 700;
    private int panelHeight = 400;

    // === Area Tombol "Kembali" ===
    private int backButtonY = 320; // Posisi Y tombol
    private int backButtonWidth = 120;
    private int backButtonHeight = 40;


    /**
     * Constructor: Membuat seluruh tampilan pop-up.
     */
    public CreditsPanel()
    {
        // 1. Buat kanvas utama
        GreenfootImage panel = new GreenfootImage(panelWidth, panelHeight);

        // 2. Gambar latar panel
        panel.setColor(new Color(50, 50, 50, 220)); // Abu-abu gelap
        panel.fill();
        panel.setColor(Color.WHITE);
        panel.drawRect(0, 0, panel.getWidth()-1, panel.getHeight()-1); // Border

        // 3. Gambar Teks Kredit (GANTI DENGAN INFOMU)
        panel.setColor(Color.WHITE);
        panel.setFont(new Font("Arial", true, false, 36)); // Judul
        drawCenteredString(panel, "KREDIT", panelWidth/2, 50);

        panel.setFont(new Font("Arial", false, false, 24)); // Teks biasa
        drawCenteredString(panel, "Game Dibuat Oleh:", panelWidth/2, 120);

        panel.setFont(new Font("Arial", true, false, 20)); // Namamu
        drawCenteredString(panel, "Taris Rafivdean", panelWidth/2, 160);
        
        panel.setFont(new Font("Arial", true, false, 20)); // Namamu
        drawCenteredString(panel, "Sheva Ramadhan", panelWidth/2, 180);
        
        panel.setFont(new Font("Arial", true, false, 20)); // Namamu
        drawCenteredString(panel, "Ihsan auliya Habiburrohim", panelWidth/2, 200);

        panel.setFont(new Font("Arial", false, false, 24)); // Teks biasa
        drawCenteredString(panel, "Aset Grafis Dari:", panelWidth/2, 240);

        panel.setFont(new Font("Arial", false, false, 18)); // Sumber aset
        drawCenteredString(panel, "Craftpix.net pembuat : Pixel Art Sprites", panelWidth/2, 280); // <-- GANTI INI
        // (Tambahkan baris drawCenteredString lagi jika perlu)

        // 4. Gambar Tombol "Kembali"
        int backButtonX = panelWidth/2 - backButtonWidth/2; // Posisi X tombol
        panel.setColor(new Color(100, 100, 100)); // Latar tombol
        panel.fillRect(backButtonX, backButtonY, backButtonWidth, backButtonHeight);
        panel.setColor(Color.WHITE);
        drawCenteredString(panel, "Kembali", panelWidth/2, backButtonY + 28); // Teks tombol

        // 5. Set gambar final
        setImage(panel);
    }

    /**
     * Helper untuk menggambar teks di tengah.
     */
    private void drawCenteredString(GreenfootImage img, String text, int x, int y) {
        // Simpan font asli
        Font originalFont = img.getFont();
        // Buat gambar teks sementara untuk mengukur lebarnya
        // Gunakan font dari 'img' untuk pengukuran yang akurat
        GreenfootImage textImg = new GreenfootImage(text, originalFont.getSize(), Color.WHITE, new Color(0,0,0,0));
        textImg.setFont(originalFont); 

        int textWidth = textImg.getWidth();
        // Hitung Y agar teks benar-benar di tengah vertikal
        int textHeightEstimate = originalFont.getSize(); // Perkiraan

        // Gambar teks ke panel di posisi X - (lebar/2)
        img.drawString(text, x - (textWidth / 2), y);
        // Kembalikan font (jika perlu)
        // img.setFont(originalFont); // Tidak perlu jika kita tidak ganti font lagi
    }

    /**
     * Act: Cek apakah tombol "Kembali" diklik.
     */
    public void act()
    {
        if (Greenfoot.mouseClicked(this))
        {
            MouseInfo mouse = Greenfoot.getMouseInfo();
            if (mouse == null) return; // Pengaman jika mouse null

            // Hitung posisi klik relatif terhadap Aktor (panel)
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
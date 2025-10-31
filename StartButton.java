import greenfoot.*;  // (World, Actor, GreenfootImage, Greenfoot and MouseInfo)

/**
 * Tombol "Start Adventure" transparan yang diletakkan di atas teks
 * pada gambar latar belakang.
 * @version (StartMenu v3 - Tombol Transparan Final)
 */
public class StartButton extends Actor
{
    /**
     * Constructor - Membuat gambar transparan seukuran area tombol.
     */
    public StartButton() {
        // 1. Tentukan ukuran area klik transparan
        //    Sesuaikan angka ini agar pas dengan area "START ADVENTURE" di gambar latar.
        int buttonWidth = 260; // Lebar perkiraan tombol (sesuai kodemu)
        int buttonHeight = 80; // Tinggi perkiraan tombol (sesuai kodemu)

        // 2. Buat gambar yang sepenuhnya transparan dengan ukuran tersebut
        GreenfootImage transparentButton = new GreenfootImage(buttonWidth, buttonHeight);

        // 3. (Opsional) Aktifkan blok ini (hapus /* dan */) untuk melihat area tombol
        
        //Color debugColor = new Color(200, 0, 20, 50); // Merah semi-transparan
        //transparentButton.setColor(debugColor);
        //transparentButton.fill();
        

        // 4. Tetapkan gambar transparan (atau berwarna untuk debug) sebagai gambar Actor
        setImage(transparentButton);
    }


    /**
     * Act - periksa apakah tombol diklik.
     */
    public void act()
    {
        // Cek klik mouse (logika tetap sama)
        if (Greenfoot.mouseClicked(this))
        {
            // Pindah ke Layar Pilih Hero
            HeroSelectWorld selectScreen = new HeroSelectWorld();
            Greenfoot.setWorld(selectScreen);
        }
    }
}
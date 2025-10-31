// === File: ReplayButton.java ===
import greenfoot.*;

public class ReplayButton extends Actor {
    public ReplayButton() {
        // Buat gambar tombol (atau gunakan gambar ikon jika punya)
        GreenfootImage img = new GreenfootImage("Replay", 24, Color.WHITE, new Color(0,0,0,0)); // Teks transparan
        setImage(img);
    }
    
    public void act() {
        if (Greenfoot.mouseClicked(this)) {
            // Pindah kembali ke layar pemilihan Hero
            Greenfoot.setWorld(new HeroSelectWorld()); 
        }
    }
}
import greenfoot.*;
public class ResumeButton extends Actor {
    private World previousWorld;
    public ResumeButton(World previousWorld) {
        this.previousWorld = previousWorld;
        // Buat gambar tombol
        GreenfootImage img = new GreenfootImage("Resume", 24, Color.WHITE, new Color(0,0,0,0));
        setImage(img);
    }
    public void act() {
        if (Greenfoot.mouseClicked(this)) {
            Greenfoot.setWorld(previousWorld); // Kembali ke game
        }
    }
}
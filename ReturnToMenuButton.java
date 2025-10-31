import greenfoot.*;
public class ReturnToMenuButton extends Actor {
    public ReturnToMenuButton() {
        GreenfootImage img = new GreenfootImage("Main Menu", 24, Color.WHITE, new Color(0,0,0,0));
        setImage(img);
    }
    public void act() {
        if (Greenfoot.mouseClicked(this)) {
            Greenfoot.setWorld(new StartMenuWorld()); // Kembali ke menu awal
        }
    }
}
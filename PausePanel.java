import greenfoot.*;

public class PausePanel extends Actor {
    public PausePanel() {
        // Buat gambar kotak menu (misal 200x200)
        GreenfootImage panel = new GreenfootImage(200, 200);
        panel.setColor(new Color(50, 50, 50, 220)); // Abu-abu gelap semi-transparan
        panel.fill();
        panel.setColor(Color.WHITE);
        panel.drawRect(0, 0, panel.getWidth()-1, panel.getHeight()-1); // Border putih
        setImage(panel);
    }
}
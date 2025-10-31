import greenfoot.*;

/**
 * Arrow — proyektil yang ditembakkan oleh Archer.
 * Mengunci target (Enemy) dan bergerak menuju target sampai mengenai atau target mati.
 */
public class HArrow extends Actor {
    private Enemy target;
    private int speed;
    private int damage;
    private String facing;
    private int width = 40;   // ukuran panah (bisa diubah)
    private int height = 10;

    public HArrow(Enemy target, int speed, int damage, String facing) {
        this.target = target;
        this.speed = speed;
        this.damage = damage;
        this.facing = facing;

        GreenfootImage img = new GreenfootImage("panah.png");
        img.scale(width, height);
        if (facing.equals("left")) img.mirrorHorizontally();
        setImage(img);
    }

    @Override
    public void act() {
        if (target == null || target.isDead() || getWorld() == null) {
            getWorld().removeObject(this);
            return;
        }

        turnTowards(target.getX(), target.getY());
        move(speed);

        if (isTouching(target.getClass())) {
            target.takeDamage(damage);
            getWorld().removeObject(this);
        }
    }
}

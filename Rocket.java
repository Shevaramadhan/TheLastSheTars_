import greenfoot.*;

/**
 * Rocket — proyektil Golem yang mengarah ke posisi Hero saat ditembak.
 * Tidak mengunci hero (arah tetap setelah diluncurkan).
 */
public class Rocket extends Actor {
    private static final int SPEED = 5;
    private static final int DAMAGE = 7;

    private double dirX, dirY;
    private boolean isRemoved = false;
    private GreenfootSound sfxRocket = new GreenfootSound("Rocket.mp3");

    public Rocket(Hero target, int startX, int startY) {
        setImage(new GreenfootImage("Rocket1.png"));
        setLocation(startX, startY); // lokasi awal (nanti Greenfoot timpa lagi saat addObject)
        calculateDirection(startX, startY, target);
        sfxRocket.play();
    }

    /**
     * Hitung arah dari posisi awal ke Hero tanpa memakai getX()/getY()
     */
    private void calculateDirection(int startX, int startY, Hero target) {
        if (target == null) {
            dirX = 1; dirY = 0;
            return;
        }
        double dx = target.getX() - startX;
        double dy = target.getY() - startY;
        double len = Math.sqrt(dx * dx + dy * dy);
        if (len == 0) len = 1;
        dirX = dx / len;
        dirY = dy / len;

        setRotation((int) Math.toDegrees(Math.atan2(dy, dx)));
    }

    @Override
    public void act() {
        if (isRemoved) return;
        moveRocket();
        checkHit();
    }

    private void moveRocket() {
        if (getWorld() == null) return;
        int newX = (int) (getX() + dirX * SPEED);
        int newY = (int) (getY() + dirY * SPEED);
        setLocation(newX, newY);

        if (newX < 0 || newX > getWorld().getWidth() ||
            newY < 0 || newY > getWorld().getHeight()) {
            safelyRemove();
        }
    }

    private void checkHit() {
        if (getWorld() == null || isRemoved) return;

        Hero h = (Hero) getOneIntersectingObject(Hero.class);
        if (h != null && !h.isDead() && isTouchingHeroAccurate(h)) {
            h.takeDamage(DAMAGE);
            safelyRemove();
        }
    }

    private boolean isTouchingHeroAccurate(Hero h) {
        int hitRadius = 25;
        int dx = Math.abs(h.getX() - getX());
        int dy = Math.abs(h.getY() - getY());
        return dx < hitRadius && dy < hitRadius;
    }

    private void safelyRemove() {
        if (isRemoved || getWorld() == null) return;
        isRemoved = true;
        getWorld().removeObject(this);
    }
}

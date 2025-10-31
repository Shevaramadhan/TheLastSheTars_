import greenfoot.*;

/**
 * Kelas Arrow - proyektil panah dengan arah menuju posisi hero terakhir.
 */
public class Arrow extends Actor {
    private int speed;
    private int damage;
    private double dx, dy; // arah gerak panah
    private Actor owner;
    private GreenfootImage arrowRight, arrowLeft;

   public Arrow(Actor owner, boolean facingRight, int damage, int speed,
              int startX, int startY, int targetX, int targetY) {
    this.owner = owner;
    this.damage = damage;
    this.speed = speed;

    // muat gambar
    arrowRight = new GreenfootImage("Arrow.png");
    arrowLeft = new GreenfootImage(arrowRight);
    arrowLeft.mirrorHorizontally();
    setImage(facingRight ? arrowRight : arrowLeft);

    // hitung arah dari posisi awal ke target
    double dxTemp = targetX - startX;
    double dyTemp = targetY - startY;
    double distance = Math.sqrt(dxTemp * dxTemp + dyTemp * dyTemp);
    if (distance == 0) distance = 1;
    dx = (dxTemp / distance) * speed;
    dy = (dyTemp / distance) * speed;

    // rotasi panah biar sesuai arah
    setRotation((int) Math.toDegrees(Math.atan2(dyTemp, dxTemp)));
}


    public void act() {
        if (getWorld() == null) return;
        setLocation(getX() + (int) dx, getY() + (int) dy);

        // Periksa tabrakan dengan HERO
        Hero hero = (Hero) getOneObjectAtOffset(0, 0, Hero.class);
        if (hero != null) {
            // Periksa jarak secara manual agar lebih toleran
            int deltaX = Math.abs(hero.getX() - getX());
            int deltaY = Math.abs(hero.getY() - getY());
            if (deltaX < hero.getImage().getWidth() / 2 && deltaY < hero.getImage().getHeight() / 2) {
                hero.takeDamage(damage);
                if (getWorld() != null) getWorld().removeObject(this);
                return;
            }
        }

        // hapus jika di tepi layar
        if (isAtEdge() && getWorld() != null) {
            getWorld().removeObject(this);
        }
    }
}

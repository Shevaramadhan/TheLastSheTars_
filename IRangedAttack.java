/**
 * Interface IRangedAttack
 * Untuk karakter atau musuh yang bisa menyerang jarak jauh.
 */
public interface IRangedAttack {
    void shootProjectile();     // method wajib untuk menembak
    int getProjectileDamage();  // damage yang diberikan proyektil
    int getProjectileSpeed();   // kecepatan proyektil
}

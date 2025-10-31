/**
 * Interface IDamageable
 * Semua objek yang bisa menerima damage (seperti Hero dan Enemy) wajib memiliki method ini.
 */
public interface IDamageable {
    void takeDamage(int damage);  // menerima damage
    int getHealth();              // mendapatkan nilai HP saat ini
    boolean isDead(); 
    int getMaxHealth();// cek apakah objek sudah mati
}

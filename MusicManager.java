import greenfoot.*;

public class MusicManager {
    private static GreenfootSound currentMusic;
    private static String currentFileName = "";

    public static void playMusic(String filename) {
        // Jika musik sedang main dan sama, jangan restart
        if (currentMusic != null && currentFileName.equals(filename) && currentMusic.isPlaying()) {
            return;
        }

        // Hentikan musik lama dulu
        stopMusic();

        // Simpan nama file yang baru
        currentFileName = filename;

        // Mainkan musik baru
        currentMusic = new GreenfootSound(filename);
        currentMusic.playLoop(); // Musik akan berulang terus
    }

    public static void stopMusic() {
        if (currentMusic != null) {
            currentMusic.stop();
            currentMusic = null;
            currentFileName = "";
        }
    }
}

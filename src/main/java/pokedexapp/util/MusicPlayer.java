package pokedexapp.util;

import javax.sound.sampled.*;
import java.io.File;

public class MusicPlayer {

    private static Clip clip;
    private static boolean muted = false;
    public static synchronized void playLoop(String path) {
        stop();
        if (muted) {
            return;
        }
        try {
            File f = new File(path);
            AudioInputStream ais = AudioSystem.getAudioInputStream(f);

            clip = AudioSystem.getClip();
            clip.open(ais);
            clip.loop(Clip.LOOP_CONTINUOUSLY);
            clip.start();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    public static final String SND_CLICK = "assets/music/click.wav";
    public static final String SND_SAVE = "assets/music/save.wav";
    public static final String SND_DELETE = "assets/music/delete.wav";
    public static synchronized void playEffect(String path) {
        if (muted) {
            return;
        }
        try {
            System.out.println("Playing: " + path);

            File f = new File(path);
            AudioInputStream ais = AudioSystem.getAudioInputStream(f);
            Clip fx = AudioSystem.getClip();
            fx.open(ais);
            fx.start();

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    public static synchronized void stop() {
        if (clip != null) {
            try {
                clip.stop();
                clip.close();
            } catch (Exception ignored) {
            }
            clip = null;
        }
    }

    public static synchronized void setMuted(boolean value) {
        muted = value;
        if (muted) {
            stop();
        }
    }

    public static synchronized boolean isMuted() {
        return muted;
    }
}

package project;

import java.net.URL;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;



public class SoundPlayer {
    Clip clip;
    URL path;

    public SoundPlayer () {
        path = getClass().getResource("/cannon.wav");
    }

    @SuppressWarnings({"CallToPrintStackTrace", "UseSpecificCatch"})
    public void setFile () {
        try {
            AudioInputStream audioStream = AudioSystem.getAudioInputStream(path);
            clip = AudioSystem.getClip();
            clip.open(audioStream);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void play () {
        clip.start();
    }

    public void loop () {
        clip.loop(Clip.LOOP_CONTINUOUSLY);
    }

    public void stop () {
        clip.stop();
    }
}
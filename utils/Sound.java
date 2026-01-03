package utils;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import javax.sound.sampled.*;

public class Sound {
    private Map<String, Clip> soundClips;
    
    public Sound() {
        this.soundClips = new HashMap<>();
    }
    
    /**
     * Load sound file dan simpan dalam memory
     */
    public void loadSound(String soundName, String filename) {
        try {
            // Gunakan File path seperti yang user sarankan
            AudioInputStream audioInputStream = AudioSystem.getAudioInputStream(
                new File("assets/sound/" + filename).getAbsoluteFile()
            );
            
            Clip clip = AudioSystem.getClip();
            clip.open(audioInputStream);
            
            soundClips.put(soundName, clip);
            System.out.println("Sound loaded successfully: " + soundName + " from " + filename);
            
        } catch (UnsupportedAudioFileException | IOException | LineUnavailableException e) {
            System.err.println("Error loading sound " + soundName + " from " + filename + ": " + e.getMessage());
        }
    }
    
    /**
     * Play sound sekali
     */
    public void playSound(String soundName) {
        Clip clip = soundClips.get(soundName);
        if (clip != null) {
            clip.setFramePosition(0); // Reset ke awal
            clip.start();
            System.out.println("Playing sound: " + soundName);
        } else {
            System.err.println("Sound not found: " + soundName);
        }
    }
    
    /**
     * Play sound dengan loop (untuk background music)
     */
    public void playSoundLoop(String soundName) {
        Clip clip = soundClips.get(soundName);
        if (clip != null) {
            clip.setFramePosition(0);
            clip.loop(Clip.LOOP_CONTINUOUSLY);
            System.out.println("Playing sound loop: " + soundName);
        } else {
            System.err.println("Sound not found: " + soundName);
        }
    }
    
    /**
     * Stop sound
     */
    public void stopSound(String soundName) {
        Clip clip = soundClips.get(soundName);
        if (clip != null && clip.isRunning()) {
            clip.stop();
            System.out.println("Stopped sound: " + soundName);
        }
    }
    
    /**
     * Stop semua sounds
     */
    public void stopAllSounds() {
        for (Map.Entry<String, Clip> entry : soundClips.entrySet()) {
            if (entry.getValue() != null && entry.getValue().isRunning()) {
                entry.getValue().stop();
                System.out.println("Stopped sound: " + entry.getKey());
            }
        }
    }
    
    /**
     * Check if sound is playing
     */
    public boolean isSoundPlaying(String soundName) {
        Clip clip = soundClips.get(soundName);
        return clip != null && clip.isRunning();
    }
    
    /**
     * Cleanup resources
     */
    public void dispose() {
        stopAllSounds();
        for (Clip clip : soundClips.values()) {
            if (clip != null) {
                clip.close();
            }
        }
        soundClips.clear();
        System.out.println("Sound disposed");
    }
}

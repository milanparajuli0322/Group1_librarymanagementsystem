package controller;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

public final class SoundManager
{
    private static final Map<String, Clip> soundClips = new HashMap<>();

    private SoundManager()
    {
    }

    private static void play(String soundName)
    {
        try
        {
            Clip clip = soundClips.get(soundName);

            if (clip == null)
            {
                URL soundURL = SoundManager.class.getResource("/controller/" + soundName + ".wav");

                if (soundURL == null)
                {
                    System.err.println("Sound file not found: " + soundName);
                    return;
                }

                try (AudioInputStream audioStream =
                        AudioSystem.getAudioInputStream(soundURL))
                {
                    clip = AudioSystem.getClip();
                    clip.open(audioStream);
                }

                soundClips.put(soundName, clip);
            }

            if (clip.isRunning())
            {
                clip.stop();
            }

            clip.setFramePosition(0);
            clip.start();
        }
        catch (Exception e)
        {
            System.err.println("Unable to play sound: " + soundName);
        }
    }

    public static void playClick()
    {
        play("click");
    }

    public static void playSuccess()
    {
        play("success");
    }

    public static void playError()
    {
        play("error");
    }

    public static void playWarning()
    {
        play("warning");
    }

    public static void playReminder()
    {
        play("reminder");
    }

    public static void playAuthentication()
    {
        play("authentication");
    }

    public static void playStartup()
    {
        play("startup");
    }
}

package core.audio;

import java.io.IOException;
import java.net.URL;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.DataLine;
import javax.sound.sampled.FloatControl;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;

public final class GameAudio {
    private static final String SOUND_PATH = "/assets/Sounds/";
    private static final ExecutorService AUDIO_EXECUTOR =
            Executors.newSingleThreadExecutor(runnable -> {
                Thread thread = new Thread(runnable, "chess-audio");
                thread.setDaemon(true);
                return thread;
            });
    private static final ScheduledExecutorService STOP_EXECUTOR =
            Executors.newSingleThreadScheduledExecutor(runnable -> {
                Thread thread = new Thread(runnable, "chess-audio-stop");
                thread.setDaemon(true);
                return thread;
            });
    private static final Map<String, Clip> effectClips = new HashMap<String, Clip>();
    private static final Map<String, Long> effectPlayIds = new HashMap<String, Long>();
    private static final Set<String> unavailableSounds = new HashSet<String>();
    private static Clip musicClip;
    private static String musicName;

    static {
        Runtime.getRuntime().addShutdownHook(new Thread(new Runnable() {
            @Override
            public void run() {
                AUDIO_EXECUTOR.execute(new Runnable() {
                    @Override
                    public void run() {
                        StopAndCloseMusic();
                        for (Clip clip : effectClips.values()) {
                            clip.stop();
                            clip.close();
                        }
                        effectClips.clear();
                    }
                });
                AUDIO_EXECUTOR.shutdown();
                STOP_EXECUTOR.shutdownNow();
                try {
                    AUDIO_EXECUTOR.awaitTermination(2, TimeUnit.SECONDS);
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                }
            }
        }, "chess-audio-shutdown"));
    }

    private GameAudio() {
    }

    public static void PlayMainMenuMusic() {
        PlayMusic("MainMenuSoundtrack.wav");
    }

    public static void PlayInGameMusic() {
        PlayMusic("IngameSoundtrack.wav");
    }

    public static void StopMusic() {
        AUDIO_EXECUTOR.execute(new Runnable() {
            @Override
            public void run() {
                StopAndCloseMusic();
            }
        });
    }

    public static void PlayStartGame() {
        PlayEffect("StartGameSoundeffect.wav", 0);
    }

    public static void PlayGameEnd() {
        PlayEffect("GameEndSoundeffect.wav", 0);
    }

    public static void PlayMove() {
        PlayEffect("MoveSoundeffect.wav", 0);
    }

    public static void PlayCapture() {
        PlayEffect("CaptureSoundeffect.wav", 0);
    }

    public static void PlayShot() {
        PlayEffect("ShootingSoundeffect.wav", 0);
    }

    public static void PlayExplosion() {
        PlayEffect("ExplosionSoundeffect.wav", 1800);
    }

    public static void PlaySummon() {
        PlayEffect("SummonSoundeffect.wav", 0);
    }

    public static void PlayEater() {
        PlayEffect("EaterSoundeffect.wav", 0);
    }

    public static void PlayOrbFusion() {
        PlayEffect("OrbFusionSoundeffect.wav", 0);
    }

    public static void PlayConsumable() {
        PlayEffect("ConsumablesSoundeffect.wav", 0);
    }

    public static void PlayBlackHole() {
        PlayEffect("BlackHoleSoundeffect.wav", 1500, 100);
    }

    public static void PlayShockwave() {
        PlayEffect("ShockwaveKingSoundeffect.wav", 1800);
    }

    public static void PlayTeleport() {
        PlayEffect("TeleportSoundeffect.wav", 1800);
    }

    private static void PlayMusic(final String fileName) {
        AUDIO_EXECUTOR.execute(new Runnable() {
            @Override
            public void run() {
                if (fileName.equals(musicName) && musicClip != null && musicClip.isRunning()) {
                    return;
                }

                StopAndCloseMusic();
                Clip clip = OpenClip(fileName);
                if (clip == null) {
                    return;
                }

                SetVolume(clip, 0.32f);
                musicClip = clip;
                musicName = fileName;
                clip.loop(Clip.LOOP_CONTINUOUSLY);
            }
        });
    }

    private static void PlayEffect(final String fileName, final long maximumDurationMillis) {
        PlayEffect(fileName, maximumDurationMillis, 160);
    }

    private static void PlayEffect(final String fileName, final long maximumDurationMillis,
            final long fadeDurationMillis) {
        AUDIO_EXECUTOR.execute(new Runnable() {
            @Override
            public void run() {
                Clip clip = effectClips.get(fileName);
                if (clip == null) {
                    clip = OpenClip(fileName);
                    if (clip == null) {
                        return;
                    }
                    effectClips.put(fileName, clip);
                }

                if (clip.isRunning()) {
                    return;
                }

                clip.setFramePosition(0);
                SetVolume(clip, 0.85f);
                long playId = effectPlayIds.containsKey(fileName)
                        ? effectPlayIds.get(fileName) + 1
                        : 1;
                effectPlayIds.put(fileName, playId);
                clip.start();

                if (maximumDurationMillis > 0
                        && clip.getMicrosecondLength() > maximumDurationMillis * 1000) {
                    ScheduleEffectFadeOut(fileName, playId, maximumDurationMillis,
                            fadeDurationMillis);
                }
            }
        });
    }

    private static void ScheduleEffectFadeOut(final String fileName, final long playId,
            long maximumDurationMillis, long fadeDurationMillis) {
        final int fadeSteps = 4;
        for (int step = 1; step <= fadeSteps; step++) {
            final int currentStep = step;
            long delay = Math.max(0, maximumDurationMillis - fadeDurationMillis)
                    + (fadeDurationMillis * step / fadeSteps);
            STOP_EXECUTOR.schedule(new Runnable() {
                @Override
                public void run() {
                    AUDIO_EXECUTOR.execute(new Runnable() {
                        @Override
                        public void run() {
                            Clip activeClip = effectClips.get(fileName);
                            Long activePlayId = effectPlayIds.get(fileName);
                            if (activeClip == null || !activeClip.isRunning()
                                    || activePlayId == null || activePlayId != playId) {
                                return;
                            }

                            if (currentStep == fadeSteps) {
                                activeClip.stop();
                                activeClip.setFramePosition(0);
                            } else {
                                SetVolume(activeClip, 0.85f
                                        * (1.0f - (float) currentStep / fadeSteps));
                            }
                        }
                    });
                }
            }, delay, TimeUnit.MILLISECONDS);
        }
    }

    private static Clip OpenClip(String fileName) {
        if (unavailableSounds.contains(fileName)) {
            return null;
        }

        URL resource = GameAudio.class.getResource(SOUND_PATH + fileName);
        if (resource == null) {
            unavailableSounds.add(fileName);
            System.err.println("Không tìm thấy âm thanh: " + SOUND_PATH + fileName);
            return null;
        }

        Clip clip = null;
        try (AudioInputStream input = AudioSystem.getAudioInputStream(resource)) {
            AudioFormat sourceFormat = input.getFormat();
            AudioFormat playbackFormat = sourceFormat;
            AudioInputStream playbackStream = input;

            if (sourceFormat.getSampleSizeInBits() > 16) {
                playbackFormat = new AudioFormat(
                        AudioFormat.Encoding.PCM_SIGNED,
                        sourceFormat.getSampleRate(),
                        16,
                        sourceFormat.getChannels(),
                        sourceFormat.getChannels() * 2,
                        sourceFormat.getSampleRate(),
                        false);
                if (!AudioSystem.isConversionSupported(playbackFormat, sourceFormat)) {
                    unavailableSounds.add(fileName);
                    System.err.println("Không hỗ trợ định dạng âm thanh: " + fileName);
                    return null;
                }
                playbackStream = AudioSystem.getAudioInputStream(playbackFormat, input);
            }

            try {
                clip = (Clip) AudioSystem.getLine(new DataLine.Info(Clip.class, playbackFormat));
                clip.open(playbackStream);
                return clip;
            } finally {
                if (playbackStream != input) {
                    playbackStream.close();
                }
            }
        } catch (UnsupportedAudioFileException | IOException
                | LineUnavailableException | IllegalArgumentException exception) {
            if (clip != null) {
                clip.close();
            }
            unavailableSounds.add(fileName);
            System.err.println("Không thể phát âm thanh " + fileName + ": "
                    + exception.getMessage());
            return null;
        }
    }

    private static void SetVolume(Clip clip, float volume) {
        if (!clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
            return;
        }

        FloatControl volumeControl = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
        float decibels = (float) (20.0 * Math.log10(volume));
        volumeControl.setValue(Math.max(volumeControl.getMinimum(),
                Math.min(volumeControl.getMaximum(), decibels)));
    }

    private static void StopAndCloseMusic() {
        if (musicClip != null) {
            musicClip.stop();
            musicClip.close();
            musicClip = null;
            musicName = null;
        }
    }
}

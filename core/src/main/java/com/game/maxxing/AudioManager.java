package com.game.maxxing;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.utils.Disposable;

import java.util.HashMap;
import java.util.Map;

public class AudioManager implements Disposable {

    private Music currentMusic;
    private String currentMusicPath;

    private final Map<String, Sound> sounds = new HashMap<>();

    private float musicVolume = 0.5f;
    private float sfxVolume = 0.7f;
    private boolean muted = false;

    public void playMusic(String path, boolean looping) {
        playMusic(path, looping, 0f);
    }

    public void playMusic(String path, boolean looping, float startPositionSeconds) {
        // Если этот же трек уже играет — не перезапускаем заново
        if (path.equals(currentMusicPath) && currentMusic != null) {
            if (!currentMusic.isPlaying() && !muted) {
                currentMusic.play();
            }
            return;
        }

        stopMusic();

        currentMusicPath = path;
        currentMusic = Gdx.audio.newMusic(Gdx.files.internal(path));
        currentMusic.setLooping(looping);
        currentMusic.setVolume(muted ? 0f : musicVolume);
        currentMusic.play();

        if (startPositionSeconds > 0f) {
            currentMusic.setPosition(startPositionSeconds);
        }
    }

    public void stopMusic() {
        if (currentMusic != null) {
            currentMusic.stop();
            currentMusic.dispose();
            currentMusic = null;
            currentMusicPath = null;
        }
    }

    public void pauseMusic() {
        if (currentMusic != null && currentMusic.isPlaying()) {
            currentMusic.pause();
        }
    }

    public void resumeMusic() {
        if (currentMusic != null && !currentMusic.isPlaying() && !muted) {
            currentMusic.play();
        }
    }

    public void playSound(String path) {
        if (muted) return;
        Sound sound = sounds.get(path);
        if (sound == null) {
            sound = Gdx.audio.newSound(Gdx.files.internal(path));
            sounds.put(path, sound);
        }
        sound.play(sfxVolume);
    }

    public void setMusicVolume(float volume) {
        this.musicVolume = Math.max(0f, Math.min(1f, volume));
        if (currentMusic != null && !muted) {
            currentMusic.setVolume(this.musicVolume);
        }
    }

    public float getMusicVolume() {
        return musicVolume;
    }

    public void setSfxVolume(float volume) {
        this.sfxVolume = Math.max(0f, Math.min(1f, volume));
    }

    public float getSfxVolume() {
        return sfxVolume;
    }

    public void setMuted(boolean muted) {
        this.muted = muted;
        if (currentMusic != null) {
            currentMusic.setVolume(muted ? 0f : musicVolume);
        }
    }

    public boolean isMuted() {
        return muted;
    }

    @Override
    public void dispose() {
        stopMusic();
        for (Sound sound : sounds.values()) {
            sound.dispose();
        }
        sounds.clear();
    }
}

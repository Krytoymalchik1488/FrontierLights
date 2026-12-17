package com.frontierlights;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.utils.Disposable;

final class GameAudio implements Disposable {
    private static final String MUSIC_KEY = "music";
    private static final String EFFECTS_KEY = "effects";

    private final Preferences preferences = Gdx.app.getPreferences("frontier-lights-settings");
    private final Music theme = Gdx.audio.newMusic(Gdx.files.internal("audio/harbor-theme.wav"));
    private final Sound build = loadSound("place");
    private final Sound shot = loadSound("fire");
    private final Sound hit = loadSound("beacon-hit");
    private final Sound wave = loadSound("wave");

    private boolean musicEnabled = preferences.getBoolean(MUSIC_KEY, true);
    private boolean effectsEnabled = preferences.getBoolean(EFFECTS_KEY, true);
    private boolean suspended;
    private boolean battleMix;
    private float shotCooldown;

    GameAudio() {
        theme.setLooping(true);
        theme.setVolume(.64f);
        syncMusic();
    }

    private Sound loadSound(String name) {
        return Gdx.audio.newSound(Gdx.files.internal("audio/" + name + ".wav"));
    }

    boolean musicEnabled() {
        return musicEnabled;
    }

    boolean effectsEnabled() {
        return effectsEnabled;
    }

    void toggleMusic() {
        musicEnabled = !musicEnabled;
        preferences.putBoolean(MUSIC_KEY, musicEnabled).flush();
        syncMusic();
    }

    void toggleEffects() {
        effectsEnabled = !effectsEnabled;
        preferences.putBoolean(EFFECTS_KEY, effectsEnabled).flush();
        if (effectsEnabled) play(build, .42f);
        else stopEffects();
    }

    void setBattleMix(boolean active) {
        if (battleMix == active) return;
        battleMix = active;
        theme.setVolume(active ? .47f : .64f);
    }

    void update(float elapsed) {
        shotCooldown = Math.max(0, shotCooldown - elapsed);
    }

    void placed() {
        play(build, .62f);
    }

    void fired() {
        if (shotCooldown > 0) return;
        play(shot, .48f);
        shotCooldown = .11f;
    }

    void beaconHit() {
        play(hit, .78f);
    }

    void waveStarted() {
        play(wave, .60f);
    }

    void pause() {
        suspended = true;
        syncMusic();
        stopEffects();
    }

    void resume() {
        suspended = false;
        syncMusic();
    }

    private void syncMusic() {
        if (musicEnabled && !suspended) theme.play();
        else theme.pause();
    }

    private void play(Sound sound, float volume) {
        if (effectsEnabled && !suspended) sound.play(volume);
    }

    private void stopEffects() {
        build.stop();
        shot.stop();
        hit.stop();
        wave.stop();
    }

    @Override public void dispose() {
        theme.dispose();
        build.dispose();
        shot.dispose();
        hit.dispose();
        wave.dispose();
    }
}

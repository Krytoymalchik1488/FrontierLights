package com.frontierlights;

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;

public final class DesktopLauncher {
    public static void main(String[] args) {
        Lwjgl3ApplicationConfiguration config = new Lwjgl3ApplicationConfiguration();
        config.setTitle("Frontier Lights");
        config.setWindowedMode(504, 720);
        config.useVsync(true);
        new Lwjgl3Application(new FrontierLights(), config);
    }
}

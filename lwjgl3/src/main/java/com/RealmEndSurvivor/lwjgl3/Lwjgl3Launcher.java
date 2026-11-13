package com.RealmEndSurvivor.lwjgl3;

import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWNativeX11;

import com.RealmEndSurvivor.MainGame;          // AJOUT
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;   // AJOUT
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;                                    // AJOUT
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Window;                           // AJOUT
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3WindowAdapter;

/** Launches the desktop (LWJGL3) application. */
public class Lwjgl3Launcher {
    public static void main(String[] args) {
        if (StartupHelper.startNewJvmIfRequired()) return; // This handles macOS support and helps on Windows.

        // AJOUT : forcer X11 sous Linux pour avoir la barre de titre d'Ubuntu
        if (isLinux()) {
            GLFW.glfwInitHint(GLFW.GLFW_PLATFORM, GLFW.GLFW_PLATFORM_X11);
        }

        createApplication();
    }

    // AJOUT
    private static boolean isLinux() {
        return System.getProperty("os.name").toLowerCase().contains("linux");
    }

    private static Lwjgl3Application createApplication() {
        return new Lwjgl3Application(new MainGame(), getDefaultConfiguration());
    }

    private static Lwjgl3ApplicationConfiguration getDefaultConfiguration() {
        Lwjgl3ApplicationConfiguration configuration = new Lwjgl3ApplicationConfiguration();
        configuration.setTitle("Realms End Survivor");
        //// Vsync limits the frames per second to what your hardware can display, and helps eliminate
        //// screen tearing. This setting doesn't always work on Linux, so the line after is a safeguard.
        configuration.useVsync(true);
        //// Limits FPS to the refresh rate of the currently active monitor, plus 1 to try to match fractional
        //// refresh rates. The Vsync setting above should limit the actual FPS to match the monitor.
        configuration.setForegroundFPS(Lwjgl3ApplicationConfiguration.getDisplayMode().refreshRate + 1);

        configuration.setWindowedMode(1920, 1080);
        //// You can change these files; they are in lwjgl3/src/main/resources/ .
        configuration.setWindowIcon("libgdx128.png", "libgdx64.png", "libgdx32.png", "libgdx16.png");
        configuration.setResizable(true);
        configuration.setDecorated(true);

        // AJOUT : barre de titre noire (Linux / X11)
        configuration.setWindowListener(new Lwjgl3WindowAdapter() {
            @Override
            public void created(Lwjgl3Window window) {
                if (!isLinux()) return;
                try {
                    long xid = GLFWNativeX11.glfwGetX11Window(window.getWindowHandle());
                    new ProcessBuilder("xprop", "-id", String.valueOf(xid),
                            "-f", "_GTK_THEME_VARIANT", "8u")
                        .start();
                } catch (Exception e) {
                    // pas grave : la barre reste claire
                }
            }
        });

        //        configuration.setOpenGLEmulation(Lwjgl3ApplicationConfiguration.GLEmulation.ANGLE_GLES20, 0, 0);

        return configuration;
    }
}
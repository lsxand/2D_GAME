package com.RealmEndSurvivor;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.ScreenAdapter;

/** {@link com.badlogic.gdx.ApplicationListener} implementation shared by all platforms. */
public class MainGame extends Game {
    @Override
    public void create() {
        setScreen(new GameScreen());
    }

    private static class GameScreen extends ScreenAdapter {
    }
}
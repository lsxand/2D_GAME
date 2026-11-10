package com.RealmEndSurvivor;

import com.RealmEndSurvivor.screens.GameScreen;
import com.badlogic.gdx.Game;

/**
 * {@link com.badlogic.gdx.ApplicationListener} implementation shared by all
 * platforms.
 */
public class MainGame extends Game {
    @Override
    public void create() {
        setScreen(new GameScreen());
    }

    @Override
    public void dispose() {
        super.dispose();
    }

    public void test() {

    }
}
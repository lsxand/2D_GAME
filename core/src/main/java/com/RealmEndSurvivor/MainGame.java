package com.RealmEndSurvivor;

import com.RealmEndSurvivor.screens.GameScreen;
import com.RealmEndSurvivor.screens.MenuScreen;
import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;

/**
 * {@link com.badlogic.gdx.ApplicationListener} implementation shared by all
 * platforms.
 */
public class MainGame extends Game {

    private GameScreen currentGame;

    @Override
    public void create() {
        setScreen(new MenuScreen(this));
    }

    // *** Lance une nouvelle partie et libère l'ancienne ***
    public void startNewGame() {
        GameScreen oldGame = currentGame;

        currentGame = new GameScreen(this);
        setScreen(currentGame);

        if (oldGame != null) {
            // On attend la fin de la frame : l'écran qui a cliqué "Rejouer"
            Gdx.app.postRunnable(oldGame::dispose);
        }
    }

    @Override
    public void dispose() {
        Screen activeScreen = getScreen();
        super.dispose();
        if (activeScreen != null) {
            activeScreen.dispose();
        }
        if (currentGame != null && currentGame != activeScreen) {
            currentGame.dispose();
        }
    }

}
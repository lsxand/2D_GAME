package com.RealmEndSurvivor.screens;

public class GameOverScreen {
    

	@Override public void show() {}
    @Override public void resize(int width, int height) { camera.update(); }
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}

    @Override
    public void dispose() {
        resumeTexture.dispose();
        resumeTextureL.dispose();
        quitTexture.dispose();
        quitTextureL.dispose();
    }
}

package at.game.blockcombinationgame;


import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.InputAdapter;

public class InputHandler extends InputAdapter {

    private final GameScreen game;
    private final Vector3 touchPos = new Vector3();

    // DAS (Delayed Auto Shift) state
    private boolean leftHeld, rightHeld;
    private float dasTimer;
    private static final float DAS_DELAY  = 0.15f;  // seconds before repeat kicks in
    private static final float DAS_REPEAT = 0.05f;  // seconds between repeats

    public InputHandler(GameScreen game) {
        this.game = game;
    }

    @Override
    public boolean keyDown(int keycode) {
        switch (keycode) {
            case Keys.LEFT:  case Keys.A: leftHeld  = true; game.moveLeft();  dasTimer = 0; return true;
            case Keys.RIGHT: case Keys.D: rightHeld = true; game.moveRight(); dasTimer = 0; return true;
            case Keys.DOWN:  case Keys.S: game.softDrop(); return true;
            case Keys.SPACE:              game.hardDrop(); return true;
            case Keys.UP:    case Keys.W: game.rotateClockwise(); return true;
            case Keys.Z:                  game.rotateCounterClockwise(); return true;
            case Keys.R:                  game.restart(); return true;
            case Keys.ESCAPE:             game.togglePause(); return true;
        }
        return false;
    }

    @Override
    public boolean keyUp(int keycode) {
        switch (keycode) {
            case Keys.LEFT:  case Keys.A: leftHeld  = false; return true;
            case Keys.RIGHT: case Keys.D: rightHeld = false; return true;
        }
        return false;
    }

    @Override
    public boolean touchDragged(int screenX, int screenY, int pointer) {
        return handleSlider(screenX, screenY);
    }

    private boolean handleSlider(int screenX, int screenY) {
        // Nur reagieren, wenn das Spiel pausiert ist
        if (game.isPaused()) {
            // 1. Umrechnen der Klick-Koordinaten (Pixel) in Welt-Koordinaten (Viewport)
            touchPos.set(screenX, screenY, 0);
            game.getViewport().unproject(touchPos);

            // 2. Slider-Dimensionen (Müssen exakt wie im Renderer sein!)
            float centerX = game.getViewport().getWorldWidth() / 2f;
            float centerY = game.getViewport().getWorldHeight()  / 2f;
            float sliderY = centerY - 40;
            float sliderX = centerX - 40;
            float sliderWidth = 200;

            // 3. Prüfen, ob der Klick im Bereich des Sliders ist (mit Y-Puffer)
            if (touchPos.x >= sliderX - 10 && touchPos.x <= sliderX + sliderWidth + 10 &&
                touchPos.y >= sliderY - 30 && touchPos.y <= sliderY + 30) {
                
                // 4. Prozentwert berechnen (0.0 bis 1.0)
                float relativeX = touchPos.x - sliderX;
                float newVolume = relativeX / sliderWidth;
                
                // 5. Lautstärke begrenzen und im GameScreen setzen
                newVolume = Math.max(0, Math.min(1, newVolume));
                game.updateVolume(newVolume);
                return true;
            }
        }
        return false;
    }

    /** Call from GameScreen.render() each frame to handle DAS. */
    public void update(float delta) {
        if (!leftHeld && !rightHeld) return;
        dasTimer += delta;
        if (dasTimer >= DAS_DELAY) {
            float repeatWindow = dasTimer - DAS_DELAY;
            // How many repeat ticks should have fired?
            int ticks = (int)(repeatWindow / DAS_REPEAT);
            if (ticks > 0) {
                for (int i = 0; i < ticks; i++) {
                    if (leftHeld)  game.moveLeft();
                    if (rightHeld) game.moveRight();
                }
                // Reset so we don't fire the same ticks again next frame
                dasTimer = DAS_DELAY + (repeatWindow - ticks * DAS_REPEAT);
            }
        }
    }

    
}
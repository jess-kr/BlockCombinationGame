package at.game.blockcombinationgame;


import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

import java.util.ArrayList;
import java.util.List;

public class GameOverScreen implements Screen {
    private static final int V_WIDTH  = 640;
    private static final int V_HEIGHT = 720;
    private static final int MAX_NAME_LENGTH = 3;

    private static final Color BG         = new Color(0.07f, 0.07f, 0.12f, 1f);
    private static final Color ACCENT     = new Color(0.2f, 0.85f, 0.2f, 1f);
    private static final Color DIM        = new Color(1f, 1f, 1f, 0.25f);
    private static final Color INPUT_BG   = new Color(0.12f, 0.12f, 0.2f, 1f);
    private static final Color INPUT_BORD = new Color(1f, 1f, 1f, 0.3f);
    private static final Color GOLD       = new Color(1f, 0.84f, 0f, 1f);
    private static final Color ROW_EVEN   = new Color(0.10f, 0.10f, 0.18f, 1f);
    private static final Color ROW_ODD    = new Color(0.13f, 0.13f, 0.22f, 1f);
    private static final Color HEADER_BG  = new Color(0.15f, 0.15f, 0.28f, 1f);

    private static final int SB_X      = 100;
    private static final int SB_Y      = 430;
    private static final int SB_W      = 440;
    private static final int ROW_H     = 24;
    private static final int HEADER_H  = 26;
    private static final int SB_ROWS   = 5;

    private static final int BOX_W  = 400;
    private static final int BOX_H  = 50;
    private static final int BOX_Y  = 180;
    private static final int BTN_W  = 400;
    private static final int BTN_H  = 48;
    private static final int BTN_Y  = 100;

    private float xCenter;
    

    private final Main         game;
    private final JDBC         db;
    private final Viewport     viewport;
    private final ShapeRenderer sr;
    private final SpriteBatch  batch;
    private final BitmapFont   titleFont;
    private final BitmapFont   font;
    private final BitmapFont   smallFont;
    private final BitmapFont   tinyFont;

    private final StringBuilder nameInput = new StringBuilder();
    private float  cursorBlink = 0f;
    private String errorMsg    = "";
    private List<ScoreEntry> topScores = new ArrayList<>();

    private final int finalScore;
    private final int finalLevel;
    private final int finalLines;

    public GameOverScreen(Main game, JDBC db, int score, int level, int lines) {
        this.game       = game;
        this.db         = db;
        this.finalScore = score;
        this.finalLevel = level;
        this.finalLines = lines;

        viewport = new FitViewport(V_WIDTH, V_HEIGHT);
        xCenter  = viewport.getWorldWidth()  / 2f;
        

        sr        = new ShapeRenderer();
        batch     = new SpriteBatch();
        titleFont = new BitmapFont();
        font      = new BitmapFont();
        smallFont = new BitmapFont();
        tinyFont  = new BitmapFont();
        titleFont.getData().setScale(3f);
        font.getData().setScale(1.4f);
        smallFont.getData().setScale(1.0f);
        tinyFont.getData().setScale(0.85f);

        loadScores();
    }

    private void loadScores() {
        topScores = db.getTopScoresList(SB_ROWS);
    }

    // ── Input ─────────────────────────────────────────────────────────────────

    @Override
    public void show() {
        Gdx.input.setInputProcessor(new InputAdapter() {
            @Override
            public boolean keyDown(int keycode) {
                if (keycode == Keys.ENTER) { tryProceed(); return true; }
                if (keycode == Keys.BACKSPACE && nameInput.length() > 0) {
                    nameInput.deleteCharAt(nameInput.length() - 1);
                    errorMsg = "";
                    return true;
                }
                return false;
            }

            @Override
            public boolean keyTyped(char c) {
                if (c >= 32 && c < 127 && nameInput.length() < MAX_NAME_LENGTH) {
                    nameInput.append(c);
                    errorMsg = "";
                    return true;
                }
                return false;
            }
        });
    }

    // ── Render ────────────────────────────────────────────────────────────────

    @Override
    public void render(float delta) {
        cursorBlink = (cursorBlink + delta) % 1f;

        Gdx.gl.glClearColor(BG.r, BG.g, BG.b, BG.a);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        viewport.apply();
        sr.setProjectionMatrix(viewport.getCamera().combined);
        batch.setProjectionMatrix(viewport.getCamera().combined);

        sr.begin(ShapeType.Filled);
        drawScoreboardBg();
        drawInputBox();
        drawRestartButton();
        sr.end();

        sr.begin(ShapeType.Line);
        drawInputBoxBorder();
        drawRestartButtonBorder();
        sr.end();

        batch.begin();
        drawText();
        drawScoreboardText();
        batch.end();
    }

    // ── Scoreboard ────────────────────────────────────────────────────────────

    private void drawScoreboardBg() {
        sr.setColor(HEADER_BG);
        sr.rect(SB_X, SB_Y - HEADER_H, SB_W, HEADER_H);
        for (int i = 0; i < SB_ROWS; i++) {
            sr.setColor(i % 2 == 0 ? ROW_EVEN : ROW_ODD);
            sr.rect(SB_X, SB_Y - HEADER_H - (i + 1) * ROW_H, SB_W, ROW_H);
        }
    }

    private void drawScoreboardText() {
        int col1 = SB_X + 10;
        int col2 = SB_X + 44;
        int col3 = SB_X + 240;
        int col4 = SB_X + 330;
        int col5 = SB_X + 400;

        smallFont.setColor(DIM);
        smallFont.draw(batch, "HIGH SCORES", SB_X, SB_Y + 16, SB_W, Align.center, false);

        int headerTextY = SB_Y - 7;
        tinyFont.setColor(new Color(0.5f, 0.9f, 1f, 1f));
        tinyFont.draw(batch, "#",     col1, headerTextY);
        tinyFont.draw(batch, "NAME",  col2, headerTextY);
        tinyFont.draw(batch, "SCORE", col3, headerTextY);
        tinyFont.draw(batch, "LVL",   col4, headerTextY);
        tinyFont.draw(batch, "LINES", col5, headerTextY);

        for (int i = 0; i < SB_ROWS; i++) {
            int rowY = SB_Y - HEADER_H - i * ROW_H - 6;
            boolean isFirst = (i == 0 && !topScores.isEmpty());

            if (i < topScores.size()) {
                ScoreEntry e = topScores.get(i);
                tinyFont.setColor(isFirst ? GOLD : Color.WHITE);
                tinyFont.draw(batch, String.valueOf(i + 1),      col1, rowY);
                tinyFont.draw(batch, e.name(),                   col2, rowY);
                tinyFont.draw(batch, String.valueOf(e.score()),  col3, rowY);
                tinyFont.draw(batch, String.valueOf(e.level()),  col4, rowY);
                tinyFont.draw(batch, String.valueOf(e.lines()),  col5, rowY);
            } else {
                tinyFont.setColor(DIM);
                tinyFont.draw(batch, String.valueOf(i + 1), col1, rowY);
                tinyFont.draw(batch, "-", col2, rowY);
                tinyFont.draw(batch, "-", col3, rowY);
                tinyFont.draw(batch, "-", col4, rowY);
                tinyFont.draw(batch, "-", col5, rowY);
            }
        }
    }

    // ── Shapes ────────────────────────────────────────────────────────────────

    private void drawInputBox() {
        sr.setColor(INPUT_BG);
        sr.rect(xCenter - BOX_W / 2f, BOX_Y, BOX_W, BOX_H);
    }

    private void drawInputBoxBorder() {
        sr.setColor(!errorMsg.isEmpty()
                ? new Color(0.85f, 0.15f, 0.15f, 1f)
                : INPUT_BORD);
        sr.rect(xCenter - BOX_W / 2f, BOX_Y, BOX_W, BOX_H);
    }

    private void drawRestartButton() {
        sr.setColor(nameInput.length() > 0
                ? new Color(0.15f, 0.6f, 0.25f, 1f)
                : new Color(0.2f, 0.2f, 0.2f, 1f));
        sr.rect(xCenter - BTN_W / 2f, BTN_Y, BTN_W, BTN_H);
    }

    private void drawRestartButtonBorder() {
        sr.setColor(nameInput.length() > 0 ? ACCENT : DIM);
        sr.rect(xCenter - BTN_W / 2f, BTN_Y, BTN_W, BTN_H);
    }

    // ── Text ──────────────────────────────────────────────────────────────────

    private void drawText() {
        titleFont.setColor(ACCENT);
        titleFont.draw(batch, "BLOCK COMBINATION GAME", 0, 660, V_WIDTH, Align.center, false);

        smallFont.setColor(DIM);
        smallFont.draw(batch, "try your best", 0, 610, V_WIDTH, Align.center, false);

        titleFont.setColor(Color.RED);
        titleFont.draw(batch, "GAME OVER", 0, 580, V_WIDTH, Align.center, false);

        titleFont.setColor(Color.WHITE);
        titleFont.draw(batch, String.format("SCORE: %d", finalScore), 0, 530, V_WIDTH, Align.center, false);

        font.setColor(Color.WHITE);
        font.draw(batch, "Enter your name to save your score", 0, 260, V_WIDTH, Align.center, false);

        // Name input + blinking cursor
        String display = nameInput.toString() + (cursorBlink < 0.5f ? "|" : " ");
        font.setColor(nameInput.length() > 0 ? Color.WHITE : DIM);
        font.draw(batch, display, 0, BOX_Y + 34, V_WIDTH, Align.center, false);

        // Character counter
        smallFont.setColor(DIM);
        smallFont.draw(batch, nameInput.length() + "/" + MAX_NAME_LENGTH,
                xCenter + BOX_W / 2f - 50, BOX_Y - 8);

        if (!errorMsg.isEmpty()) {
            smallFont.setColor(new Color(1f, 0.4f, 0.4f, 1f));
            smallFont.draw(batch, errorMsg, 0, BOX_Y - 28, V_WIDTH, Align.center, false);
        }

        font.setColor(nameInput.length() > 0 ? Color.WHITE : DIM);
        font.draw(batch, "PRESS ENTER TO RESTART", 0, BTN_Y + 32, V_WIDTH, Align.center, false);
    }

    // ── Logic ─────────────────────────────────────────────────────────────────

    private void tryProceed() {
        String name = nameInput.toString().trim();
        if (name.isEmpty()) {
            game.setScreen(new StartScreen(game, db));
            return;
        }
        try {
            db.saveScore(name, finalScore, finalLevel, finalLines);
            game.setScreen(new StartScreen(game, db));
            dispose();
        } catch (Exception e) {
            errorMsg = "Database error";
            e.printStackTrace();
        }
    }

    // ── Screen lifecycle ──────────────────────────────────────────────────────

    @Override public void resize(int w, int h) { viewport.update(w, h, true); }
    @Override public void pause()  {}
    @Override public void resume() {}
    @Override public void hide()   {}

    @Override
    public void dispose() {
        sr.dispose();
        batch.dispose();
        titleFont.dispose();
        font.dispose();
        smallFont.dispose();
        tinyFont.dispose();
    }
}
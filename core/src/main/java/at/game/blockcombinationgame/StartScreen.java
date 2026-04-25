package at.game.blockcombinationgame;


import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

import java.util.ArrayList;
import java.util.List;

public class StartScreen implements Screen {

    private static final int V_WIDTH = 640;
    private static final int V_HEIGHT = 720;

    private static final Color BG = new Color(0.07f, 0.07f, 0.12f, 1f);
    private static final Color ACCENT = new Color(0.2f, 0.85f, 0.2f, 1f);
    private static final Color DIM = new Color(1f, 1f, 1f, 0.25f);
    // private static final Color INPUT_BG = new Color(0.12f, 0.12f, 0.2f, 1f);
    // private static final Color INPUT_BORD = new Color(1f, 1f, 1f, 0.3f);
    private static final Color GOLD = new Color(1f, 0.84f, 0f, 1f);
    private static final Color ROW_EVEN = new Color(0.10f, 0.10f, 0.18f, 1f);
    private static final Color ROW_ODD = new Color(0.13f, 0.13f, 0.22f, 1f);
    private static final Color HEADER_BG = new Color(0.15f, 0.15f, 0.28f, 1f);

    // Scoreboard layout constants
    private static final int SB_X = 100;
    private static final int SB_Y = 430;
    private static final int SB_W = 440;
    private static final int ROW_H = 24;
    private static final int HEADER_H = 26;
    private static final int SB_ROWS = 5;

    private float xCenter;
  
    private final Main game;
    private final JDBC db;
    private final Viewport viewport;
    private final ShapeRenderer sr;
    private final SpriteBatch batch;
    private final BitmapFont titleFont;
    private final BitmapFont font;
    private final BitmapFont smallFont;
    private final BitmapFont tinyFont;

    private float cursorBlink = 0f;
    private String errorMsg = "";
    private List<ScoreEntry> topScores = new ArrayList<>();
    private float musicVolume = 0.2f;

    protected static Music startmusic = Gdx.audio.newMusic(Gdx.files.internal("startmusic.mp3"));

    public StartScreen(Main game, JDBC db) {
        this.game = game;
        this.db = db;
        viewport = new FitViewport(V_WIDTH, V_HEIGHT);
        xCenter = viewport.getWorldWidth() / 2f;
        
        sr = new ShapeRenderer();
        batch = new SpriteBatch();
        titleFont = new BitmapFont();
        font = new BitmapFont();
        smallFont = new BitmapFont();
        tinyFont = new BitmapFont();
        titleFont.getData().setScale(3f);
        font.getData().setScale(1.4f);
        smallFont.getData().setScale(1.0f);
        tinyFont.getData().setScale(0.85f);

        startmusic.setLooping(true);
        startmusic.setVolume(musicVolume);
        startmusic.play();

        loadScores();
    }

    private void loadScores() {
        topScores = db.getTopScoresList(SB_ROWS);
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(new InputAdapter() {
            @Override
            public boolean keyDown(int keycode) {
                if (keycode == Keys.ENTER) {
                    tryProceed();
                    return true;
                }
                return false;
            }

            @Override
            public boolean touchDown(int sx, int sy, int pointer, int button) {
                Vector3 v = new Vector3(sx, sy, 0);
                viewport.getCamera().unproject(v,
                        viewport.getScreenX(), viewport.getScreenY(),
                        viewport.getScreenWidth(), viewport.getScreenHeight());

                // Match the button rect from drawStartButton: rect(xCenter-50, 100, 100, 48)
                if (v.x >= xCenter - BTN_W/2f && v.x <= xCenter + BTN_W/2f
                        && v.y >= BTN_Y && v.y <= BTN_Y + BTN_H) {
                    tryProceed();
                    return true;
                }
                return false;
            }
        });
    }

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
        // drawInputBox();
        drawStartButton();
        sr.end();

        sr.begin(ShapeType.Line);
        // drawInputBoxBorder();
        drawStartButtonBorder();
        sr.end();

        batch.begin();
        drawText();
        drawScoreboardText();
        batch.end();
    }

    // ── Scoreboard ────────────────────────────────────────────────────────────

    private void drawScoreboardBg() {
        // Header row
        sr.setColor(HEADER_BG);
        sr.rect(SB_X, SB_Y - HEADER_H, SB_W, HEADER_H);

        // Data rows with alternating colors
        for (int i = 0; i < SB_ROWS; i++) {
            sr.setColor(i % 2 == 0 ? ROW_EVEN : ROW_ODD);
            sr.rect(SB_X, SB_Y - HEADER_H - (i + 1) * ROW_H, SB_W, ROW_H);
        }
    }

    private void drawScoreboardText() {
        int col1 = SB_X + 10; // rank
        int col2 = SB_X + 44; // name
        int col3 = SB_X + 240; // score
        int col4 = SB_X + 330; // level
        int col5 = SB_X + 400; // lines

        // Section label above the table
        smallFont.setColor(DIM);
        smallFont.draw(batch, "HIGH SCORES", SB_X, SB_Y + 16, SB_W, Align.center, false);

        // Header
        int headerTextY = SB_Y - 7;
        tinyFont.setColor(new Color(0.5f, 0.9f, 1f, 1f));
        tinyFont.draw(batch, "#", col1, headerTextY);
        tinyFont.draw(batch, "NAME", col2, headerTextY);
        tinyFont.draw(batch, "SCORE", col3, headerTextY);
        tinyFont.draw(batch, "LVL", col4, headerTextY);
        tinyFont.draw(batch, "LINES", col5, headerTextY);

        // Rows
        for (int i = 0; i < SB_ROWS; i++) {
            int rowY = SB_Y - HEADER_H - i * ROW_H - 6;
            boolean isFirst = (i == 0 && !topScores.isEmpty());

            if (i < topScores.size()) {
                ScoreEntry e = topScores.get(i);
                tinyFont.setColor(isFirst ? GOLD : Color.WHITE);
                tinyFont.draw(batch, String.valueOf(i + 1), col1, rowY);
                tinyFont.draw(batch, e.name(), col2, rowY);
                tinyFont.draw(batch, String.valueOf(e.score()), col3, rowY);
                tinyFont.draw(batch, String.valueOf(e.level()), col4, rowY);
                tinyFont.draw(batch, String.valueOf(e.lines()), col5, rowY);
            } else {
                // Empty row placeholder
                tinyFont.setColor(DIM);
                tinyFont.draw(batch, String.valueOf(i + 1), col1, rowY);
                tinyFont.draw(batch, "-", col2, rowY);
                tinyFont.draw(batch, "-", col3, rowY);
                tinyFont.draw(batch, "-", col4, rowY);
                tinyFont.draw(batch, "-", col5, rowY);
            }
        }
    }

    // ── Existing drawing ──────────────────────────────────────────────────────

   
    private static final int BTN_Y = 100;
    private static final int BTN_W = 200;
    private static final int BTN_H = 48;

    // private void drawInputBox() {
    // sr.setColor(INPUT_BG);
    // sr.rect(BOX_X, BOX_Y, BOX_W, BOX_H);
    // }

    // private void drawInputBoxBorder() {
    // boolean hasError = !errorMsg.isEmpty();
    // sr.setColor(hasError
    // ? new Color(0.85f, 0.15f, 0.15f, 1f)
    // : INPUT_BORD);
    // sr.rect(BOX_X, BOX_Y, BOX_W, BOX_H);
    // }

    private void drawStartButton() {
        boolean ready = true;
        sr.setColor(ready
                ? new Color(0.15f, 0.6f, 0.25f, 1f)
                : new Color(0.2f, 0.2f, 0.2f, 1f));
        sr.rect(xCenter - (BTN_W/2f), BTN_Y, BTN_W, BTN_H);
    }

    private void drawStartButtonBorder() {
        boolean ready = true;
        sr.setColor(ready ? ACCENT : DIM);
        sr.rect(xCenter - (BTN_W/2f), BTN_Y, BTN_W, BTN_H);
    }

    private void drawText() {
        titleFont.setColor(ACCENT);
        titleFont.draw(batch, "BLOCK COMBINATION GAME", 0, 660, V_WIDTH, Align.center, false);

        smallFont.setColor(DIM);
        smallFont.draw(batch, "try your best", 0, 610, V_WIDTH, Align.center, false);

        if (!errorMsg.isEmpty()) {
            smallFont.setColor(new Color(1f, 0.4f, 0.4f, 1f));
            smallFont.draw(batch, errorMsg, 0, BTN_Y - 28, V_WIDTH, Align.center, false);
        }

        font.setColor(Color.GOLD);
        font.draw(batch, "START", 0, 135, V_WIDTH, Align.center, false);

        smallFont.setColor(DIM);
        smallFont.draw(batch, "Press ENTER to START the GAME", 0, 50, V_WIDTH, Align.center, false);
    }

    // ── Logic ─────────────────────────────────────────────────────────────────

    private void tryProceed() {
        game.setScreen(new PieceSelectScreen(game));
        dispose();
    }

    // ── Screen lifecycle ──────────────────────────────────────────────────────

    @Override
    public void resize(int w, int h) {
        viewport.update(w, h, true);
    }

    @Override
    public void pause() {
    }

    @Override
    public void resume() {
    }

    @Override
    public void hide() {
    }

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
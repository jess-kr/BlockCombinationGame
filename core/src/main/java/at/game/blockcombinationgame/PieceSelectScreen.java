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
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

import java.util.EnumSet;
import java.util.Set;

public class PieceSelectScreen implements Screen {

    private static final int TILE = 24;
    private static final int CELL_W = 120; // width of each grid cell
    private static final int CELL_H = 120; // height of each grid cell
    private static final int COLS = 4; // pieces per row
    private static final int GRID_X = 60; // grid left edge
    private static final int GRID_Y = 420; // grid top edge (LibGDX bottom-up)
    private static final int V_WIDTH = 640;
    private static final int V_HEIGHT = 720;

    private static final Color BG = new Color(0.07f, 0.07f, 0.12f, 1f);
    private static final Color BORDER_ON = new Color(0.2f, 0.85f, 0.2f, 1f); // green
    private static final Color BORDER_OFF = new Color(0.85f, 0.15f, 0.15f, 1f); // red
    private static final Color CURSOR_COL = new Color(1f, 1f, 1f, 0.6f);
    private static final Color DIM = new Color(1f, 1f, 1f, 0.18f);

    private final Main game;
    private final Set<Block> enabled = EnumSet.allOf(Block.class);
    private final Block[] pieces = Block.values();
    private int cursor = 0;

    private final ShapeRenderer sr;
    private final SpriteBatch batch;
    private final BitmapFont font;
    private final BitmapFont smallFont;
    private final Viewport viewport;

    private float xCenter;
  

   

    public PieceSelectScreen(Main game) {
        this.game = game;
        viewport = new FitViewport(V_WIDTH, V_HEIGHT);
        xCenter = viewport.getWorldWidth()/2f;
        sr = new ShapeRenderer();
        batch = new SpriteBatch();
        font = new BitmapFont();
        smallFont = new BitmapFont();
        font.getData().setScale(1.5f);
        smallFont.getData().setScale(1.0f);
        
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(new InputAdapter() {
            @Override
            public boolean keyDown(int keycode) {
                switch (keycode) {
                    case Keys.LEFT:
                    case Keys.A:
                        cursor = (cursor - 1 + pieces.length) % pieces.length;
                        return true;
                    case Keys.RIGHT:
                    case Keys.D:
                        cursor = (cursor + 1) % pieces.length;
                        return true;
                    case Keys.UP:
                    case Keys.W:
                        cursor = (cursor - COLS + pieces.length) % pieces.length;
                        return true;
                    case Keys.DOWN:
                    case Keys.S:
                        cursor = (cursor + COLS) % pieces.length;
                        return true;
                    case Keys.SPACE:
                        toggle(pieces[cursor]);
                        return true;
                    case Keys.ENTER:
                    case Keys.G:
                        startGame();
                        return true;
                }
                return false;
            }

            @Override
            public boolean touchDown(int sx, int sy, int pointer, int button) {
                // Convert screen coords to virtual coords
                Vector3 v = new Vector3(sx, sy, 0);
                viewport.getCamera().unproject(v,
                        viewport.getScreenX(), viewport.getScreenY(),
                        viewport.getScreenWidth(), viewport.getScreenHeight());
                int vx = (int) v.x;
                int vy = (int) v.y;

                for (int i = 0; i < pieces.length; i++) {
                    int[] pos = cellPos(i);
                    if (vx >= pos[0] && vx <= pos[0] + CELL_W
                            && vy >= pos[1] && vy <= pos[1] + CELL_H) {
                        cursor = i;
                        toggle(pieces[i]);
                        return true;
                    }
                }
                int[] btn = startButtonPos();
                if (vx >= btn[0] && vx <= btn[0] + btn[2]
                        && vy >= btn[1] && vy <= btn[1] + btn[3]) {
                    startGame();
                }
                return false;
            }
        });
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(BG.r, BG.g, BG.b, BG.a);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        viewport.apply();
        sr.setProjectionMatrix(viewport.getCamera().combined);
        batch.setProjectionMatrix(viewport.getCamera().combined);

        sr.begin(ShapeType.Filled);
        drawCells(true);
        drawStartButton(true);
        sr.end();

        sr.begin(ShapeType.Line);
        drawCells(false);
        drawStartButton(false);
        sr.end();

        batch.begin();
        drawText();
        batch.end();
    }

    // ── Drawing ───────────────────────────────────────────────────────────────

    private void drawCells(boolean filled) {
        for (int i = 0; i < pieces.length; i++) {
            Block t = pieces[i];
            boolean on = enabled.contains(t);
            int[] pos = cellPos(i);
            int cx = pos[0], cy = pos[1];

            if (filled) {
                // Cell background
                sr.setColor(on
                        ? new Color(0.1f, 0.22f, 0.1f, 1f)
                        : new Color(0.22f, 0.08f, 0.08f, 1f));
                sr.rect(cx, cy, CELL_W, CELL_H);

                // Cursor highlight overlay
                if (i == cursor) {
                    sr.setColor(1f, 1f, 1f, 0.07f);
                    sr.rect(cx, cy, CELL_W, CELL_H);
                }

                // Piece preview, centered in cell
                drawPreview(t, on, cx, cy);

            } else {
                // Border — green if on, red if off
                Color border = on ? BORDER_ON : BORDER_OFF;
                sr.setColor(border);
                sr.rect(cx, cy, CELL_W, CELL_H);

                // Thicker cursor outline (draw as stacked lines)
                if (i == cursor) {
                    sr.setColor(CURSOR_COL);
                    sr.rect(cx - 2, cy - 2, CELL_W + 4, CELL_H + 4);
                    sr.rect(cx - 3, cy - 3, CELL_W + 6, CELL_H + 6);
                }
            }
        }
    }

   private void drawPreview(Block t, boolean on, int cx, int cy) {
    int[][] cells = t.shape;
    int pieceRows = cells.length;
    int pieceCols = cells[0].length;

    // Actual pixel size of this piece's bounding box
    int pieceW = pieceCols * TILE;
    int pieceH = pieceRows * TILE;

    // Center the bounding box in the cell, leaving 20px at bottom for label
    int usableH = CELL_H - 20;
    int offsetX = cx + (CELL_W - pieceW) / 2;
    int offsetY = cy + 20 + (usableH - pieceH) / 2;

    for (int r = 0; r < pieceRows; r++) {
        for (int c = 0; c < pieceCols; c++) {
            if (cells[r][c] == 0) continue;

            float px = offsetX + c * TILE;
            float py = offsetY + (pieceRows - 1 - r) * TILE;  // flip Y

            Color col = on ? t.color : DIM;

            sr.setColor(col.r * 0.5f, col.g * 0.5f, col.b * 0.5f, on ? 1f : 0.3f);
            sr.rect(px, py, TILE, TILE);

            sr.setColor(col.r, col.g, col.b, on ? 1f : 0.3f);
            sr.rect(px + 2, py + 2, TILE - 5, TILE - 5);

            sr.setColor(
                Math.min(col.r + 0.3f, 1f),
                Math.min(col.g + 0.3f, 1f),
                Math.min(col.b + 0.3f, 1f),
                on ? 0.5f : 0.1f);
            sr.rect(px + 3, py + TILE - 7, TILE - 12, 3);
        }
    }
}

    private void drawStartButton(boolean filled) {


        int[] b = startButtonPos();
        boolean canStart = !enabled.isEmpty();
        Color col = canStart
                ? new Color(0.15f, 0.6f, 0.25f, 1f)
                : new Color(0.3f, 0.3f, 0.3f, 1f);

        if (filled) {
            sr.setColor(col);
        } else {
            sr.setColor(Math.min(col.r + 0.3f, 1f),
                    Math.min(col.g + 0.3f, 1f),
                    Math.min(col.b + 0.3f, 1f), 1f);
        }
        sr.rect(b[0], b[1], b[2], b[3]);
    }

    private void drawText() {
    font.setColor(Color.WHITE);
    font.draw(batch, "Select Pieces", 0, GRID_Y + 60, V_WIDTH, Align.center, false);

    smallFont.setColor(new Color(1f, 1f, 1f, 0.4f));
    smallFont.draw(batch, "Arrow keys to move   SPACE to toggle   ENTER to start",
            0, GRID_Y + 32, V_WIDTH, Align.center, false);

    // Piece name labels centered at the bottom of each cell
    for (int i = 0; i < pieces.length; i++) {
        Block t  = pieces[i];
        boolean   on = enabled.contains(t);
        int[]    pos = cellPos(i);

        smallFont.setColor(on ? BORDER_ON : BORDER_OFF);
        smallFont.draw(batch, t.name(), pos[0], pos[1] + 20, CELL_W, Align.center, false);
    }

    // Start button label
    int[] b = startButtonPos();
    boolean canStart = enabled.size() >= 3;
    smallFont.setColor(canStart ? Color.GOLD : DIM);
    smallFont.draw(batch, "START  [ ENTER ]", b[0], b[1] + 26, b[2], Align.center, false);

    if (!canStart) {
        smallFont.setColor(new Color(1f, 0.4f, 0.4f, 1f));
        smallFont.draw(batch, "Select at least three pieces", 0, 36, V_WIDTH, Align.center, false);
    }
}

    // ── Helpers ───────────────────────────────────────────────────────────────

    private int[] cellPos(int i) {
        int col = i % COLS;
        int row = i / COLS;
        int x = GRID_X + col * (CELL_W + 8);
        int y = GRID_Y - row * (CELL_H + 8) - CELL_H;
        return new int[] { x, y };
    }

    /** Returns {x, y, w, h} of the start button. */
    private int[] startButtonPos() {
        int rows = (int) Math.ceil((double) pieces.length / COLS);
        int gridBottom = GRID_Y - rows * (CELL_H + 8);
        int w = 220, h = 44;
        int x = GRID_X + (COLS * (CELL_W + 8)) / 2 - w / 2;
        int y = gridBottom - 60;
        return new int[] { x, y, w, h };
    }

    private void toggle(Block t) {
        if (enabled.contains(t)) {
            if (enabled.size() > 1)
                enabled.remove(t);
        } else {
            enabled.add(t);
        }
    }

    private void startGame() {
        if (enabled.isEmpty())
            return;
        StartScreen.startmusic.stop();
        game.setScreen(new GameScreen(game, EnumSet.copyOf(enabled)));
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
        font.dispose();
        smallFont.dispose();
        StartScreen.startmusic.dispose();
    }
}
package at.game.blockcombinationgame;


import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.utils.viewport.Viewport;

public class Renderer {

    public static final int TILE = 32;
    public static final int BOARD_X = 40;
    public static final int BOARD_Y = 20;
    private static final float NEXT_BOX_H = 180;

    private static final Color GHOST_COLOR = new Color(1, 1, 1, 0.15f);
    private static final Color GRID_COLOR = new Color(1, 1, 1, 0.06f);
    private static final Color BORDER_COLOR = new Color(1, 1, 1, 0.35f);
    private static final Color BACKGROUND_COLOR = new Color(0.07f, 0.07f, 0.12f, 1f);

    private final ShapeRenderer sr;
    private final SpriteBatch batch;
    private final BitmapFont font;
    protected final Viewport worldViewport;

    private static final float PANEL_X = BOARD_X + Board.COLS * TILE + 12;
    private static final float PANEL_W = 140;
    private static final float PANEL_PAD = 10;
    private static final float PANEL_ROW_H = 52;
    private static final Color PANEL_BG = new Color(0.05f, 0.05f, 0.10f, 1f);
    private static final Color PANEL_BORDER = new Color(0.3f, 0.8f, 0.3f, 1f); // arcade green
    private static final Color PANEL_LABEL = new Color(0.3f, 0.8f, 0.3f, 1f);

    public Renderer(Viewport worldViewport) {
        this.worldViewport = worldViewport;
        sr = new ShapeRenderer();
        batch = new SpriteBatch();
        font = new BitmapFont();
        font.getData().setScale(1.2f);
    }

    public void render(Board board, Piece activePiece, Piece nextPiece,
            int score, int level, int lines,
            boolean paused, boolean gameOver) {

        Gdx.gl.glClearColor(BACKGROUND_COLOR.r, BACKGROUND_COLOR.g,
                BACKGROUND_COLOR.b, BACKGROUND_COLOR.a);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        worldViewport.apply();
        sr.setProjectionMatrix(worldViewport.getCamera().combined);
        batch.setProjectionMatrix(worldViewport.getCamera().combined);

        // 1. Shapes zeichnen (Filled)
        sr.begin(ShapeType.Filled);
        drawBoard(board);
        if (activePiece != null) {
            drawGhost(board, activePiece);
            drawPiece(activePiece, activePiece.x, activePiece.y, 1f);
        }
        drawNextPiece(nextPiece);
        drawSidePanel(true);

        // Slider zeichnen, falls pausiert
        if (paused)
            drawPauseSlider();
        sr.end();

        // 2. Grid & Border (Lines)
        sr.begin(ShapeType.Line);
        drawGrid();
        drawBorder();
        drawSidePanel(false);
        ;
        sr.end();

        // 3. Texte (Batch)
        batch.begin();
        drawUI(score, level, lines, paused, gameOver);
        batch.end();
    }

    // ── Helper Zeichnungen ──────────────────────────────────────────

    private void drawBoard(Board board) {
        for (int r = 0; r < Board.ROWS; r++) {
            for (int c = 0; c < Board.COLS; c++) {
                int cell = board.getCell(r, c);
                if (cell == 0)
                    continue;
                Block t = Block.values()[cell - 1];
                drawTile(c, r, t.color, 1f);
            }
        }
    }

    private void drawGhost(Board board, Piece piece) {
        int gy = piece.ghostY(board);
        for (int r = 0; r < piece.cells.length; r++) {
            for (int c = 0; c < piece.cells[r].length; c++) {
                if (piece.cells[r][c] == 0)
                    continue;
                int bx = piece.x + c;
                int by = gy + r;
                float px = BOARD_X + bx * TILE;
                float py = screenY(by);
                sr.setColor(GHOST_COLOR);
                sr.rect(px + 1, py + 1, TILE - 2, TILE - 2);
            }
        }
    }

    private void drawPiece(Piece piece, int px, int py, float alpha) {
        Color c = piece.type.color;
        for (int r = 0; r < piece.cells.length; r++) {
            for (int col = 0; col < piece.cells[r].length; col++) {
                if (piece.cells[r][col] == 0)
                    continue;
                drawTile(px + col, py + r, c, alpha);
            }
        }
    }

    private void drawTile(int col, int row, Color color, float alpha) {
        float px = BOARD_X + col * TILE;
        float py = screenY(row);
        sr.setColor(color.r * 0.5f, color.g * 0.5f, color.b * 0.5f, alpha);
        sr.rect(px, py, TILE, TILE);
        sr.setColor(color.r, color.g, color.b, alpha);
        sr.rect(px + 2, py + 2, TILE - 5, TILE - 5);
        sr.setColor(Math.min(color.r + 0.3f, 1f), Math.min(color.g + 0.3f, 1f), Math.min(color.b + 0.3f, 1f),
                alpha * 0.6f);
        sr.rect(px + 3, py + TILE - 8, TILE - 12, 4);
    }

    private void drawNextPiece(Piece nextPiece) {
        if (nextPiece == null)
            return;
        int pieceRows = nextPiece.cells.length;
        int pieceCols = nextPiece.cells[0].length;
        int pieceW = pieceCols * TILE;
        int pieceH = pieceRows * TILE;

        float ny = nextBoxY();
        // Center piece horizontally and vertically inside the box
        float offsetX = PANEL_X + (PANEL_W - pieceW) / 2f;
        float offsetY = ny + (NEXT_BOX_H - pieceH) / 2f;

        for (int r = 0; r < pieceRows; r++) {
            for (int c = 0; c < pieceCols; c++) {
                if (nextPiece.cells[r][c] == 0)
                    continue;
                float px = offsetX + c * TILE;
                float py = offsetY + (pieceRows - 1 - r) * TILE;
                Color col = nextPiece.type.color;

                sr.setColor(col.r * 0.5f, col.g * 0.5f, col.b * 0.5f, 1f);
                sr.rect(px, py, TILE, TILE);
                sr.setColor(col);
                sr.rect(px + 2, py + 2, TILE - 5, TILE - 5);
                sr.setColor(Math.min(col.r + 0.3f, 1f),
                        Math.min(col.g + 0.3f, 1f),
                        Math.min(col.b + 0.3f, 1f), 0.6f);
                sr.rect(px + 3, py + TILE - 8, TILE - 12, 4);
            }
        }
    }

    private void drawGrid() {
        sr.setColor(GRID_COLOR);
        for (int r = 0; r <= Board.ROWS; r++) {
            float y = BOARD_Y + r * TILE;
            sr.line(BOARD_X, y, BOARD_X + Board.COLS * TILE, y);
        }
        for (int c = 0; c <= Board.COLS; c++) {
            float x = BOARD_X + c * TILE;
            sr.line(x, BOARD_Y, x, BOARD_Y + Board.ROWS * TILE);
        }
    }

    private void drawBorder() {
        sr.setColor(BORDER_COLOR);
        sr.rect(BOARD_X - 2, BOARD_Y - 2, Board.COLS * TILE + 4, Board.ROWS * TILE + 4);
    }

    // ── UI Zeichnungen ──────────────────────────────────────────

    private void drawPauseSlider() {
        float centerX = worldViewport.getWorldWidth() / 2f;
        float centerY = worldViewport.getWorldHeight() / 2f;
        float sliderY = centerY - 40;
        float sliderX = centerX - 40;
        float sliderWidth = 200;

        Gdx.gl.glEnable(GL20.GL_BLEND);
        sr.setColor(0.4f, 0.4f, 0.4f, 1f);
        sr.rect(sliderX, sliderY - 5, sliderWidth, 10);
        sr.setColor(1f, 1f, 1f, 1f);
        sr.rect(sliderX, sliderY - 5, sliderWidth * GameScreen.musicVolume, 10);
        sr.setColor(0f, 0.8f, 1f, 1f);
        sr.circle(sliderX + sliderWidth * GameScreen.musicVolume, sliderY, 12);
    }

    private void drawUI(int score, int level, int lines, boolean paused, boolean gameOver) {
        float top = BOARD_Y + Board.ROWS * TILE;
        float x = BOARD_X + Board.COLS * TILE + 20;
        float centerX = worldViewport.getWorldWidth() / 2f;
        float centerY = worldViewport.getWorldHeight() / 2f;

        float tx = PANEL_X + PANEL_PAD;
        float labelOffset = 20;

        String[] labels = { "SCORE", "LEVEL", "LINES" };
        int[] values = { score, level, lines };

        for (int i = 0; i < labels.length; i++) {
            float py = top - 14 - i * (PANEL_ROW_H + 7);
            font.setColor(PANEL_LABEL);
            font.draw(batch, labels[i], tx, py);
            font.setColor(Color.WHITE);
            font.draw(batch, String.valueOf(values[i]), tx, py - labelOffset);
        }

        // NEXT label
        float ny = nextBoxY();
        font.setColor(PANEL_LABEL);
        font.draw(batch, "NEXT", tx, ny + NEXT_BOX_H-7);

        if (paused) {
            GlyphLayout layoutPaused = new GlyphLayout(font, "PAUSED");
            font.draw(batch, "PAUSED", centerX - layoutPaused.width / 2f, centerY + 80);
            font.draw(batch, "Press ESC to continue", centerX - 100, centerY + 40);
            font.draw(batch, "Music Volume:", centerX - 100, centerY);
            font.draw(batch, Math.round(GameScreen.musicVolume * 100) + "%", centerX - 100, centerY - 80);
        }
    }

    private float screenY(int row) {
        return BOARD_Y + (Board.ROWS - 1 - row) * TILE;
    }

    private void drawSidePanel(boolean filled) {
        float top = BOARD_Y + Board.ROWS * TILE;
        String[] labels = { "SCORE", "LEVEL", "LINES" };

        for (int i = 0; i < labels.length; i++) {
            float py = top - 7 - i * (PANEL_ROW_H + 6);
            if (filled) {
                sr.setColor(PANEL_BG);
                sr.rect(PANEL_X, py - PANEL_ROW_H, PANEL_W, PANEL_ROW_H);
                sr.setColor(PANEL_BORDER);
                sr.rect(PANEL_X, py - 2, PANEL_W, 2);
            } else {
                sr.setColor(PANEL_BORDER);
                sr.rect(PANEL_X - 1, py - PANEL_ROW_H - 1, PANEL_W + 2, PANEL_ROW_H + 2);
            }
        }

        // Next piece box — outline only, no fill
        float ny = nextBoxY();
        if (!filled) {
            sr.setColor(PANEL_BORDER);
            sr.rect(PANEL_X - 1, ny - 1, PANEL_W + 2, NEXT_BOX_H + 2);
        }
    }

    private float nextBoxY() {
        float top = BOARD_Y + Board.ROWS * TILE;
        return top - 10 - 3 * (PANEL_ROW_H + 6) - 30 - NEXT_BOX_H;
    }

    public void dispose() {
        sr.dispose();
        batch.dispose();
        font.dispose();
    }
}
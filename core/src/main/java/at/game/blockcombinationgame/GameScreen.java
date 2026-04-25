package at.game.blockcombinationgame;


import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

import java.util.Random;
import java.util.Set;

public class GameScreen implements Screen {

    // Gravity: seconds per one-row drop (decreases with level)
    private static final float BASE_DROP_INTERVAL = 0.8f;
    private static final float LOCK_DELAY = 0.3f; // seconds before locking after landing

    private final Main game;
    private final Board board;
    private final Renderer renderer;
    private final InputHandler input;
    private final Random rng = new Random();

    private final Block[] piecePool;

    private Piece activePiece;
    private Piece nextPiece;

    public static final int V_WIDTH = 640;
    public static final int V_HEIGHT = 720;
    private final Viewport viewport;
    private final JDBC db;

    private float dropTimer = 0f;
    private float lockTimer = 0f;
    private boolean onGround = false;

    private int score;
    private int level = 1;
    private int lines = 0;

    private boolean paused = false;
    private boolean gameOver = false;

    public static float musicVolume = 0.2f;

    private final Music backgroundmusic =Gdx.audio.newMusic(Gdx.files.internal("backgroundmusic.mp3"));

    // Score table: 1→100, 2→300, 3→500, 4→800 (×level)
    private static final int[] LINE_SCORES = { 0, 100, 300, 500, 800 };

    public GameScreen(Main game, Set<Block> enabledPieces) {
        this.game = game;
        this.piecePool = enabledPieces.toArray(new Block[0]);
        viewport = new FitViewport(V_WIDTH, V_HEIGHT);
        board = new Board();
        renderer = new Renderer(viewport);
        input = new InputHandler(this);

        this.db = new JDBC();
        this.score = 0;

        backgroundmusic.setLooping(true);
        backgroundmusic.setVolume(musicVolume);
        backgroundmusic.play();

        nextPiece = randomPiece();
        spawnNext();
    }

    @Override
    public void render(float delta) {
        if (!paused && !gameOver) {
            input.update(delta);
            update(delta);
        }
        viewport.apply();
        renderer.render(board, activePiece, nextPiece,
                score, level, lines, paused, gameOver);
    }

    // ── Game logic ────────────────────────────────────────────────────────────

    private void update(float delta) {
        dropTimer += delta;
        float interval = dropInterval();

    while (dropTimer >= interval) {
        dropTimer -= interval;
        if (!activePiece.moveDown(board)) {
            onGround = true;
            break;
        }
    }

        if (onGround) {
            lockTimer += delta;
            if (lockTimer >= LOCK_DELAY) {
                lockPiece();
            }
        }
    }

    private void lockPiece() {
        board.lock(activePiece);
        int cleared = board.clearLines();
        if (cleared > 0) {
            int points = LINE_SCORES[cleared] * level;
            lines += cleared;
            score +=points;
            level = lines / 10 + 1;
        }
        
        
        spawnNext();
        onGround = false;
        lockTimer = 0f;
    }

    private void spawnNext() {
        activePiece = nextPiece;
        nextPiece = randomPiece();
        if (board.collides(activePiece.cells, activePiece.x, activePiece.y)) {
            gameOver = true;
            backgroundmusic.stop();
            game.setScreen(new GameOverScreen(game, db, score , level, lines));
        }
    }

    private Piece randomPiece() {
        return new Piece(piecePool[rng.nextInt(piecePool.length)]);
    }

    // ── Actions called by InputHandler ────────────────────────────────────────

    public void moveLeft() {
        if (gameOver || paused)
            return;
        if (activePiece.moveLeft(board))
            resetLockOnMove();
    }

    public void moveRight() {
        if (gameOver || paused)
            return;
        if (activePiece.moveRight(board))
            resetLockOnMove();
    }

    public void softDrop() {
        if (gameOver || paused)
            return;
        if (activePiece.moveDown(board)) {
            dropTimer = 0f;
            score+=1;
        }
    }

    public void hardDrop() {
        if (gameOver || paused)
            return;
        int startY = activePiece.y;
        activePiece.hardDrop(board);
        score = score + (activePiece.y - startY) * 2;
        lockPiece();
        onGround = false;
        lockTimer = 0f;
    }

    public void rotateClockwise() {
        if (gameOver || paused)
            return;
        activePiece.rotateClockwise(board);
        resetLockOnMove();
    }

    public void rotateCounterClockwise() {
        if (gameOver || paused)
            return;
        activePiece.rotateCounterClockwise(board);
        resetLockOnMove();
    }

    public void togglePause() {
        if (!gameOver)
            paused = !paused;
    }

    public void restart() {
        backgroundmusic.stop();
        game.setScreen(new StartScreen(game, game.db));
        dispose();
    }

    /** Resets lock delay when player moves/rotates a grounded piece. */
    private void resetLockOnMove() {
        if (onGround)
            lockTimer = 0f;
    }

    // ── Screen lifecycle ──────────────────────────────────────────────────────

    @Override
    public void show() {
        Gdx.input.setInputProcessor(input);
    }

    @Override
    public void resize(int w, int h) {
        viewport.update(w, h, true);
    }

    @Override
    public void pause() {
        paused = true;
    }

    @Override
    public void resume() {
    }

    @Override
    public void hide() {
    }

    @Override
    public void dispose() {
        renderer.dispose();
        backgroundmusic.dispose();
    }

    public final Main getGame(){
        return game;
    }

    public void updateVolume(float volume) {
    GameScreen.musicVolume = Math.max(0, Math.min(1, volume));
    backgroundmusic.setVolume(GameScreen.musicVolume);
}

private float dropInterval(){
     return Math.max(0.05f, BASE_DROP_INTERVAL - (level - 1) * 0.07f);

}

public boolean isPaused(){
    return paused;
}

public Viewport getViewport(){
    return viewport;
}
}

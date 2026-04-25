package at.game.blockcombinationgame;


public class Piece {

    public Block type;
    public int[][] cells;
    public int x, y;

    public Piece(Block type) {
        this.type = type;
        this.cells = copyMatrix(type.shape);
        this.x = Board.COLS / 2 - cells[0].length / 2;
        this.y = 0;
    }

    /** Try to rotate clockwise; reverts if it collides or kicks fail. */
    public void rotateClockwise(Board board) {
        int[][] rotated = rotateMatrix(cells);
        // Wall kick offsets to try: (0,0), (-1,0), (1,0), (-2,0), (2,0)
        int[] hKicks = {0, -1, 1, -2, 2};
        int[] vKicks = {0, -1};
        for (int dy : vKicks) {
        for (int dx : hKicks) {
            if (!board.collides(rotated, x + dx, y + dy)) {
                cells = rotated;
                x += dx;
                y += dy;
                return;
            }
        }
    }
    }

    public void rotateCounterClockwise(Board board) {
        // 3 clockwise rotations = 1 counter-clockwise
        int[][] once  = rotateMatrix(cells);
        int[][] twice = rotateMatrix(once);
        int[][] thrice = rotateMatrix(twice);

        int[] hKicks = {0, -1, 1, -2, 2};
        int[] vKicks = {0, -1};

        for (int dy : vKicks) {
            for (int dx : hKicks) {
            if (!board.collides(thrice, x + dx, y+dy)) {
                cells = thrice;
                x += dx;
                y += dy;
                return;
            }
        }
    }
}

    public boolean moveLeft(Board board) {
        if (!board.collides(cells, x - 1, y)) { x--; return true; }
        return false;
    }

    public boolean moveRight(Board board) {
        if (!board.collides(cells, x + 1, y)) { x++; return true; }
        return false;
    }

    public boolean moveDown(Board board) {
        if (!board.collides(cells, x, y + 1)) { y++; return true; }
        return false;
    }

    /** Drop the piece as far as it can go instantly. */
    public void hardDrop(Board board) {
        while (!board.collides(cells, x, y + 1)) y++;
    }

    /** Y position of ghost piece (preview of where piece will land). */
    public int ghostY(Board board) {
        int gy = y;
        while (!board.collides(cells, x, gy + 1)) gy++;
        return gy;
    }

    private static int[][] rotateMatrix(int[][] m) {
        int rows = m.length, cols = m[0].length;
        int[][] r = new int[cols][rows];
        for (int i = 0; i < rows; i++)
            for (int j = 0; j < cols; j++)
                r[j][rows - 1 - i] = m[i][j];
        return r;
    }

    private static int[][] copyMatrix(int[][] m) {
        int[][] copy = new int[m.length][];
        for (int i = 0; i < m.length; i++) copy[i] = m[i].clone();
        return copy;
    }
}

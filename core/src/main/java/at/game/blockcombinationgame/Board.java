package at.game.blockcombinationgame;


public class Board {

    public static final int ROWS = 20;
    public static final int COLS = 10;

    // 0 = empty; stores Tetromino ordinal+1 so we know the color after locking
    private final int[][] grid = new int[ROWS][COLS];

    public int getCell(int row, int col) {
        return grid[row][col];
    }

    /** Returns true if the shape at (px, py) is out of bounds or overlaps a filled cell. */
    public boolean collides(int[][] shape, int px, int py) {
        for (int r = 0; r < shape.length; r++) {
            for (int c = 0; c < shape[r].length; c++) {
                if (shape[r][c] == 0) continue;
                int bx = px + c;
                int by = py + r;
                if (bx < 0 || bx >= COLS) return true;
                if (by >= ROWS)            return true;
                if (by >= 0 && grid[by][bx] != 0) return true;
            }
        }
        return false;
    }

    /** Bake the piece into the grid. */
    public void lock(Piece piece) {
        int colorId = piece.type.ordinal() + 1;
        for (int r = 0; r < piece.cells.length; r++) {
            for (int c = 0; c < piece.cells[r].length; c++) {
                if (piece.cells[r][c] == 0) continue;
                int bx = piece.x + c;
                int by = piece.y + r;
                if (by >= 0 && by < ROWS && bx >= 0 && bx < COLS)
                    grid[by][bx] = colorId;
            }
        }
    }

    /**
     * Clears completed rows and shifts everything down.
     * @return number of lines cleared
     */
    public int clearLines() {
        int cleared = 0;
        for (int r = ROWS - 1; r >= 0; r--) {
            if (isRowFull(r)) {
                removeRow(r);
                r++;   // re-check same index after shift
                cleared++;
            }
        }
        return cleared;
    }

    /** True if every cell in this row is filled. */
    public boolean isRowFull(int row) {
        for (int c = 0; c < COLS; c++)
            if (grid[row][c] == 0) return false;
        return true;
    }

    /** Returns true if any cell in row 0 is filled (top-out = game over). */
    public boolean isTopOut() {
        for (int c = 0; c < COLS; c++)
            if (grid[0][c] != 0) return true;
        return false;
    }

    public void clear() {
        for (int r = 0; r < ROWS; r++)
            for (int c = 0; c < COLS; c++)
                grid[r][c] = 0;
    }

    private void removeRow(int row) {
        // Shift all rows above down by one
        for (int r = row; r > 0; r--)
            System.arraycopy(grid[r - 1], 0, grid[r], 0, COLS);
        // Clear the top row
        for (int c = 0; c < COLS; c++) grid[0][c] = 0;
    }
}
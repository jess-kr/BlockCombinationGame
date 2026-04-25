package at.game.blockcombinationgame;

import com.badlogic.gdx.graphics.Color;

public enum Block {
    I(new int[][]{
        {1},
        {1},
        {1},
        {1}
    }, new Color(0f, 0.8f, 0.9f, 1f)),

    O(new int[][]{
        {1, 1},
        {1, 1}
    }, new Color(0.95f, 0.85f, 0f, 1f)),

    T(new int[][]{
        {1, 1, 1},
        {0, 1, 0}
    }, new Color(0.6f, 0f, 0.9f, 1f)),

    S(new int[][]{
        {0, 1, 1},
        {1, 1, 0}
    }, new Color(0.1f, 0.85f, 0.1f, 1f)),

    Z(new int[][]{
        {1, 1, 0},
        {0, 1, 1}
    }, new Color(0.9f, 0.1f, 0.1f, 1f)),


    L(new int[][]{
        {1, 0, 0},
        {1, 0, 0},
        {1, 1, 0}
    }, new Color(0.95f, 0.5f, 0f, 1f)),

    J(new int[][]{
        {0, 1, 0},
        {0, 1, 0},
        {1, 1, 0}
    }, new Color(0.1f, 0.3f, 0.9f, 1f));

    public final int[][] shape;
    public final Color color;

    Block(int[][] shape, Color color) {
        this.shape = shape;
        this.color = color;
    }
}
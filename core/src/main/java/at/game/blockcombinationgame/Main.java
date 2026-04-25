package at.game.blockcombinationgame;


import com.badlogic.gdx.Game;

public class Main extends Game {

    public JDBC db;

    @Override
    public void create() {
        db = new JDBC();
        setScreen(new StartScreen(this, db));
    }

    @Override
    public void dispose() {
        super.dispose();
        db.close();
    }
}
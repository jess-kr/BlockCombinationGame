package at.game.blockcombinationgame;



import java.time.LocalDateTime;

public class Player {
    private String name;
    private String lastPlayed;
    private LocalDateTime now;

    public Player(String name) {
        now = LocalDateTime.now();
        this.lastPlayed = now.toString();
        this.name = name;
    }


    public String getName(){
        return this.name;
    }


}

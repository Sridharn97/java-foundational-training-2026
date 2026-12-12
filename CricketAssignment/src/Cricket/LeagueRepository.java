package Cricket;

import java.util.Arrays;
import java.util.List;

public class LeagueRepository { // Data store

    Team t1 = new Team(1, "Mumbai Strikers");
    Team t2 = new Team(2, "Chennai Kings");
    Team t3 = new Team(3, "Bengaluru Blasters");
    Team t4 = new Team(4, "Delhi Dynamos");

    Player p1 = new Player(1, "Rohan", 420, t1);
    Player p2 = new Player(2, "Aman", 310, t1);
    Player p3 = new Player(3, "Vikram", 530, t2);
    Player p4 = new Player(4, "Sanjay", 290, t2);
    Player p5 = new Player(5, "Farhan", 610, t3);
    Player p6 = new Player(6, "Dev", 180, t3);
    Player p7 = new Player(7, "Nikhil", 240, t1);

    public List<Team> getAllTeams() {
        return Arrays.asList(t1, t2, t3, t4);
    }

    public List<Player> getAllPlayers() {
        return Arrays.asList(p1, p2, p3, p4, p5, p6, p7);
    }

}
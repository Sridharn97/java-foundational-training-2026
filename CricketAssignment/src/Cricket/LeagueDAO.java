package Cricket;

import java.util.List;
import java.util.Map;

public interface LeagueDAO {
    List<Player> getPlayersByTeam(List<Player> pList, long teamId);
    Map<Long, List<Player>> groupPlayersByTeam(List<Team> tList, List<Player> pList);
    Map<String, Integer> totalRunsByTeam(List<Team> tList, List<Player> pList);
    Player getTopScorer(List<Player> pList);
    String getWinningTeam(Map<String, Integer> totals);
}

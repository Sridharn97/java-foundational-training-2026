package Cricket;


import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class LeagueDaoImpl implements LeagueDAO {

    @Override
    public List<Player> getPlayersByTeam(List<Player> pList, long teamId) {
        return pList.stream()
                .filter(p -> p.getTeam() != null && p.getTeam().getId() == teamId)
                .toList();
    }

    @Override
    public Map<Long, List<Player>> groupPlayersByTeam(List<Team> tList, List<Player> pList) {
        Map<Long, List<Player>> grouped = new LinkedHashMap<>();
        for (Team team : tList) {
            grouped.put(team.getId(), getPlayersByTeam(pList, team.getId()));
        }
        return grouped;
    }

    @Override
    public Map<String, Integer> totalRunsByTeam(List<Team> tList, List<Player> pList) {
        Map<String, Integer> totals = new LinkedHashMap<>();
        for (Team team : tList) {
            int sum = pList.stream()
                    .filter(p -> p.getTeam() != null && p.getTeam().getId() == team.getId())
                    .mapToInt(Player::getRuns)
                    .sum();
            totals.put(team.getName(), sum);
        }
        return totals;
    }

    @Override
    public Player getTopScorer(List<Player> pList) {
        return pList.stream()
                .max(Comparator.comparingInt(Player::getRuns))
                .orElse(null);
    }

    @Override
    public String getWinningTeam(Map<String, Integer> totals) {
        return totals.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("No teams found");
    }
}

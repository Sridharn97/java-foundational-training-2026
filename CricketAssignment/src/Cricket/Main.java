package Cricket;


import java.util.List;
import java.util.Map;

public class Main {
    public static void main(String[] args) {
        LeagueRepository repo = new LeagueRepository();
        LeagueDAO dao = new LeagueDaoImpl();

        List<Team> teams = repo.getAllTeams();
        List<Player> players = repo.getAllPlayers();

        IO.println("1. Players by Team ID");
        Map<Long, List<Player>> teamPlayersMap = dao.groupPlayersByTeam(teams, players);
        for (Long teamId : teamPlayersMap.keySet()) {
            IO.println("Team ID " + teamId + ": " + teamPlayersMap.get(teamId));
        }


        IO.println("\n2. Total Runs by Team");
        Map<String, Integer> totalRunsMap = dao.totalRunsByTeam(teams, players);
        totalRunsMap.forEach((teamName, runs) -> IO.println(teamName + " -> " + runs + " runs"));

        IO.println("\n3. League Top Scorer ");
        Player topScorer = dao.getTopScorer(players);
        IO.println(topScorer != null ? topScorer : "No players available");


        IO.println("\n4. Winning Team");
        String winningTeam = dao.getWinningTeam(totalRunsMap);
        IO.println(winningTeam + " (" + totalRunsMap.get(winningTeam) + " runs)");


        IO.println("\n5. Teams with No Players");
        teams.stream()
                .filter(t -> teamPlayersMap.getOrDefault(t.getId(), List.of()).isEmpty())
                .forEach(t -> IO.println(t.getName()));

        IO.println("\n6. Bonus: Top Scorer of Each Team");
        for (Team team : teams) {
            Player teamTop = dao.getTopScorer(teamPlayersMap.get(team.getId()));
            String result = (teamTop != null)
                    ? teamTop.getName() + " (" + teamTop.getRuns() + " runs)"
                    : "No players";
            IO.println(team.getName() + ": " + result);
        }
    }
}

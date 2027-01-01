package Ispitni.vtorKolokvium.Vezbi.Exercise29;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * Partial exam II 2016/2017
 */
public class FootballTableTest {
    public static void main(String[] args) throws IOException {
        FootballTable table = new FootballTable();
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
        reader.lines()
                .map(line -> line.split(";"))
                .forEach(parts -> table.addGame(parts[0], parts[1],
                        Integer.parseInt(parts[2]),
                        Integer.parseInt(parts[3])));
        reader.close();
        System.out.println("=== TABLE ===");
        System.out.printf("%-19s%5s%5s%5s%5s%5s\n", "Team", "P", "W", "D", "L", "PTS");
        table.printTable();
    }
}

// Your code here

class Team {
    private final String name;
    private int wins;
    private int draws;
    private int losses;
    private int goalDifference;

    public Team(String name) {
        this.name = name;
    }

    public void addResult(int scored, int conceded) {
        goalDifference += scored - conceded;
        if (scored > conceded) {
            wins++;
        } else if (scored == conceded) {
            draws++;
        } else {
            losses++;
        }
    }

    public String getName() {
        return name;
    }

    public int getGoalDifference() {
        return goalDifference;
    }

    public int getPoints() {
        return wins * 3 + draws;
    }

    @Override
    public String toString() {
        return String.format("%-15s%5d%5d%5d%5d%5d",
                name, wins + draws + losses, wins, draws, losses, getPoints());
    }
}

class FootballTable {
    private static final Comparator<Team> TABLE_ORDER =
            Comparator.comparingInt(Team::getPoints)
                    .thenComparingInt(Team::getGoalDifference)
                    .reversed()
                    .thenComparing(Team::getName);

    private final Map<String, Team> teams = new HashMap<>();

    public void addGame(String homeTeam, String awayTeam, int homeGoals, int awayGoals) {
        teams.computeIfAbsent(homeTeam, Team::new).addResult(homeGoals, awayGoals);
        teams.computeIfAbsent(awayTeam, Team::new).addResult(awayGoals, homeGoals);
    }

    public void printTable() {
        List<Team> sorted = teams.values().stream()
                .sorted(TABLE_ORDER)
                .collect(Collectors.toList());
        IntStream.range(0, sorted.size())
                .mapToObj(i -> String.format("%2d. %s", i + 1, sorted.get(i)))
                .forEach(System.out::println);
    }
}
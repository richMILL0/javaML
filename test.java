import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;
import java.util.*;
import java.util.stream.*;
import java.nio.file.*;
import java.io.IOException;

record Player(String name, Integer rank) {}
record Match(Player firstPlayer, Player secondPlayer) {}
record Result(String predict, String real) {
    @Override 
    public String toString() {
        return predict() + " | " + real();
    }
}
record PredictPlayer(String name, Double rate) {}
record PredictOnGame(PredictPlayer player1, PredictPlayer player2) {}
record MarketProbabilities(Double pMarketPlayerA, Double pMarketPlayerB) {}

class Terminal {

    static List<Integer> ranks = new ArrayList<>(List.of(10, 30, 50));
    public static void main() throws IOException {
        Path path = Paths.get("atp_matches_2024_drop_dup.csv");
        Pattern reg = Pattern.compile("[A-Za-z]");
        int[] counts = new int[2];
        double[] p = new double[]{0, 0};
        
        try(Stream<String> stream = Files.lines(path, StandardCharsets.UTF_8)) {
            stream
            .filter(str -> !str.startsWith("match_id"))
            .forEach(str -> {
                String[] parameters = str.split(",");
                if (parameters.length < 5) {
                    return;
                }

                for (String v : parameters) {
                    if(v == null || v.length() == 0) {
                        return;
                    }
                }

                if (reg.matcher(parameters[2]).find() || 
                    Double.parseDouble(parameters[3]) <= 0.0 || 
                    Objects.equals(Double.parseDouble(parameters[3]), Double.parseDouble(parameters[4]))
                ) {
                    return;
                }

                int winner_rank = (int)Double.parseDouble(parameters[3]);
                int loser_rank = (int)Double.parseDouble(parameters[4]);

                int gap = Math.abs(winner_rank - loser_rank);
                if (gap < 16) {
                    counts[0]++;
                } else {
                    counts[1]++;
                }

                p[0] += (Double.parseDouble(parameters[7]) - Double.parseDouble(parameters[8])) * (Double.parseDouble(parameters[7]) - Double.parseDouble(parameters[8]));
                p[1] += (Double.parseDouble(parameters[7]) - Double.parseDouble(parameters[9])) * (Double.parseDouble(parameters[7]) - Double.parseDouble(parameters[9]));                
            });
        }
    
        int total_number = counts[0] + counts[1];

        System.out.println("closest=" + counts[0] + " farthest=" + counts[1]);
        System.out.println("Без учета gap=" + p[0] / total_number + ", с учетом gap=" + p[1] / total_number);

        System.out.println(favoriteTier(10, 50));
        System.out.println(favoriteTier(11, 50));
        System.out.println(favoriteTier(30, 50));
        System.out.println(favoriteTier(31, 50));
        System.out.println(favoriteTier(50, 10));

        System.out.println("pMarketPlayerA=" + calculateMarketProbabilities(1.503, 2.750).pMarketPlayerA() +
                           "pMarketPlayerB=" + calculateMarketProbabilities(1.503, 2.750).pMarketPlayerB());

        System.out.println("pMarketPlayerA=" + calculateMarketProbabilities(1.9, 1.9).pMarketPlayerA() +
                           "pMarketPlayerB=" + calculateMarketProbabilities(1.9, 1.9).pMarketPlayerB());
    }

    protected static int tierForRank(int rank) {
        int i = 0;
        while (ranks.get(i) < rank) {
            i++;
        }
        return i + 1;
    }

    public static int favoriteTier(int rankA, int rankB) {
        return tierForRank(rankA) < tierForRank(rankB) ? tierForRank(rankA) : tierForRank(rankB);
    }

    public PredictOnGame assignOdds(Player playerA, Player playerB, PredictPlayer predPlayer1, PredictPlayer predPlayer2) {
        if (!playerA.name().equals(predPlayer1.name()) && !playerA.name().equals(predPlayer2.name())) {
            throw new IllegalArgumentException("Неверно переданы данные игроков");
        }

        if (!playerB.name().equals(predPlayer1.name()) && !playerB.name().equals(predPlayer2.name())) {
            throw new IllegalArgumentException("Неверно переданы данные игроков");
        }

        if (playerA.name().equals(predPlayer1.name())) {
            return new PredictOnGame(predPlayer1, predPlayer2);
        } else {
            return new PredictOnGame(predPlayer2, predPlayer1);
        }
    }

    public static MarketProbabilities calculateMarketProbabilities(Double ratePlayerA, Double ratePlayerB) {
        if (ratePlayerA == null || ratePlayerB == null || !Double.isFinite(ratePlayerA) || !Double.isFinite(ratePlayerB)) {
            throw new IllegalArgumentException("Некорректный коэф");
        }

        if (ratePlayerA <= 1 || ratePlayerB <= 1) {
            throw new IllegalArgumentException("Коэф должен быть > 1");
        }

        Double sum = 1 / ratePlayerA + 1 / ratePlayerB;
        Double pMarketPlayerA = (1 / ratePlayerA) / sum;
        Double pMarketPlayerB = (1 / ratePlayerB) / sum;
        return new MarketProbabilities(pMarketPlayerA, pMarketPlayerB);
    }
}

class WinPredictor {
    public static String predict(
        Player firstPlayer, 
        Player secondPlayer
    ) {
        if (firstPlayer.name() == null || secondPlayer.name() == null) {
            return "UNCORRECT DATA";
        }

        if (firstPlayer.rank() == null || secondPlayer.rank() == null) {
            return "SKIP";
        }

        if (firstPlayer.name().equals(secondPlayer.name())) {
            return "UNCORRECT DATA";
        }

        if (firstPlayer.rank().equals(secondPlayer.rank())) {
            return "SKIP";
        }

        if (firstPlayer.rank() > secondPlayer.rank()) {
            return secondPlayer.name();
        } else {
            return firstPlayer.name();
        }
    }
}
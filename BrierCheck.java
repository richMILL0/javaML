import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.stream.*;

public class BrierCheck {
    public static void main(String[] args) {
        Path path = Paths.get(args[0]);
        double[] charact = new double[2];
        int[] matches = new int[1];

        try(Stream<String> stream = Files.lines(path, StandardCharsets.UTF_8)) {
            stream.filter(str -> !str.startsWith("fav_won"))
                .forEach(str -> {
                    String[] parameters = str.split(",");
                    if (parameters.length < 3) {
                        return;
                    }

                    for (String data : parameters) {
                        if (data.equals("")) {
                            return;
                        }
                    }

                    double prierBaseline = Math.abs(Double.parseDouble(parameters[0]) - Double.parseDouble(parameters[1]));
                    double brierGap = Math.abs(Double.parseDouble(parameters[0]) - Double.parseDouble(parameters[2]));
                    charact[0] += prierBaseline * prierBaseline;
                    charact[1] += brierGap * brierGap;
                    matches[0]++;
                });
        } catch (IOException e) {
            System.err.println("Ошибка чтения файла " + path.toAbsolutePath());
            System.err.println(e);
            return;
        }
        
        System.out.println("Brier_gap=" + (charact[0] / matches[0]) 
                         + "\nBrier_tier=" + (charact[1] / matches[0]) 
                         + "\nn="+ matches[0]);
    }
}

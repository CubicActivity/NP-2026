package Ispitni.vtorKolokvium.Vezbi.Exercise20;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.util.Arrays;
import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * I partial exam 2016
 */
public class DailyTemperatureTest {
    public static void main(String[] args) {
        DailyTemperatures dailyTemperatures = new DailyTemperatures();
        dailyTemperatures.readTemperatures(System.in);
        System.out.println("=== Daily temperatures in Celsius (C) ===");
        dailyTemperatures.writeDailyStats(System.out, 'C');
        System.out.println("=== Daily temperatures in Fahrenheit (F) ===");
        dailyTemperatures.writeDailyStats(System.out, 'F');
    }
}

// Vashiot kod ovde

class Temperature {
    private final double value;
    private final char scale;

    public Temperature(String token) {
        int last = token.length() - 1;
        value = Double.parseDouble(token.substring(0, last));
        scale = token.charAt(last);
    }

    public double in(char targetScale) {
        if (scale == targetScale) {
            return value;
        }
        return targetScale == 'F' ? value * 9 / 5 + 32 : (value - 32) * 5 / 9;
    }
}

class DailyTemperatures {
    private Map<Integer, List<Temperature>> temperaturesByDay;

    public DailyTemperatures() {
        temperaturesByDay = new TreeMap<>();
    }

    public void readTemperatures(InputStream inputStream) {
        temperaturesByDay = new BufferedReader(new InputStreamReader(inputStream)).lines()
                .map(String::trim)
                .filter(line -> !line.isEmpty())
                .map(line -> line.split("\\s+"))
                .collect(Collectors.groupingBy(
                        parts -> Integer.parseInt(parts[0]),
                        TreeMap::new,
                        Collectors.flatMapping(
                                parts -> Arrays.stream(parts).skip(1).map(Temperature::new),
                                Collectors.toList())));
    }

    public void writeDailyStats(OutputStream outputStream, char scale) {
        PrintWriter writer = new PrintWriter(outputStream);
        temperaturesByDay.forEach((day, temperatures) -> writer.println(formatStats(day, temperatures, scale)));
        writer.flush();
    }

    private static String formatStats(int day, List<Temperature> temperatures, char scale) {
        DoubleSummaryStatistics stats = temperatures.stream()
                .mapToDouble(temperature -> temperature.in(scale))
                .summaryStatistics();
        return String.format("%3d: Count: %3d Min: %6.2f%c Max: %6.2f%c Avg: %6.2f%c",
                day, stats.getCount(), stats.getMin(), scale, stats.getMax(), scale, stats.getAverage(), scale);
    }
}
//import java.text.DateFormat;
//import java.text.ParseException;
//import java.text.SimpleDateFormat;
//import java.time.LocalDateTime;
//import java.time.format.DateTimeFormatter;
//import java.time.temporal.ChronoUnit;
//import java.util.*;
//import java.util.stream.Collectors;
//
//class WeatherInfo implements Comparable<WeatherInfo> {
//    float temperature;
//    float wind;
//    float humidity;
//    float visibility;
//    LocalDateTime date;
//
//    public WeatherInfo(float temperature, float wind, float humidity, float visibility, LocalDateTime date) {
//        this.temperature = temperature;
//        this.wind = wind;
//        this.humidity = humidity;
//        this.visibility = visibility;
//        this.date = date;
//    }
//
//    @Override
//    public int compareTo(WeatherInfo other) {
//        long span = Math.abs(other.date.until(date, ChronoUnit.SECONDS));
//        if (span < 150) {
//            return 0; // TreeSet treats elements as duplicates if compareTo returns 0 (< 2.5 minutes)
//        } else {
//            return date.compareTo(other.date);
//        }
//    }
//
//    @Override
//    public String toString() {
//        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("EEE MMM dd HH:mm:ss 'GMT' yyyy", Locale.ENGLISH);
//        return String.format(Locale.US, "%.1f %.1f km/h %.1f%% %.1f km %s", temperature, wind, humidity, visibility, date.format(formatter));
//    }
//}
//
//class WeatherStation {
//    TreeSet<WeatherInfo> measurements;
//    int days;
//
//    WeatherStation(int days) {
//        this.days = days;
//        this.measurements = new TreeSet<>();
//    }
//
//    // Supports the typo in the test runner's method call
//    public void addMeasurment(float temperature, float wind, float humidity, float visibility, LocalDateTime date) {
//        addMeasurement(temperature, wind, humidity, visibility, date);
//    }
//
//    // Standard spelling method
//    public void addMeasurement(float temperature, float wind, float humidity, float visibility, LocalDateTime date) {
//        WeatherInfo m = new WeatherInfo(temperature, wind, humidity, visibility, date);
//
//        // If it's within 150 seconds of an existing entry, TreeSet.add returns false and ignores it
//        if (!measurements.add(m)) {
//            return;
//        }
//
//        // Remove measurements older than `days` days relative to the new measurement
//        measurements.removeIf(measurement -> date.minusDays(days).isAfter(measurement.date));
//    }
//
//    public int total() {
//        return measurements.size();
//    }
//
//    public void status(LocalDateTime from, LocalDateTime to) {
//        List<WeatherInfo> filtered = measurements.stream()
//                .filter(measurement -> !measurement.date.isBefore(from) && !measurement.date.isAfter(to))
//                .collect(Collectors.toList());
//
//        if (filtered.isEmpty()) {
//            throw new RuntimeException();
//        }
//
//        double averageTemperature = filtered.stream()
//                .mapToDouble(measurement -> measurement.temperature)
//                .average()
//                .orElse(0);
//
//        filtered.forEach(System.out::println);
//        System.out.printf(Locale.US, "Average temperature: %.2f\n", averageTemperature);
//    }
//}
//
//public class WeatherStationTest {
//    public static void main(String[] args) throws ParseException {
//        Scanner scanner = new Scanner(System.in);
//        DateFormat df = new SimpleDateFormat("dd.MM.yyyy HH:mm:ss");
//        int n = scanner.nextInt();
//        scanner.nextLine();
//        WeatherStation ws = new WeatherStation(n);
//        while (true) {
//            String line = scanner.nextLine();
//            if (line.equals("=====")) {
//                break;
//            }
//            String[] parts = line.split(" ");
//            float temp = Float.parseFloat(parts[0]);
//            float wind = Float.parseFloat(parts[1]);
//            float hum = Float.parseFloat(parts[2]);
//            float vis = Float.parseFloat(parts[3]);
//            line = scanner.nextLine();
//            LocalDateTime date = LocalDateTime.parse(line, DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss"));
//            ws.addMeasurment(temp, wind, hum, vis, date);
//        }
//        String line = scanner.nextLine();
//        LocalDateTime from = LocalDateTime.parse(line, DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss"));
//        line = scanner.nextLine();
//        LocalDateTime to = LocalDateTime.parse(line, DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss"));
//        scanner.close();
//        System.out.println(ws.total());
//        try {
//            ws.status(from, to);
//        } catch (RuntimeException e) {
//            System.out.println(e);
//        }
//    }
//}
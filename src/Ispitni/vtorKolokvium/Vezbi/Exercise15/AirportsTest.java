package Ispitni.vtorKolokvium.Vezbi.Exercise15;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

class Flight {
    private static final int MINUTES_IN_DAY = 24 * 60;

    private final String from;
    private final String to;
    private final int time;
    private final int duration;

    public Flight(String from, String to, int time, int duration) {
        this.from = from;
        this.to = to;
        this.time = time;
        this.duration = duration;
    }

    public String getFrom() {
        return from;
    }

    public String getTo() {
        return to;
    }

    public int getTime() {
        return time;
    }

    public int getDuration() {
        return duration;
    }

    private static String formatTime(int minutes) {
        return String.format("%02d:%02d", minutes / 60, minutes % 60);
    }

    @Override
    public String toString() {
        int end = time + duration;
        int days = end / MINUTES_IN_DAY;
        return String.format("%s-%s %s-%s%s %dh%02dm",
                from, to, formatTime(time), formatTime(end % MINUTES_IN_DAY),
                days > 0 ? " +" + days + "d" : "",
                duration / 60, duration % 60);
    }
}

class Airport {
    private static final Comparator<Flight> BY_TIME =
            Comparator.comparingInt(Flight::getTime)
                    .thenComparing(Flight::getFrom)
                    .thenComparingInt(Flight::getDuration);
    private static final Comparator<Flight> BY_DESTINATION =
            Comparator.comparing(Flight::getTo).thenComparing(BY_TIME);

    private final String name;
    private final String country;
    private final String code;
    private final int passengers;
    private final Set<Flight> departures = new TreeSet<>(BY_DESTINATION);
    private final Set<Flight> arrivals = new TreeSet<>(BY_TIME);

    public Airport(String name, String country, String code, int passengers) {
        this.name = name;
        this.country = country;
        this.code = code;
        this.passengers = passengers;
    }

    public void addDeparture(Flight flight) {
        departures.add(flight);
    }

    public void addArrival(Flight flight) {
        arrivals.add(flight);
    }

    public List<Flight> getDepartures() {
        return new ArrayList<>(departures);
    }

    public List<Flight> getDeparturesTo(String to) {
        return departures.stream()
                .filter(flight -> flight.getTo().equals(to))
                .collect(Collectors.toList());
    }

    public Set<Flight> getArrivals() {
        return arrivals;
    }

    @Override
    public String toString() {
        return String.format("%s (%s)\n%s\n%d", name, code, country, passengers);
    }
}

class Airports {
    private final Map<String, Airport> airports = new HashMap<>();

    public void addAirport(String name, String country, String code, int passengers) {
        airports.put(code, new Airport(name, country, code, passengers));
    }

    public void addFlights(String from, String to, int time, int duration) {
        Flight flight = new Flight(from, to, time, duration);
        airports.get(from).addDeparture(flight);
        airports.get(to).addArrival(flight);
    }

    public void showFlightsFromAirport(String code) {
        Airport airport = airports.get(code);
        System.out.println(airport);
        List<Flight> flights = airport.getDepartures();
        IntStream.range(0, flights.size())
                .mapToObj(i -> String.format("%d. %s", i + 1, flights.get(i)))
                .forEach(System.out::println);
    }

    public void showDirectFlightsFromTo(String from, String to) {
        List<Flight> flights = airports.get(from).getDeparturesTo(to);
        if (flights.isEmpty()) {
            System.out.printf("No flights from %s to %s\n", from, to);
        }
        flights.forEach(System.out::println);
    }

    public void showDirectFlightsTo(String to) {
        airports.get(to).getArrivals().forEach(System.out::println);
    }
}

public class AirportsTest {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Airports airports = new Airports();
        int n = scanner.nextInt();
        scanner.nextLine();
        String[] codes = new String[n];
        for (int i = 0; i < n; ++i) {
            String al = scanner.nextLine();
            String[] parts = al.split(";");
            airports.addAirport(parts[0], parts[1], parts[2], Integer.parseInt(parts[3]));
            codes[i] = parts[2];
        }
        int nn = scanner.nextInt();
        scanner.nextLine();
        for (int i = 0; i < nn; ++i) {
            String fl = scanner.nextLine();
            String[] parts = fl.split(";");
            airports.addFlights(parts[0], parts[1], Integer.parseInt(parts[2]), Integer.parseInt(parts[3]));
        }
        int f = scanner.nextInt();
        int t = scanner.nextInt();
        String from = codes[f];
        String to = codes[t];
        System.out.printf("===== FLIGHTS FROM %S =====\n", from);
        airports.showFlightsFromAirport(from);
        System.out.printf("===== DIRECT FLIGHTS FROM %S TO %S =====\n", from, to);
        airports.showDirectFlightsFromTo(from, to);
        t += 5;
        t = t % n;
        to = codes[t];
        System.out.printf("===== DIRECT FLIGHTS TO %S =====\n", to);
        airports.showDirectFlightsTo(to);
    }
}
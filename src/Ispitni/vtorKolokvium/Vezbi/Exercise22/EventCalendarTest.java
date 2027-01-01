package Ispitni.vtorKolokvium.Vezbi.Exercise22;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.IntStream;

public class EventCalendarTest {
    public static void main(String[] args) throws ParseException {
        Scanner scanner = new Scanner(System.in);
        int n = scanner.nextInt();
        scanner.nextLine();
        int year = scanner.nextInt();
        scanner.nextLine();
        EventCalendar eventCalendar = new EventCalendar(year);
        DateFormat df = new SimpleDateFormat("dd.MM.yyyy HH:mm");
        for (int i = 0; i < n; ++i) {
            String line = scanner.nextLine();
            String[] parts = line.split(";");
            String name = parts[0];
            String location = parts[1];
            Date date = df.parse(parts[2]);
            try {
                eventCalendar.addEvent(name, location, date);
            } catch (WrongDateException e) {
                System.out.println(e.getMessage());
            }
        }
        Date date = df.parse(scanner.nextLine());
        eventCalendar.listEvents(date);
        eventCalendar.listByMonth();
    }
}

// vashiot kod ovde

class WrongDateException extends Exception {
    public WrongDateException(Date date) {
        super("Wrong date: " + date);
    }
}

class Event implements Comparable<Event> {
    private static final Comparator<Event> BY_TIME_THEN_NAME =
            Comparator.comparing(Event::getDate)
                    .thenComparing(Event::getName)
                    .thenComparing(Event::getLocation);

    private final String name;
    private final String location;
    private final Date date;

    public Event(String name, String location, Date date) {
        this.name = name;
        this.location = location;
        this.date = date;
    }

    public String getName() {
        return name;
    }

    public String getLocation() {
        return location;
    }

    public Date getDate() {
        return date;
    }

    @Override
    public int compareTo(Event other) {
        return BY_TIME_THEN_NAME.compare(this, other);
    }

    @Override
    public String toString() {
        DateFormat format = new SimpleDateFormat("dd MMM, YYY HH:mm", Locale.US);
        return String.format("%s at %s, %s", format.format(date), location, name);
    }
}

class EventCalendar {
    private final int year;
    private final Map<LocalDate, Set<Event>> eventsByDay = new HashMap<>();
    private final Map<Integer, Integer> countByMonth = new HashMap<>();

    public EventCalendar(int year) {
        this.year = year;
    }

    public void addEvent(String name, String location, Date date) throws WrongDateException {
        LocalDate day = toDay(date);
        if (day.getYear() != year) {
            throw new WrongDateException(date);
        }
        eventsByDay.computeIfAbsent(day, key -> new TreeSet<>()).add(new Event(name, location, date));
        countByMonth.merge(day.getMonthValue(), 1, Integer::sum);
    }

    public void listEvents(Date date) {
        Set<Event> events = eventsByDay.getOrDefault(toDay(date), Collections.emptySet());
        if (events.isEmpty()) {
            System.out.println("No events on this day!");
        }
        events.forEach(System.out::println);
    }

    public void listByMonth() {
        IntStream.rangeClosed(1, 12)
                .mapToObj(month -> month + " : " + countByMonth.getOrDefault(month, 0))
                .forEach(System.out::println);
    }

    private static LocalDate toDay(Date date) {
        return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }
}
/*

# Part B – Dates, Times and Sorting – FINKI Rooms

In this part you will extend the booking system you implemented in Part A. The system must now find the free time slots in a room, search for the first free slot of a given length within the next 7 days, print a room utilization report, and support filtering by any condition.

**Important:** Continue working on your Part A solution. All existing functionality must preserve its original behavior.

---

## 1. Class `TimeSlot`

Represents one free interval within a single day. It stores `LocalTime from` and `LocalTime to` and has:

- the constructor `TimeSlot(LocalTime from, LocalTime to)` and the methods `getFrom()`, `getTo()`;
- `Duration getDuration()` – the length of the interval (`Duration.between`);
- `toString()` – `String.format("%s-%s (%s)", from, to, formatDuration(getDuration()))`, with the times formatted using `Booking.TIME`. Example: `11:30-11:45 (0h 15m)`.

---

## 2. New methods in `BookingSystem`

- `List<TimeSlot> getFreeSlots(String room, LocalDate date) throws RoomNotFoundException` – returns the free intervals in the room on the given date, within working hours (08:00–20:00), in chronological order.
  - The occupied intervals (including buffers) of the bookings in that room on that date are taken into account.
  - Occupied intervals are clipped to working hours. For example, an exam at 08:00 with a 15-minute buffer occupies the room from 07:45, but free slots start no earlier than 08:00.
  - Intervals of length 0 are not returned. If two occupied intervals touch, there is no free slot between them.
  - If the room has no bookings at all in the system (on any date), throw `RoomNotFoundException`. If the room exists but has no bookings on that date, return one interval: `08:00–20:00`.

  > **Tip:** sort the bookings by `getBlockedFrom()` and walk through them with a "cursor" that starts at 08:00.

- `void printFreeSlots(OutputStream os, String room, LocalDate date) throws RoomNotFoundException` – prints the free slots, one per line. If there are none, prints `No free slots`. At the end it prints `Total free: <total free time, formatDuration>`.

- `Optional<LocalDateTime> findFirstFit(String room, LocalDateTime from, Duration length) throws RoomNotFoundException` – finds the earliest moment, not before `from`, at which the room is free for at least `length`.
  - Seven days are searched: the day of `from` and the following 6 days.
  - On the first day, a free slot that starts before `from` is cut so that it starts at `from`.
  - Returns the start of the first slot that is long enough (≥ `length`). If there is none, returns `Optional.empty()`.
  - If `length` is `null` or not positive, throw `IllegalArgumentException`. If the room does not exist, throw `RoomNotFoundException`.

- `void printRoomReport(OutputStream os)` – for each room, in alphabetical order, prints:

  ```java
  String.format("%-6s bookings: %d, total: %s, avg: %.2f min, days: %d, utilization: %.2f%%, first: %s, last: %s%n", ...)
  ```

  - `total` – the sum of durations (`formatDuration`);
  - `avg` – the average duration in minutes;
  - `days` – the number of distinct dates with bookings in that room;
  - `utilization` – the utilization percentage: `100 · total minutes / (days · 720)` (a working day lasts 720 minutes);
  - `first` – the earliest start and `last` – the latest end of a booking in that room, formatted with `DATE_TIME`.

  Buffers are not included in these calculations. If there are no bookings, print `No bookings`.

  > **Tip:** `Collectors.groupingBy(Booking::getRoom, TreeMap::new, Collectors.toList())`.

- `List<Booking> filter(Predicate<? super Booking> condition)` – returns a new list with the bookings satisfying the condition, in natural order. If `condition` is `null`, throw `IllegalArgumentException`.

---

## 3. Test class

The `BookingSystemTest` class is given. In addition to the Part A commands, it supports:

| Command | Description |
|---|---|
| `FREE <room> <dd.MM.yyyy>` | `printFreeSlots` |
| `FIRST_FIT <room> <dd.MM.yyyy> <HH:mm> <ISO duration>` | `findFirstFit`, e.g. `FIRST_FIT B2.2 23.11.2026 08:00 PT1H` |
| `REPORT` | `printRoomReport` |
| `FILTER_BETWEEN <d1> <d2>` | bookings with a date in `[d1, d2]` |
| `FILTER_LONGER <ISO duration>` | bookings strictly longer than the given duration |
| `FILTER_WEEKDAY <day>` | bookings on a given day of the week, e.g. `MONDAY` |
| `FILTER_AFTER <HH:mm>` | bookings starting at or after the given time |
| `FILTER_NULL` | calls `filter(null)` |

The filter conditions are given as lambda expressions in the test class.

---

## Example

**Input:**

```
M;1;A1;Ana;02.12.2026 10:00;PT1H;3
M;2;A2;Bojan;01.12.2026 10:00;PT1H;3
L;3;A1;Ana;01.12.2026 12:00;PT2H;X
L;4;A2;Bojan;02.12.2026 12:00;PT2H;Y
E;5;A1;Ana;03.12.2026 08:00;PT1H;10
M;6;A1;Ana;01.12.2026 08:00;PT1H;2
M;7;A2;Bojan;01.12.2026 08:00;PT1H;2
L;8;A1;Ana;02.12.2026 12:00;PT2H;Z
COMMANDS
FREE A1 01.12.2026
FIRST_FIT A1 01.12.2026 09:00 PT3H
FIRST_FIT A2 01.12.2026 09:00 PT10H
REPORT
ROOM A1
STATS
```

**Output:**

```
Accepted: 8
Invalid: 0
Conflicts: 0
=== FREE A1 01.12.2026 ===
09:10-12:00 (2h 50m)
14:00-20:00 (6h 00m)
Total free: 8h 50m
=== FIRST_FIT A1 01.12.2026 09:00 PT3H ===
First fit: 01.12.2026 14:00 (TUESDAY)
=== FIRST_FIT A2 01.12.2026 09:00 PT10H ===
First fit: 03.12.2026 08:00 (THURSDAY)
=== REPORT ===
A1     bookings: 5, total: 7h 00m, avg: 84.00 min, days: 3, utilization: 19.44%, first: 01.12.2026 08:00, last: 03.12.2026 09:00
A2     bookings: 3, total: 4h 00m, avg: 80.00 min, days: 2, utilization: 16.67%, first: 01.12.2026 08:00, last: 02.12.2026 14:00
=== ROOM A1 ===
E 5   A1     03.12.2026 08:00-09:00 Ana        1h 00m | students: 10, buffer: 15m
M 1   A1     02.12.2026 10:00-11:00 Ana        1h 00m | participants: 3, buffer: 10m
L 8   A1     02.12.2026 12:00-14:00 Ana        2h 00m | course: Z
M 6   A1     01.12.2026 08:00-09:00 Ana        1h 00m | participants: 2, buffer: 10m
L 3   A1     01.12.2026 12:00-14:00 Ana        2h 00m | course: X
=== STATS ===
Total: 8 (lectures: 3, exams: 1, meetings: 4)
Total booked: 11h 00m
Shortest: M 6   A1     01.12.2026 08:00-09:00 Ana        1h 00m | participants: 2, buffer: 10m
Longest: L 4   A2     02.12.2026 12:00-14:00 Bojan      2h 00m | course: Y
Average duration: 82.50 min
Busiest day: 01.12.2026 (TUESDAY) 5h 00m
```


 */


package Lab_exercises.Lab4B;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;

class InvalidBookingException extends Exception {
    public InvalidBookingException(String line) {
        super("Invalid booking: " + line);
    }
}

class BookingConflictException extends Exception {
    public BookingConflictException(Booking booking, Booking existing) {
        super("Conflict: booking " + booking.getId() + " overlaps with booking "
                + existing.getId() + " in room " + existing.getRoom());
    }
}

class RoomNotFoundException extends Exception {
    public RoomNotFoundException(String room) {
        super("Room " + room + " not found");
    }
}

abstract class Booking implements Comparable<Booking> {
    // GIVEN - do not change
    public static final DateTimeFormatter DATE_TIME =
            DateTimeFormatter.ofPattern("dd.MM.uuuu HH:mm").withResolverStyle(ResolverStyle.STRICT);
    public static final DateTimeFormatter DATE =
            DateTimeFormatter.ofPattern("dd.MM.uuuu").withResolverStyle(ResolverStyle.STRICT);
    public static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");
    public static final LocalTime WORK_START = LocalTime.of(8, 0);
    public static final LocalTime WORK_END = LocalTime.of(20, 0);

    private int id;
    private String room, organizer;
    private LocalDateTime start;
    private Duration duration;

    public Booking(int id, String room, String organizer, LocalDateTime start, Duration duration) {
        this.id = id;
        this.room = room;
        this.organizer = organizer;
        this.start = start;
        this.duration = duration;
    }

    public int getId() { return id; }

    public String getRoom() { return room; }

    public String getOrganizer() { return organizer; }

    public LocalDateTime getStart() { return start; }

    public Duration getDuration() { return duration; }

    public LocalDateTime getEnd() { return start.plus(duration); }

    public LocalDate getDate() { return start.toLocalDate(); }

    public abstract Duration getBuffer();

    public abstract char getTypeCode();

    public LocalDateTime getBlockedFrom() { return start.minus(getBuffer()); }

    public LocalDateTime getBlockedTo() { return getEnd().plus(getBuffer()); }

    public boolean overlaps(Booking other) {
        return room.equals(other.getRoom())
                && getBlockedFrom().isBefore(other.getBlockedTo())
                && other.getBlockedFrom().isBefore(getBlockedTo());
    }

    public static String formatDuration(Duration d) {
        return String.format("%dh %02dm", d.toHours(), d.toMinutes() % 60);
    }

    public static Booking createBooking(String line) throws InvalidBookingException {
        String[] parts = line.split(";", -1);
        if (parts.length != 7) {
            throw new InvalidBookingException(line);
        }

        for (int i = 0; i < parts.length; i++) {
            parts[i] = parts[i].trim();
        }

        try {
            String type = parts[0];
            int id = Integer.parseInt(parts[1]);
            String room = parts[2];
            String org = parts[3];
            LocalDateTime s = LocalDateTime.parse(parts[4], DATE_TIME);
            Duration d = Duration.parse(parts[5]);
            String extra = parts[6];

            if (room.isEmpty() || org.isEmpty() || extra.isEmpty()) {
                throw new InvalidBookingException(line);
            }
            if (d.isZero() || d.isNegative() || d.getSeconds() % 60 != 0) {
                throw new InvalidBookingException(line);
            }
            // anything over 12h can't fit in 08:00-20:00; also avoids overflow in s.plus(d)
            if (d.compareTo(Duration.ofHours(12)) > 0) {
                throw new InvalidBookingException(line);
            }

            LocalDateTime end = s.plus(d);
            if (s.toLocalTime().isBefore(WORK_START)
                    || end.toLocalTime().isAfter(WORK_END)
                    || !s.toLocalDate().equals(end.toLocalDate())) {
                throw new InvalidBookingException(line);
            }

            switch (type) {
                case "L":
                    return new Lecture(id, room, org, s, d, extra);
                case "E": {
                    int students = Integer.parseInt(extra);
                    if (students <= 0) {
                        throw new InvalidBookingException(line);
                    }
                    return new Exam(id, room, org, s, d, students);
                }
                case "M": {
                    int participants = Integer.parseInt(extra);
                    if (participants <= 0) {
                        throw new InvalidBookingException(line);
                    }
                    return new Meeting(id, room, org, s, d, participants);
                }
                default:
                    throw new InvalidBookingException(line);
            }
        } catch (NumberFormatException | DateTimeParseException e) {
            throw new InvalidBookingException(line);
        }
    }

    @Override
    public int compareTo(Booking other) {
        int c = start.compareTo(other.start);
        if (c != 0) return c;
        c = room.compareTo(other.room);
        if (c != 0) return c;
        return Integer.compare(id, other.id);
    }

    @Override
    public String toString() {
        return String.format("%c %-3d %-6s %s %s-%s %-10s %s | ",
                getTypeCode(), id, room, start.toLocalDate().format(DATE),
                getStart().format(TIME), getEnd().format(TIME),
                organizer, formatDuration(duration));
    }
}

class Lecture extends Booking {
    String courseCode;

    public Lecture(int id, String room, String organizer, LocalDateTime start, Duration duration, String courseCode) {
        super(id, room, organizer, start, duration);
        this.courseCode = courseCode;
    }

    @Override
    public Duration getBuffer() { return Duration.ZERO; }

    @Override
    public char getTypeCode() { return 'L'; }

    @Override
    public String toString() {
        return super.toString() + "course: " + courseCode;
    }
}

class Exam extends Booking {
    int students;

    public Exam(int id, String room, String organizer, LocalDateTime start, Duration duration, int students) {
        super(id, room, organizer, start, duration);
        this.students = students;
    }

    @Override
    public Duration getBuffer() {
        if (students <= 60) return Duration.ofMinutes(15);
        else return Duration.ofMinutes(30);
    }

    @Override
    public char getTypeCode() { return 'E'; }

    @Override
    public String toString() {
        return super.toString() + "students: " + students + ", buffer: " + getBuffer().toMinutes() + "m";
    }
}

class Meeting extends Booking {
    int participants;

    public Meeting(int id, String room, String organizer, LocalDateTime start, Duration duration,
                   int participants) {
        super(id, room, organizer, start, duration);
        this.participants = participants;
    }

    @Override
    public Duration getBuffer() { return Duration.ofMinutes(10); }

    @Override
    public char getTypeCode() { return 'M'; }

    @Override
    public String toString() {
        return super.toString() + "participants: " + participants + ", buffer: " + getBuffer().toMinutes() + "m";
    }
}

// NEW (Part B)
class TimeSlot {
    private final LocalTime from;
    private final LocalTime to;

    public TimeSlot(LocalTime from, LocalTime to) {
        this.from = from;
        this.to = to;
    }

    public LocalTime getFrom() { return from; }

    public LocalTime getTo() { return to; }

    public Duration getDuration() { return Duration.between(from, to); }

    @Override
    public String toString() {
        return String.format("%s-%s (%s)",
                from.format(Booking.TIME), to.format(Booking.TIME),
                Booking.formatDuration(getDuration()));
    }
}

class BookingSystem {
    List<Booking> bookingList;
    Map<String, Integer> counters;

    public BookingSystem() {
        this.bookingList = new ArrayList<>();
        counters = new HashMap<>();

        counters.putIfAbsent("success", 0);
        counters.putIfAbsent("invalid", 0);
        counters.putIfAbsent("conflict", 0);
    }

    public void addBooking(Booking booking) throws BookingConflictException {
        for (Booking b : bookingList) {
            if (b.overlaps(booking)) throw new BookingConflictException(booking, b);
        }
        bookingList.add(booking);
    }

    public int readBookings(InputStream is, OutputStream log) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(is));
        String line;

        PrintWriter pw = new PrintWriter(log);

        while ((line = br.readLine()) != null) {
            line = line.trim();
            if (line.isBlank()) continue;

            try {
                Booking res = Booking.createBooking(line);
                addBooking(res);
                counters.put("success", counters.get("success") + 1);
            } catch (InvalidBookingException e) {
                pw.println(e.getMessage());
                counters.put("invalid", counters.get("invalid") + 1);
            } catch (BookingConflictException e) {
                pw.println(e.getMessage());
                counters.put("conflict", counters.get("conflict") + 1);
            }
        }
        pw.flush();
        return counters.get("success");
    }

    public int getInvalidLines() { return counters.get("invalid"); }

    public int getConflicts() { return counters.get("conflict"); }

    public void printSchedule(OutputStream os) {
        PrintWriter pw = new PrintWriter(os);
        bookingList.stream().sorted().forEach(pw::println);
        pw.flush();
    }

    public void printDay(OutputStream os, LocalDate date) {
        PrintWriter pw = new PrintWriter(os);

        List<Booking> reservations = bookingList.stream()
                .filter(b -> b.getDate().equals(date))
                .sorted(Comparator.comparing(Booking::getRoom).thenComparing(Booking::getStart))
                .collect(Collectors.toList());

        if (reservations.isEmpty()) pw.println("No bookings");
        else reservations.forEach(pw::println);

        pw.flush();
    }

    public void printRoom(OutputStream os, String room) throws RoomNotFoundException {
        PrintWriter pw = new PrintWriter(os);

        List<Booking> reservationsForRoom = bookingList.stream()
                .filter(b -> b.getRoom().equals(room))
                .sorted(Comparator.comparing(Booking::getDate).reversed()
                        .thenComparing(b -> b.getStart().toLocalTime())
                        .thenComparing(Booking::getId))
                .collect(Collectors.toList());

        if (reservationsForRoom.isEmpty()) throw new RoomNotFoundException(room);
        else reservationsForRoom.forEach(pw::println);

        pw.flush();
    }

    public void printStatistics(OutputStream os) {
        PrintWriter pw = new PrintWriter(os);

        if (bookingList.isEmpty()) {
            pw.println("No bookings");
            pw.flush();
            return;
        }

        long totalMeetingCount = bookingList.size();
        long lecturesCount = bookingList.stream().filter(b -> b.getTypeCode() == 'L').count();
        long examCount = bookingList.stream().filter(b -> b.getTypeCode() == 'E').count();
        long meetingCount = bookingList.stream().filter(b -> b.getTypeCode() == 'M').count();

        pw.println(String.format("Total: %d (lectures: %d, exams: %d, meetings: %d)",
                totalMeetingCount, lecturesCount, examCount, meetingCount));

        Duration dur = Duration.ZERO;
        for (Booking booking : bookingList) {
            dur = dur.plus(booking.getDuration());
        }

        pw.println("Total booked: " + Booking.formatDuration(dur));

        Comparator<Booking> byDuration = Comparator.comparing(Booking::getDuration)
                .thenComparing(Comparator.naturalOrder());

        Booking shortestBooking = bookingList.stream().min(byDuration).orElse(null);
        pw.println("Shortest: " + shortestBooking);

        Booking longestBooking = bookingList.stream().max(byDuration).orElse(null);
        pw.println("Longest: " + longestBooking);

        double avg = (double) dur.toMinutes() / bookingList.size();
        pw.println(String.format(Locale.US, "Average duration: %.2f min", avg));

        // total duration per date, dates in ascending order
        Map<LocalDate, Duration> perDay = new TreeMap<>();
        for (Booking b : bookingList) {
            perDay.merge(b.getDate(), b.getDuration(), Duration::plus);
        }

        LocalDate bestDay = null;
        Duration bestDur = Duration.ZERO;
        for (Map.Entry<LocalDate, Duration> e : perDay.entrySet()) {
            // strict > so the earliest date wins a tie
            if (bestDay == null || e.getValue().compareTo(bestDur) > 0) {
                bestDay = e.getKey();
                bestDur = e.getValue();
            }
        }

        pw.println("Busiest day: " + Booking.DATE.format(bestDay)
                + " (" + bestDay.getDayOfWeek() + ") " + Booking.formatDuration(bestDur));

        pw.flush();
    }

    // NEW (Part B)
    public List<TimeSlot> getFreeSlots(String room, LocalDate date) throws RoomNotFoundException {
        if (bookingList.stream().noneMatch(b -> b.getRoom().equals(room)))
            throw new RoomNotFoundException(room);

        List<Booking> day = bookingList.stream()
                .filter(b -> b.getRoom().equals(room) && b.getDate().equals(date))
                .sorted(Comparator.comparing(Booking::getBlockedFrom))
                .collect(Collectors.toList());

        List<TimeSlot> slots = new ArrayList<>();
        LocalTime cur = Booking.WORK_START;
        for (Booking b : day) {
            LocalTime bf = b.getBlockedFrom().toLocalTime();
            LocalTime bt = b.getBlockedTo().toLocalTime();
            if (bf.isAfter(cur)) slots.add(new TimeSlot(cur, bf));   // gap before this booking
            if (bt.isAfter(cur)) cur = bt;                           // cursor only moves forward
        }
        if (cur.isBefore(Booking.WORK_END)) slots.add(new TimeSlot(cur, Booking.WORK_END));
        return slots;
    }

    public void printFreeSlots(OutputStream os, String room, LocalDate date) throws RoomNotFoundException {
        List<TimeSlot> slots = getFreeSlots(room, date);
        PrintWriter pw = new PrintWriter(os);

        if (slots.isEmpty()) pw.println("No free slots");
        else slots.forEach(pw::println);

        Duration total = Duration.ZERO;
        for (TimeSlot s : slots) total = total.plus(s.getDuration());
        pw.println("Total free: " + Booking.formatDuration(total));

        pw.flush();
    }

    public Optional<LocalDateTime> findFirstFit(String room, LocalDateTime from, Duration length)
            throws RoomNotFoundException {
        if (length == null || length.isZero() || length.isNegative())
            throw new IllegalArgumentException();

        for (int i = 0; i < 7; i++) {
            LocalDate date = from.toLocalDate().plusDays(i);
            for (TimeSlot s : getFreeSlots(room, date)) {
                LocalTime start = s.getFrom();
                if (i == 0 && from.toLocalTime().isAfter(start)) start = from.toLocalTime();
                if (Duration.between(start, s.getTo()).compareTo(length) >= 0)
                    return Optional.of(date.atTime(start));
            }
        }
        return Optional.empty();
    }

    public void printRoomReport(OutputStream os) {
        PrintWriter pw = new PrintWriter(os);

        if (bookingList.isEmpty()) {
            pw.println("No bookings");
            pw.flush();
            return;
        }

        Map<String, List<Booking>> byRoom = new TreeMap<>();
        for (Booking b : bookingList)
            byRoom.computeIfAbsent(b.getRoom(), k -> new ArrayList<>()).add(b);

        for (Map.Entry<String, List<Booking>> e : byRoom.entrySet()) {
            List<Booking> list = e.getValue();

            Duration total = Duration.ZERO;
            for (Booking b : list) total = total.plus(b.getDuration());

            double avg = (double) total.toMinutes() / list.size();
            long days = list.stream().map(Booking::getDate).distinct().count();
            double util = 100.0 * total.toMinutes() / (days * 720);

            LocalDateTime first = list.stream().map(Booking::getStart).min(Comparator.naturalOrder()).get();
            LocalDateTime last = list.stream().map(Booking::getEnd).max(Comparator.naturalOrder()).get();

            pw.printf(Locale.US,
                    "%-6s bookings: %d, total: %s, avg: %.2f min, days: %d, utilization: %.2f%%, first: %s, last: %s%n",
                    e.getKey(), list.size(), Booking.formatDuration(total), avg, days, util,
                    first.format(Booking.DATE_TIME), last.format(Booking.DATE_TIME));
        }
        pw.flush();
    }

    public List<Booking> filter(Predicate<? super Booking> condition) {
        if (condition == null) throw new IllegalArgumentException();
        return bookingList.stream().filter(condition).sorted().collect(Collectors.toList());
    }
}

public class BookingSystemTest {
    private static void printList(List<Booking> list) {
        if (list.isEmpty()) {
            System.out.println("No bookings");
        }
        list.forEach(System.out::println);
    }

    public static void main(String[] args) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        StringBuilder bookingLines = new StringBuilder();
        String line;
        while ((line = br.readLine()) != null && !line.trim().equals("COMMANDS")) {
            bookingLines.append(line).append("\n");
        }

        BookingSystem system = new BookingSystem();
        int accepted = system.readBookings(
                new ByteArrayInputStream(bookingLines.toString().getBytes(StandardCharsets.UTF_8)), System.out);
        System.out.println("Accepted: " + accepted);
        System.out.println("Invalid: " + system.getInvalidLines());
        System.out.println("Conflicts: " + system.getConflicts());

        while ((line = br.readLine()) != null) {
            line = line.trim();
            if (line.isEmpty()) continue;
            String[] parts = line.split("\\s+");
            System.out.println("=== " + line + " ===");
            switch (parts[0]) {
                case "SCHEDULE":
                    system.printSchedule(System.out);
                    break;
                case "DAY":
                    system.printDay(System.out, LocalDate.parse(parts[1], Booking.DATE));
                    break;
                case "ROOM":
                    try {
                        system.printRoom(System.out, parts[1]);
                    } catch (RoomNotFoundException e) {
                        System.out.println(e.getMessage());
                    }
                    break;
                case "STATS":
                    system.printStatistics(System.out);
                    break;
                case "FREE":
                    try {
                        system.printFreeSlots(System.out, parts[1], LocalDate.parse(parts[2], Booking.DATE));
                    } catch (RoomNotFoundException e) {
                        System.out.println(e.getMessage());
                    }
                    break;
                case "FIRST_FIT":
                    try {
                        LocalDateTime from = LocalDateTime.parse(parts[2] + " " + parts[3], Booking.DATE_TIME);
                        Duration length = Duration.parse(parts[4]);
                        Optional<LocalDateTime> fit = system.findFirstFit(parts[1], from, length);
                        System.out.println(fit.map(t -> "First fit: " + t.format(Booking.DATE_TIME)
                                        + " (" + t.getDayOfWeek() + ")")
                                .orElse("No free slot in the next 7 days"));
                    } catch (RoomNotFoundException e) {
                        System.out.println(e.getMessage());
                    } catch (IllegalArgumentException e) {
                        System.out.println("IllegalArgumentException");
                    }
                    break;
                case "REPORT":
                    system.printRoomReport(System.out);
                    break;
                case "FILTER_BETWEEN": {
                    LocalDate fromDate = LocalDate.parse(parts[1], Booking.DATE);
                    LocalDate toDate = LocalDate.parse(parts[2], Booking.DATE);
                    printList(system.filter(b -> !b.getDate().isBefore(fromDate) && !b.getDate().isAfter(toDate)));
                    break;
                }
                case "FILTER_LONGER": {
                    Duration limit = Duration.parse(parts[1]);
                    printList(system.filter(b -> b.getDuration().compareTo(limit) > 0));
                    break;
                }
                case "FILTER_WEEKDAY": {
                    DayOfWeek dayOfWeek = DayOfWeek.valueOf(parts[1]);
                    Predicate<Booking> onDay = b -> b.getStart().getDayOfWeek() == dayOfWeek;
                    printList(system.filter(onDay));
                    break;
                }
                case "FILTER_AFTER": {
                    LocalTime time = LocalTime.parse(parts[1], Booking.TIME);
                    printList(system.filter(b -> !b.getStart().toLocalTime().isBefore(time)));
                    break;
                }
                case "FILTER_NULL":
                    try {
                        system.filter(null);
                    } catch (IllegalArgumentException e) {
                        System.out.println("IllegalArgumentException");
                    }
                    break;
                default:
                    System.out.println("Unknown command");
            }
        }
    }
}
package Lab_exercises.Lab4A;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.*;
import java.util.stream.Collectors;

class InvalidBookingException extends Exception {
    public InvalidBookingException(String line) {
        // TODO: порака / message: "Invalid booking: <line>"
        super("Invalid booking: " + line);
    }
}

class BookingConflictException extends Exception {
    public BookingConflictException(Booking booking, Booking existing) {
        // TODO: порака / message: "Conflict: booking <id> overlaps with booking <id> in room <room>"
        super("Conflict: booking " + booking.getId() + " overlaps with booking " + existing.getId() + " in room " + existing.getRoom());
    }
}

class RoomNotFoundException extends Exception {
    public RoomNotFoundException(String room) {
        // TODO: порака / message: "Room <room> not found"
        super("Room " + room + " not found");
    }
}

abstract class Booking implements Comparable<Booking> {
    // ДАДЕНО - не менувај / GIVEN - do not change
    public static final DateTimeFormatter DATE_TIME =
            DateTimeFormatter.ofPattern("dd.MM.uuuu HH:mm").withResolverStyle(ResolverStyle.STRICT);
    public static final DateTimeFormatter DATE =
            DateTimeFormatter.ofPattern("dd.MM.uuuu").withResolverStyle(ResolverStyle.STRICT);
    public static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");
    public static final LocalTime WORK_START = LocalTime.of(8, 0);
    public static final LocalTime WORK_END = LocalTime.of(20, 0);

    // TODO: id, room, organizer, start (LocalDateTime), duration (Duration)
    private int id;
    private String room, organizer;
    private LocalDateTime start;
    private Duration duration;


    public Booking(int id, String room, String organizer, LocalDateTime start, Duration duration) {
        // TODO
        this.id = id;
        this.room = room;
        this.organizer = organizer;
        start.format(DATE_TIME); // to set it to DATE_TIME format?
        this.start = start;
        this.duration = duration;
    }

    public int getId() {
        // TODO
        return id;
    }

    public String getRoom() {
        // TODO
        return room;
    }

    public String getOrganizer() {
        // TODO
        return organizer;
    }

    public LocalDateTime getStart() {
        // TODO
        return start;
    }

    public Duration getDuration() {
        // TODO
        return duration;
    }

    public LocalDateTime getEnd() {
        // TODO
        return start.plus(duration);
    }

    public LocalDate getDate() {
        // TODO
        return start.toLocalDate();
    }

    public abstract Duration getBuffer();

    public abstract char getTypeCode();

    public LocalDateTime getBlockedFrom() {
        // TODO
        return start.minus(getBuffer());
    }

    public LocalDateTime getBlockedTo() {
        // TODO
        return getEnd().plus(getBuffer());
    }

    public boolean overlaps(Booking other) {
        // TODO

        return (
                room.equals(other.getRoom()) &&
                getBlockedFrom().isBefore(other.getBlockedTo()) &&
                other.getBlockedFrom().isBefore(getBlockedTo())
        );
    }

    public static String formatDuration(Duration d) {
        // TODO: "1h 30m", "0h 45m", "12h 00m"
        return String.format("%dh %02dm", d.toHours(), d.toMinutes()%60);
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
        // TODO
        int c = start.compareTo(other.start);

        if(c != 0) return c;

        c = room.compareTo(other.room);

        if(c != 0) return c;

        return Integer.compare(id, other.id);
    }

    @Override
    public String toString() {
        // TODO
        return String.format("%c %-3d %-6s %s %s-%s %-10s %s | ", getTypeCode(), id, room, start.toLocalDate().format(DATE), getStart().format(TIME), getEnd().format(TIME), organizer, formatDuration(duration));
    }
}

class Lecture extends Booking {
    // TODO: courseCode
    String courseCode;

    public Lecture(int id, String room, String organizer, LocalDateTime start, Duration duration, String courseCode) {
        super(id, room, organizer, start, duration);
        // TODO
        this.courseCode = courseCode;
    }

    @Override
    public Duration getBuffer() {
        // TODO
        return Duration.ZERO;
    }

    @Override
    public char getTypeCode() {
        return 'L';
    }

    // TODO: toString()

    @Override
    public String toString() {
        return super.toString() + "course: " + courseCode;
    }
}

class Exam extends Booking {
    // TODO: students
    int students;

    public Exam(int id, String room, String organizer, LocalDateTime start, Duration duration, int students) {
        super(id, room, organizer, start, duration);
        // TODO
        this.students = students;
    }

    @Override
    public Duration getBuffer() {
        // TODO
        if(students <= 60) return Duration.ofMinutes(15);
        else return Duration.ofMinutes(30);
    }

    @Override
    public char getTypeCode() {
        return 'E';
    }

    // TODO: toString()
    @Override
    public String toString() {
        return super.toString() + "students: " + students + ", buffer: " + getBuffer().toMinutes() + "m";
    }
}

class Meeting extends Booking {
    // TODO: participants
    int participants;

    public Meeting(int id, String room, String organizer, LocalDateTime start, Duration duration,
                   int participants) {
        super(id, room, organizer, start, duration);
        // TODO
        this.participants = participants;
    }

    @Override
    public Duration getBuffer() {
        // TODO
        return Duration.ofMinutes(10);
    }

    @Override
    public char getTypeCode() {
        return 'M';
    }

    // TODO: toString()

    @Override
    public String toString() {
        return super.toString() + "participants: " + participants + ", buffer: " + getBuffer().toMinutes() + "m";
    }
}

class BookingSystem {
    // TODO: листа од резервации, бројачи / list of bookings, counters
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
        // TODO
        for(Booking b : bookingList){
            if(b.overlaps(booking)) throw new BookingConflictException(booking, b);
        }
        bookingList.add(booking);
    }

    public int readBookings(InputStream is, OutputStream log) throws IOException {
        // TODO
        BufferedReader br = new BufferedReader(new InputStreamReader(is));
        String line;

        PrintWriter pw = new PrintWriter(log);

        while( (line=br.readLine()) != null){
            line = line.trim();
            if(line.isBlank()) continue;

            try {
                Booking res = Booking.createBooking(line);
                addBooking(res);
                counters.put("success", counters.get("success") + 1);
            }
            catch(InvalidBookingException e){
                pw.println(e.getMessage());
                counters.put("invalid", counters.get("invalid") + 1);
            }
            catch (BookingConflictException e) {
                pw.println(e.getMessage());
                counters.put("conflict", counters.get("conflict") + 1);
            }
        }
        pw.flush();
        return counters.get("success");
    }

    public int getInvalidLines() {
        // TODO
        return counters.get("invalid");
    }

    public int getConflicts() {
        // TODO
        return counters.get("conflict");
    }

    public void printSchedule(OutputStream os) {
        // TODO
        PrintWriter pw = new PrintWriter(os);

        bookingList.stream().sorted().forEach(pw::println);

        pw.flush();
    }

    public void printDay(OutputStream os, LocalDate date) {
        // TODO
        PrintWriter pw = new PrintWriter(os);

        List<Booking> reservations = bookingList.stream().filter(b -> b.getDate().equals(date))
                .sorted(Comparator.comparing(Booking::getRoom).thenComparing(Booking::getStart)
                ).collect(Collectors.toList());

        if(reservations.isEmpty()) pw.println("No bookings");
        else reservations.forEach(pw::println);

        pw.flush();
    }

    public void printRoom(OutputStream os, String room) throws RoomNotFoundException {
        // TODO
        PrintWriter pw = new PrintWriter(os);

        List<Booking> reservationsForRoom = bookingList.stream().filter(b -> b.getRoom().equals(room))
                .sorted(
                Comparator.comparing(Booking::getDate).reversed()
                        .thenComparing(Booking::getStart)
                        .thenComparing(Booking::getId)
                ).collect(Collectors.toList());

        if(reservationsForRoom.isEmpty()) throw new RoomNotFoundException(room);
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
}
public class BookingSystemTest {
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
                default:
                    System.out.println("Unknown command");
            }
        }
    }
}
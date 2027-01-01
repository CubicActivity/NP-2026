package Ispitni.vtorKolokvium.Vezbi.Exercise10;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

interface ILocation{
    double getLongitude();

    double getLatitude();

    LocalDateTime getTimestamp();
}

class UserAlreadyExistException extends Exception {
    UserAlreadyExistException(String id) {
        super(String.format("User with id %s already exists", id));
    }
}

class User {
    private static final int VISIBLE_ID_LETTERS = 4; // видливи букви од ID во извештајот
    private static final String HIDDEN_ID_SUFFIX = "***";

    private final String name;
    private final String id;
    private final List<ILocation> locations = new ArrayList<>();

    User(String name, String id) {
        this.name = name;
        this.id = id;
    }

    String getName() {
        return name;
    }

    String getId() {
        return id;
    }

    List<ILocation> getLocations() {
        return locations;
    }

    void addLocations(List<ILocation> newLocations) {
        locations.addAll(newLocations);
    }

    String fullInfo() {
        return name + " " + id;
    }

    String hiddenInfo() {
        return name + " " + id.substring(0, Math.min(VISIBLE_ID_LETTERS, id.length())) + HIDDEN_ID_SUFFIX;
    }

    // Корисникот е клуч во мапи. hashCode намерно ги користи и името и ID:
    // од него зависи редоследот во HashMap, а со тоа и редоследот што тестовите го очекуваат.
    @Override
    public boolean equals(Object o) {
        return o instanceof User && id.equals(((User) o).id) && name.equals(((User) o).name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, id);
    }
}

class StopCoronaApp {
    private static final double MAX_DISTANCE = 2;
    private static final double MAX_SECONDS = 5 * 60;

    private static final Comparator<User> BY_NAME_AND_ID =
            Comparator.comparing(User::getName).thenComparing(User::getId);

    private final Map<String, User> usersById = new HashMap<>();
    private final Map<User, LocalDateTime> detectedAt = new HashMap<>();
    // за секој корисник: со кого бил во близок контакт и колку пати
    private final Map<User, Map<User, Integer>> contacts = new HashMap<>();

    StopCoronaApp() {
    }

    void addUser(String name, String id) throws UserAlreadyExistException {
        if (usersById.containsKey(id)) {
            throw new UserAlreadyExistException(id);
        }
        User user = new User(name, id);
        usersById.put(id, user);
        contacts.put(user, new HashMap<>());
    }

    void addLocations(String id, List<ILocation> iLocations) {
        User user = usersById.get(id);
        for (User other : usersById.values()) {
            if (!other.equals(user)) {
                // се брои посебно во двете насоки, види isCloseContact
                addContacts(user, other, countCloseContacts(iLocations, other.getLocations()));
                addContacts(other, user, countCloseContacts(other.getLocations(), iLocations));
            }
        }
        user.addLocations(iLocations);
    }

    private void addContacts(User user, User contact, int count) {
        if (count > 0) {
            contacts.get(user).merge(contact, count, Integer::sum);
        }
    }

    private static int countCloseContacts(List<ILocation> first, List<ILocation> second) {
        int count = 0;
        for (ILocation a : first) {
            for (ILocation b : second) {
                if (isCloseContact(a, b)) {
                    count++;
                }
            }
        }
        return count;
    }

    // timeBetweenInSeconds заокружува надолу на цели секунди, па разлика од 300.002 s е 300,
    // а -300.002 s е 301. Затоа резултатот на самата граница зависи од редоследот на a и b.
    private static boolean isCloseContact(ILocation a, ILocation b) {
        double distance = Math.hypot(a.getLongitude() - b.getLongitude(), a.getLatitude() - b.getLatitude());
        return distance <= MAX_DISTANCE
                && StopCoronaTest.timeBetweenInSeconds(a, b) <= MAX_SECONDS;
    }

    void detectNewCase(String id, LocalDateTime timestamp) {
        detectedAt.put(usersById.get(id), timestamp);
    }

    Map<User, Integer> getDirectContacts(User u) {
        return Collections.unmodifiableMap(contacts.get(u));
    }

    Collection<User> getIndirectContacts(User u) {
        Set<User> direct = getDirectContacts(u).keySet();
        return direct.stream()
                .flatMap(contact -> getDirectContacts(contact).keySet().stream())
                .filter(user -> !user.equals(u) && !direct.contains(user))
                .collect(Collectors.toCollection(() -> new TreeSet<>(BY_NAME_AND_ID)));
    }

    void createReport() {
        List<User> infected = detectedAt.keySet().stream()
                .sorted(Comparator.<User, LocalDateTime>comparing(detectedAt::get).thenComparing(User::getId))
                .collect(Collectors.toList());

        int totalDirect = 0;
        int totalIndirect = 0;
        for (User user : infected) {
            System.out.println(user.fullInfo() + " " + detectedAt.get(user));
            totalDirect += printDirectContacts(user);
            totalIndirect += printIndirectContacts(user);
        }

        int count = Math.max(infected.size(), 1); // без делење со 0 кога нема носители
        System.out.println(String.format(Locale.US, "Average direct contacts: %.4f", (double) totalDirect / count));
        System.out.println(String.format(Locale.US, "Average indirect contacts: %.4f", (double) totalIndirect / count));
    }

    private int printDirectContacts(User user) {
        Map<User, Integer> direct = getDirectContacts(user);
        System.out.println("Direct contacts:");
        // sorted е стабилно: контактите со ист број остануваат во редоследот од HashMap
        direct.keySet().stream()
                .sorted(Comparator.<User, Integer>comparing(direct::get).reversed())
                .forEach(contact -> System.out.println(contact.hiddenInfo() + " " + direct.get(contact)));

        int sum = direct.values().stream().mapToInt(Integer::intValue).sum();
        System.out.println("Count of direct contacts: " + sum);
        return sum;
    }

    private int printIndirectContacts(User user) {
        Collection<User> indirect = getIndirectContacts(user);
        System.out.println("Indirect contacts:");
        indirect.forEach(contact -> System.out.println(contact.hiddenInfo()));
        System.out.println("Count of indirect contacts: " + indirect.size());
        return indirect.size();
    }
}

public class StopCoronaTest {

    public static double timeBetweenInSeconds(ILocation location1, ILocation location2) {
        return Math.abs(Duration.between(location1.getTimestamp(), location2.getTimestamp()).getSeconds());
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        StopCoronaApp stopCoronaApp = new StopCoronaApp();

        while (sc.hasNext()) {
            String line = sc.nextLine();
            String[] parts = line.split("\\s+");

            switch (parts[0]) {
                case "REG": //register
                    String name = parts[1];
                    String id = parts[2];
                    try {
                        stopCoronaApp.addUser(name, id);
                    } catch (UserAlreadyExistException e) {
                        System.out.println(e.getMessage());
                    }
                    break;
                case "LOC": //add locations
                    id = parts[1];
                    List<ILocation> locations = new ArrayList<>();
                    for (int i = 2; i < parts.length; i += 3) {
                        locations.add(createLocationObject(parts[i], parts[i + 1], parts[i + 2]));
                    }
                    stopCoronaApp.addLocations(id, locations);

                    break;
                case "DET": //detect new cases
                    id = parts[1];
                    LocalDateTime timestamp = LocalDateTime.parse(parts[2]);
                    stopCoronaApp.detectNewCase(id, timestamp);

                    break;
                case "REP": //print report
                    stopCoronaApp.createReport();
                    break;
                default:
                    break;
            }
        }
    }

    private static ILocation createLocationObject(String lon, String lat, String timestamp) {
        return new ILocation() {
            @Override
            public double getLongitude() {
                return Double.parseDouble(lon);
            }

            @Override
            public double getLatitude() {
                return Double.parseDouble(lat);
            }

            @Override
            public LocalDateTime getTimestamp() {
                return LocalDateTime.parse(timestamp);
            }
        };
    }
}
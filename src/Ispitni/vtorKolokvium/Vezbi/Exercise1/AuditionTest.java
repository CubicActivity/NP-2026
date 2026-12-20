//package Ispitni.vtorKolokvium.Vezbi.Exercise1;

import java.util.*;


class Participant{
    private String city, code, name;
    private int age;

    public Participant(String city, String code, String name, int age){
        this.city = city;
        this.code = code;
        this.name = name;
        this.age = age;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    @Override
    public String toString() {
        return code + ' ' + name + ' ' + age;
    }
}

class Audition{
    Map<String, Map<String, Participant>> participants; // Each city has a map of codes and said participants O(1) lookup time
    public Audition() {
        this.participants = new HashMap<>(); //TreeMap is O(log n), not O(1) like HashMap
    }

    public void addParticpant(String city, String code, String name, int age) {
        // computeIfAbsent just returns the city's Map<String, Participant> that's why putIfAbsent works afterwards
        participants.computeIfAbsent(city, k -> new HashMap<>()).putIfAbsent(code, new Participant(city, code, name, age));
    }

    public void listByCity(String city){
        // getOrDefault returns an emptyMap in case the city has no participants and throws NullPointerException for .values()
        participants.getOrDefault(city, Collections.emptyMap()).values().stream().sorted(Comparator.comparing(Participant::getName).thenComparingInt(Participant::getAge)).forEach(System.out::println);
    }

}

public class AuditionTest {
    public static void main(String[] args) {
        Audition audition = new Audition();
        List<String> cities = new ArrayList<String>();
        Scanner scanner = new Scanner(System.in);
        while (scanner.hasNextLine()) {
            String line = scanner.nextLine();
            String[] parts = line.split(";");
            if (parts.length > 1) {
                audition.addParticpant(parts[0], parts[1], parts[2],
                        Integer.parseInt(parts[3]));
            } else {
                cities.add(line);
            }
        }
        for (String city : cities) {
            System.out.printf("+++++ %s +++++\n", city);
            audition.listByCity(city);
        }
        scanner.close();
    }
}
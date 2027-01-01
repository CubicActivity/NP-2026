package Ispitni.vtorKolokvium.Vezbi.Exercise21;

import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public class PhoneBookTest {

    public static void main(String[] args) {
        PhoneBook phoneBook = new PhoneBook();
        Scanner scanner = new Scanner(System.in);
        int n = scanner.nextInt();
        scanner.nextLine();
        for (int i = 0; i < n; ++i) {
            String line = scanner.nextLine();
            String[] parts = line.split(":");
            try {
                phoneBook.addContact(parts[0], parts[1]);
            } catch (DuplicateNumberException e) {
                System.out.println(e.getMessage());
            }
        }
        while (scanner.hasNextLine()) {
            String line = scanner.nextLine();
            System.out.println(line);
            String[] parts = line.split(":");
            if (parts[0].equals("NUM")) {
                phoneBook.contactsByNumber(parts[1]);
            } else {
                phoneBook.contactsByName(parts[1]);
            }
        }
    }

}

// Вашиот код овде

class DuplicateNumberException extends Exception {
    public DuplicateNumberException(String number) {
        super("Duplicate number: " + number);
    }
}

class Contact implements Comparable<Contact> {
    private static final Comparator<Contact> BY_NAME_THEN_NUMBER =
            Comparator.comparing(Contact::getName).thenComparing(Contact::getNumber);

    private final String name;
    private final String number;

    public Contact(String name, String number) {
        this.name = name;
        this.number = number;
    }

    public String getName() {
        return name;
    }

    public String getNumber() {
        return number;
    }

    @Override
    public int compareTo(Contact other) {
        return BY_NAME_THEN_NUMBER.compare(this, other);
    }

    @Override
    public String toString() {
        return name + " " + number;
    }
}

class PhoneBook {
    private static final int MIN_PART_LENGTH = 3;

    private final Set<String> numbers = new HashSet<>();
    private final Map<String, Set<Contact>> byName = new HashMap<>();
    private final Map<String, Set<Contact>> byNumberPart = new HashMap<>();

    public void addContact(String name, String number) throws DuplicateNumberException {
        if (!numbers.add(number)) {
            throw new DuplicateNumberException(number);
        }
        Contact contact = new Contact(name, number);
        byName.computeIfAbsent(name, key -> new TreeSet<>()).add(contact);
        numberParts(number)
                .forEach(part -> byNumberPart.computeIfAbsent(part, key -> new TreeSet<>()).add(contact));
    }

    public void contactsByNumber(String number) {
        print(byNumberPart.getOrDefault(number, Collections.emptySet()));
    }

    public void contactsByName(String name) {
        print(byName.getOrDefault(name, Collections.emptySet()));
    }

    private static Stream<String> numberParts(String number) {
        return IntStream.rangeClosed(0, number.length() - MIN_PART_LENGTH)
                .boxed()
                .flatMap(start -> IntStream.rangeClosed(start + MIN_PART_LENGTH, number.length())
                        .mapToObj(end -> number.substring(start, end)));
    }

    private static void print(Set<Contact> contacts) {
        if (contacts.isEmpty()) {
            System.out.println("NOT FOUND");
        }
        contacts.forEach(System.out::println);
    }
}
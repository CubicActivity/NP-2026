package Ispitni.vtorKolokvium.Vezbi.Exercise27;

import java.util.*;
import java.util.stream.Collectors;

public class NamesTest {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        int n = scanner.nextInt();
        scanner.nextLine();
        Names names = new Names();
        for (int i = 0; i < n; ++i) {
            String name = scanner.nextLine();
            names.addName(name);
        }
        n = scanner.nextInt();
        System.out.printf("===== PRINT NAMES APPEARING AT LEAST %d TIMES =====\n", n);
        names.printN(n);
        System.out.println("===== FIND NAME =====");
        int len = scanner.nextInt();
        int index = scanner.nextInt();
        System.out.println(names.findName(len, index));
        scanner.close();

    }
}

// vashiot kod ovde

class Names {
    private final Map<String, Integer> counts = new TreeMap<>();

    public void addName(String name) {
        counts.merge(name, 1, Integer::sum);
    }

    public void printN(int n) {
        counts.entrySet().stream()
                .filter(entry -> entry.getValue() >= n)
                .forEach(entry -> System.out.printf("%s (%d) %d\n",
                        entry.getKey(), entry.getValue(), uniqueLetters(entry.getKey())));
    }

    public String findName(int len, int x) {
        List<String> names = counts.keySet().stream()
                .filter(name -> name.length() < len)
                .collect(Collectors.toList());
        return names.get(x % names.size());
    }

    private static long uniqueLetters(String name) {
        return name.toLowerCase().chars().distinct().count();
    }
}
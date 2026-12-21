package Ispitni.vtorKolokvium.Vezbi.Exercise4;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;


class File implements Comparable<File> {
    char folder;
    String name;
    int size;
    LocalDateTime createdAt;

    File(char folder, String name, int size, LocalDateTime createdAt) {
        this.folder = folder;
        this.name = name;
        this.size = size;
        this.createdAt = createdAt;
    }

    public int getSize() {
        return size;
    }

    /*
    Датотеките во секој фолдер се подредени според датумот на креирање
    во растечки редослед, потоа според името лексикографски и
    на крај според големината
    */
    @Override
    public int compareTo(File other) {
        int c = createdAt.compareTo(other.createdAt);
        if (c != 0) return c; // if not same createdAt
        c = name.compareTo(other.name);
        if (c != 0) return c; //if not same name
        return Integer.compare(size, other.size); // by size
    }

    @Override
    public String toString() {
        return String.format("%-10s %5dB %s", name, size, createdAt);
    }
}

class FileSystem {
    List<File> files = new ArrayList<>();

    public void addFile(char folder, String name, int size, LocalDateTime createdAt) {
        files.add(new File(folder, name, size, createdAt));
    }

    public List<File> findAllHiddenFilesWithSizeLessThen(int size) {
        return files.stream()
                .filter(f -> f.name.startsWith(".") && f.size < size)
                .sorted(Comparator.comparing((File f) -> f.folder)       // sorted by folder lexicographically
                        .thenComparing(Comparator.naturalOrder())) // Comparator.naturalOrder() is the File's own compareTo method
                .collect(Collectors.toList());
    }

    public int totalSizeOfFilesFromFolders(List<Character> folders) {
        return files.stream().filter(f -> folders.contains(f.folder)).mapToInt(File::getSize).sum();
    }

    public Map<Integer, Set<File>> byYear() {
        return files.stream().collect(Collectors.groupingBy(f -> f.createdAt.getYear(), Collectors.toSet()));
    }

    public Map<String, Long> sizeByMonthAndDay() {
        return files.stream().collect(Collectors.groupingBy(f -> f.createdAt.getMonth() + "-" + f.createdAt.getDayOfMonth(), Collectors.summingLong(File::getSize)));
    }
}

/**
 * Partial exam II 2016/2017
 */
public class FileSystemTest {
    public static void main(String[] args) {
        FileSystem fileSystem = new FileSystem();
        Scanner scanner = new Scanner(System.in);
        int n = scanner.nextInt();
        scanner.nextLine();
        for (int i = 0; i < n; i++) {
            String line = scanner.nextLine();
            String[] parts = line.split(":");
            fileSystem.addFile(parts[0].charAt(0), parts[1],
                    Integer.parseInt(parts[2]),
                    LocalDateTime.of(2016, 12, 29, 0, 0, 0).minusDays(Integer.parseInt(parts[3]))
            );
        }
        int action = scanner.nextInt();
        if (action == 0) {
            scanner.nextLine();
            int size = scanner.nextInt();
            System.out.println("== Find all hidden files with size less then " + size);
            List<File> files = fileSystem.findAllHiddenFilesWithSizeLessThen(size);
            files.forEach(System.out::println);
        } else if (action == 1) {
            scanner.nextLine();
            String[] parts = scanner.nextLine().split(":");
            System.out.println("== Total size of files from folders: " + Arrays.toString(parts));
            int totalSize = fileSystem.totalSizeOfFilesFromFolders(Arrays.stream(parts)
                    .map(s -> s.charAt(0))
                    .collect(Collectors.toList()));
            System.out.println(totalSize);
        } else if (action == 2) {
            System.out.println("== Files by year");
            Map<Integer, Set<File>> byYear = fileSystem.byYear();
            byYear.keySet().stream().sorted()
                    .forEach(key -> {
                        System.out.printf("Year: %d\n", key);
                        Set<File> files = byYear.get(key);
                        files.stream()
                                .sorted()
                                .forEach(System.out::println);
                    });
        } else if (action == 3) {
            System.out.println("== Size by month and day");
            Map<String, Long> byMonthAndDay = fileSystem.sizeByMonthAndDay();
            byMonthAndDay.keySet().stream().sorted()
                    .forEach(key -> System.out.printf("%s -> %d\n", key, byMonthAndDay.get(key)));
        }
        scanner.close();
    }
}

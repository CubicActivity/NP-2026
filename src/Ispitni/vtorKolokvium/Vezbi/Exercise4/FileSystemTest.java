package Ispitni.vtorKolokvium.Vezbi.Exercise4;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;


class File implements Comparable<File> {
    private String name;
    private Integer size;
    private LocalDateTime creationTime;

    public File(String name, Integer size, LocalDateTime creationTime) {
        this.name = name;
        this.size = size;
        this.creationTime = creationTime;
    }

    public String getName() {
        return name;
    }

    public Integer getSize() {
        return size;
    }

    public LocalDateTime getCreationTime() {
        return creationTime;
    }

    public boolean isHidden() {
        return name.startsWith(".");
    }

    @Override
    public int compareTo(File other) {
        return Comparator.comparing(File::getCreationTime)
                .thenComparing(File::getName)
                .thenComparingInt(File::getSize)
                .compare(this, other);
    }

    @Override
    public String toString() {
        return String.format("%-10s %5dB %s", name, size, creationTime);
    }
}


class FileSystem {
    // folder name -> files in that folder, kept sorted by File.compareTo
    private Map<Character, Set<File>> folders;

    public FileSystem() {
        folders = new TreeMap<>();
    }

    public void addFile(char folder, String name, int size, LocalDateTime createdAt) {
        folders.computeIfAbsent(folder, k -> new TreeSet<>())
                .add(new File(name, size, createdAt));
    }

    private java.util.stream.Stream<File> allFiles() {
        return folders.values().stream().flatMap(Set::stream);
    }

    public List<File> findAllHiddenFilesWithSizeLessThen(int size) {
        return allFiles()
                .filter(f -> f.isHidden() && f.getSize() < size)
                .collect(Collectors.toList());
    }

    public int totalSizeOfFilesFromFolders(List<Character> folderNames) {
        return folderNames.stream()
                .filter(folders::containsKey)
                .flatMap(name -> folders.get(name).stream())
                .mapToInt(File::getSize)
                .sum();
    }

    public Map<Integer, Set<File>> byYear() {
        return allFiles()
                .collect(Collectors.groupingBy(
                        f -> f.getCreationTime().getYear(),
                        TreeMap::new,
                        Collectors.toCollection(TreeSet::new)));
    }

    public Map<String, Long> sizeByMonthAndDay() {
        return allFiles()
                .collect(Collectors.groupingBy(
                        f -> f.getCreationTime().getMonth() + "-" + f.getCreationTime().getDayOfMonth(),
                        TreeMap::new,
                        Collectors.summingLong(File::getSize)));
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

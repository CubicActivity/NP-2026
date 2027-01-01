//package Ispitni.vtorKolokvium.Vezbi.Exercise26;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * January 2016 Exam problem 1
 */
public class StudentRecordsTest {
    public static void main(String[] args) {
        System.out.println("=== READING RECORDS ===");
        StudentRecords studentRecords = new StudentRecords();
        int total = studentRecords.readRecords(System.in);
        System.out.printf("Total records: %d\n", total);
        System.out.println("=== WRITING TABLE ===");
        studentRecords.writeTable(System.out);
        System.out.println("=== WRITING DISTRIBUTION ===");
        studentRecords.writeDistribution(System.out);
    }
}

// your code here

class StudentRecord implements Comparable<StudentRecord> {
    private static final Comparator<StudentRecord> BY_AVERAGE_THEN_CODE =
            Comparator.comparingDouble(StudentRecord::getAverage).reversed()
                    .thenComparing(StudentRecord::getCode);

    private final String code;
    private final String major;
    private final List<Integer> grades;
    private final double average;

    public StudentRecord(String code, String major, List<Integer> grades) {
        this.code = code;
        this.major = major;
        this.grades = grades;
        this.average = grades.stream().mapToInt(Integer::intValue).average().orElse(0);
    }

    public static StudentRecord parse(String line) {
        String[] parts = line.split("\\s+");
        List<Integer> grades = Arrays.stream(parts)
                .skip(2)
                .map(Integer::parseInt)
                .collect(Collectors.toList());
        return new StudentRecord(parts[0], parts[1], grades);
    }

    public String getCode() {
        return code;
    }

    public String getMajor() {
        return major;
    }

    public List<Integer> getGrades() {
        return grades;
    }

    public double getAverage() {
        return average;
    }

    @Override
    public int compareTo(StudentRecord other) {
        return BY_AVERAGE_THEN_CODE.compare(this, other);
    }

    @Override
    public String toString() {
        return String.format("%s %.2f", code, average);
    }
}

class GradeDistribution {
    private final String major;
    private final Map<Integer, Integer> countByGrade;

    public GradeDistribution(String major, Collection<StudentRecord> records) {
        this.major = major;
        this.countByGrade = records.stream()
                .flatMap(record -> record.getGrades().stream())
                .collect(Collectors.toMap(grade -> grade, grade -> 1, Integer::sum));
    }

    public String getMajor() {
        return major;
    }

    public int getCount(int grade) {
        return countByGrade.getOrDefault(grade, 0);
    }

    private String formatGrade(int grade) {
        int count = getCount(grade);
        String stars = "*".repeat((count + 9) / 10);
        return String.format("%2d | %s(%d)", grade, stars, count);
    }

    @Override
    public String toString() {
        return IntStream.rangeClosed(6, 10)
                .mapToObj(this::formatGrade)
                .collect(Collectors.joining("\n", major + "\n", ""));
    }
}

class StudentRecords {
    private final Map<String, Set<StudentRecord>> recordsByMajor = new TreeMap<>();

    public StudentRecords() {
    }

    public int readRecords(InputStream inputStream) {
        List<StudentRecord> records = new BufferedReader(new InputStreamReader(inputStream)).lines()
                .map(String::trim)
                .filter(line -> !line.isEmpty())
                .map(StudentRecord::parse)
                .collect(Collectors.toList());

        records.forEach(record -> recordsByMajor
                .computeIfAbsent(record.getMajor(), key -> new TreeSet<>())
                .add(record));
        return records.size();
    }

    public void writeTable(OutputStream outputStream) {
        PrintWriter writer = new PrintWriter(outputStream);
        recordsByMajor.forEach((major, records) -> {
            writer.println(major);
            records.forEach(writer::println);
        });
        writer.flush();
    }

    public void writeDistribution(OutputStream outputStream) {
        PrintWriter writer = new PrintWriter(outputStream);
        recordsByMajor.entrySet().stream()
                .map(entry -> new GradeDistribution(entry.getKey(), entry.getValue()))
                .sorted(Comparator.comparingInt((GradeDistribution distribution) -> distribution.getCount(10))
                        .reversed()
                        .thenComparing(GradeDistribution::getMajor))
                .forEach(writer::println);
        writer.flush();
    }
}
package Ispitni.vtorKolokvium.Vezbi.Exercise23;

import java.util.*;
import java.util.stream.Collectors;

class Student {
    private static final int TOTAL_LABS = 10;
    private static final int MAX_ABSENCES = 2;

    private final String index;
    private final List<Integer> points;

    public Student(String index, List<Integer> points) {
        this.index = index;
        this.points = points;
    }

    public String getIndex() {
        return index;
    }

    public double getSummaryPoints() {
        return points.stream().mapToInt(Integer::intValue).sum() / (double) TOTAL_LABS;
    }

    public boolean hasSignature() {
        return TOTAL_LABS - points.size() <= MAX_ABSENCES;
    }

    public int getYear() {
        return 20 - Integer.parseInt(index.substring(0, 2));
    }

    @Override
    public String toString() {
        return String.format("%s %s %.2f", index, hasSignature() ? "YES" : "NO", getSummaryPoints());
    }
}

class LabExercises {
    private final List<Student> students = new ArrayList<>();

    public void addStudent(Student student) {
        students.add(student);
    }

    public void printByAveragePoints(boolean ascending, int n) {
        Comparator<Student> comparator = Comparator.comparingDouble(Student::getSummaryPoints)
                .thenComparing(Student::getIndex);

        students.stream()
                .sorted(ascending ? comparator : comparator.reversed())
                .limit(n)
                .forEach(System.out::println);
    }

    public List<Student> failedStudents() {
        return students.stream()
                .filter(student -> !student.hasSignature())
                .sorted(Comparator.comparing(Student::getIndex)
                        .thenComparingDouble(Student::getSummaryPoints))
                .collect(Collectors.toList());
    }

    public Map<Integer, Double> getStatisticsByYear() {
        return students.stream()
                .filter(Student::hasSignature)
                .collect(Collectors.groupingBy(
                        Student::getYear,
                        TreeMap::new,
                        Collectors.averagingDouble(Student::getSummaryPoints)));
    }
}

public class LabExercisesTest {

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        LabExercises labExercises = new LabExercises();
        while (sc.hasNextLine()) {
            String input = sc.nextLine();
            String[] parts = input.split("\\s+");
            String index = parts[0];
            List<Integer> points = Arrays.stream(parts).skip(1)
                    .mapToInt(Integer::parseInt)
                    .boxed()
                    .collect(Collectors.toList());

            labExercises.addStudent(new Student(index, points));
        }

        System.out.println("===printByAveragePoints (ascending)===");
        labExercises.printByAveragePoints(true, 100);
        System.out.println("===printByAveragePoints (descending)===");
        labExercises.printByAveragePoints(false, 100);
        System.out.println("===failed students===");
        labExercises.failedStudents().forEach(System.out::println);
        System.out.println("===statistics by year");
        labExercises.getStatisticsByYear().entrySet().stream()
                .map(entry -> String.format("%d : %.2f", entry.getKey(), entry.getValue()))
                .forEach(System.out::println);

    }
}
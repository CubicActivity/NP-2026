package Ispitni.vtorKolokvium.Vezbi.Exercise28;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

class OperationNotAllowedException extends Exception {
    public OperationNotAllowedException(String message) {
        super(message);
    }
}

class Student {
    private static final int TERMS_PER_YEAR = 2;
    private static final int MAX_GRADES_PER_TERM = 3;
    private static final double DEFAULT_AVERAGE = 5.0;

    private final String id;
    private final int yearsOfStudies;
    private final Map<Integer, List<Integer>> gradesByTerm;
    private final Set<String> courses = new TreeSet<>();

    public Student(String id, int yearsOfStudies) {
        this.id = id;
        this.yearsOfStudies = yearsOfStudies;
        this.gradesByTerm = IntStream.rangeClosed(1, yearsOfStudies * TERMS_PER_YEAR)
                .boxed()
                .collect(Collectors.toMap(Function.identity(), term -> new ArrayList<>(), (a, b) -> a, TreeMap::new));
    }

    public String getId() {
        return id;
    }

    public void addGrade(int term, String courseName, int grade) throws OperationNotAllowedException {
        if (!gradesByTerm.containsKey(term)) {
            throw new OperationNotAllowedException(
                    String.format("Term %d is not possible for student with ID %s", term, id));
        }
        List<Integer> grades = gradesByTerm.get(term);
        if (grades.size() == MAX_GRADES_PER_TERM) {
            throw new OperationNotAllowedException(
                    String.format("Student %s already has %d grades in term %d", id, MAX_GRADES_PER_TERM, term));
        }
        grades.add(grade);
        courses.add(courseName);
    }

    public int getCoursesPassed() {
        return gradesByTerm.values().stream().mapToInt(List::size).sum();
    }

    public double getAverageGrade() {
        return average(gradesByTerm.values().stream().flatMap(List::stream).collect(Collectors.toList()));
    }

    public boolean hasGraduated() {
        return getCoursesPassed() == gradesByTerm.size() * MAX_GRADES_PER_TERM;
    }

    public String getGraduationLog() {
        return String.format("Student with ID %s graduated with average grade %.2f in %d years.",
                id, getAverageGrade(), yearsOfStudies);
    }

    public String getDetailedReport() {
        String terms = gradesByTerm.entrySet().stream()
                .map(entry -> String.format("Term %d\nCourses: %d\nAverage grade for term: %.2f\n",
                        entry.getKey(), entry.getValue().size(), average(entry.getValue())))
                .collect(Collectors.joining());
        return String.format("Student: %s\n%sAverage grade: %.2f\nCourses attended: %s",
                id, terms, getAverageGrade(), String.join(",", courses));
    }

    private static double average(List<Integer> grades) {
        return grades.stream().mapToInt(Integer::intValue).average().orElse(DEFAULT_AVERAGE);
    }

    @Override
    public String toString() {
        return String.format("Student: %s Courses passed: %d Average grade: %.2f",
                id, getCoursesPassed(), getAverageGrade());
    }
}

class Course {
    private final String name;
    private final IntSummaryStatistics grades = new IntSummaryStatistics();

    public Course(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public void addGrade(int grade) {
        grades.accept(grade);
    }

    public long getStudentsCount() {
        return grades.getCount();
    }

    public double getAverageGrade() {
        return grades.getAverage();
    }

    @Override
    public String toString() {
        return String.format("%s %d %.2f", name, getStudentsCount(), getAverageGrade());
    }
}

class Faculty {
    private static final Comparator<Student> BEST_STUDENTS_FIRST =
            Comparator.comparingInt(Student::getCoursesPassed)
                    .thenComparingDouble(Student::getAverageGrade)
                    .thenComparing(Student::getId)
                    .reversed();

    private static final Comparator<Course> BY_STUDENTS_COUNT =
            Comparator.comparingLong(Course::getStudentsCount)
                    .thenComparingDouble(Course::getAverageGrade)
                    .thenComparing(Course::getName);

    private final Map<String, Student> studentsById;
    private final Map<String, Course> coursesByName;
    private final List<String> logs;

    public Faculty() {
        studentsById = new HashMap<>();
        coursesByName = new HashMap<>();
        logs = new ArrayList<>();
    }

    void addStudent(String id, int yearsOfStudies) {
        studentsById.put(id, new Student(id, yearsOfStudies));
    }

    void addGradeToStudent(String studentId, int term, String courseName, int grade) throws OperationNotAllowedException {
        Student student = studentsById.get(studentId);
        student.addGrade(term, courseName, grade);
        coursesByName.computeIfAbsent(courseName, Course::new).addGrade(grade);

        if (student.hasGraduated()) {
            logs.add(student.getGraduationLog());
            studentsById.remove(studentId);
        }
    }

    String getFacultyLogs() {
        return String.join("\n", logs);
    }

    String getDetailedReportForStudent(String id) {
        return studentsById.get(id).getDetailedReport();
    }

    void printFirstNStudents(int n) {
        studentsById.values().stream()
                .collect(Collectors.toCollection(() -> new TreeSet<>(BEST_STUDENTS_FIRST)))
                .stream()
                .limit(n)
                .forEach(System.out::println);
    }

    void printCourses() {
        coursesByName.values().stream()
                .collect(Collectors.toCollection(() -> new TreeSet<>(BY_STUDENTS_COUNT)))
                .forEach(System.out::println);
    }
}

public class FacultyTest {

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int testCase = sc.nextInt();

        if (testCase == 1) {
            System.out.println("TESTING addStudent AND printFirstNStudents");
            Faculty faculty = new Faculty();
            for (int i = 0; i < 10; i++) {
                faculty.addStudent("student" + i, (i % 2 == 0) ? 3 : 4);
            }
            faculty.printFirstNStudents(10);

        } else if (testCase == 2) {
            System.out.println("TESTING addGrade and exception");
            Faculty faculty = new Faculty();
            faculty.addStudent("123", 3);
            faculty.addStudent("1234", 4);
            try {
                faculty.addGradeToStudent("123", 7, "NP", 10);
            } catch (OperationNotAllowedException e) {
                System.out.println(e.getMessage());
            }
            try {
                faculty.addGradeToStudent("1234", 9, "NP", 8);
            } catch (OperationNotAllowedException e) {
                System.out.println(e.getMessage());
            }
        } else if (testCase == 3) {
            System.out.println("TESTING addGrade and exception");
            Faculty faculty = new Faculty();
            faculty.addStudent("123", 3);
            faculty.addStudent("1234", 4);
            for (int i = 0; i < 4; i++) {
                try {
                    faculty.addGradeToStudent("123", 1, "course" + i, 10);
                } catch (OperationNotAllowedException e) {
                    System.out.println(e.getMessage());
                }
            }
            for (int i = 0; i < 4; i++) {
                try {
                    faculty.addGradeToStudent("1234", 1, "course" + i, 10);
                } catch (OperationNotAllowedException e) {
                    System.out.println(e.getMessage());
                }
            }
        } else if (testCase == 4) {
            System.out.println("Testing addGrade for graduation");
            Faculty faculty = new Faculty();
            faculty.addStudent("123", 3);
            faculty.addStudent("1234", 4);
            int counter = 1;
            for (int i = 1; i <= 6; i++) {
                for (int j = 1; j <= 3; j++) {
                    try {
                        faculty.addGradeToStudent("123", i, "course" + counter, (i % 2 == 0) ? 7 : 8);
                    } catch (OperationNotAllowedException e) {
                        System.out.println(e.getMessage());
                    }
                    ++counter;
                }
            }
            counter = 1;
            for (int i = 1; i <= 8; i++) {
                for (int j = 1; j <= 3; j++) {
                    try {
                        faculty.addGradeToStudent("1234", i, "course" + counter, (j % 2 == 0) ? 7 : 10);
                    } catch (OperationNotAllowedException e) {
                        System.out.println(e.getMessage());
                    }
                    ++counter;
                }
            }
            System.out.println("LOGS");
            System.out.println(faculty.getFacultyLogs());
            System.out.println("PRINT STUDENTS (there shouldn't be anything after this line!");
            faculty.printFirstNStudents(2);
        } else if (testCase == 5 || testCase == 6 || testCase == 7) {
            System.out.println("Testing addGrade and printFirstNStudents (not graduated student)");
            Faculty faculty = new Faculty();
            for (int i = 1; i <= 10; i++) {
                faculty.addStudent("student" + i, ((i % 2) == 1 ? 3 : 4));
                int courseCounter = 1;
                for (int j = 1; j < ((i % 2 == 1) ? 6 : 8); j++) {
                    for (int k = 1; k <= ((j % 2 == 1) ? 3 : 2); k++) {
                        try {
                            faculty.addGradeToStudent("student" + i, j, ("course" + courseCounter), i % 5 + 6);
                        } catch (OperationNotAllowedException e) {
                            System.out.println(e.getMessage());
                        }
                        ++courseCounter;
                    }
                }
            }
            if (testCase == 5)
                faculty.printFirstNStudents(10);
            else if (testCase == 6)
                faculty.printFirstNStudents(3);
            else
                faculty.printFirstNStudents(20);
        } else if (testCase == 8 || testCase == 9) {
            System.out.println("TESTING DETAILED REPORT");
            Faculty faculty = new Faculty();
            faculty.addStudent("student1", ((testCase == 8) ? 3 : 4));
            int grade = 6;
            int counterCounter = 1;
            for (int i = 1; i < ((testCase == 8) ? 6 : 8); i++) {
                for (int j = 1; j < 3; j++) {
                    try {
                        faculty.addGradeToStudent("student1", i, "course" + counterCounter, grade);
                    } catch (OperationNotAllowedException e) {
                        e.printStackTrace();
                    }
                    grade++;
                    if (grade == 10)
                        grade = 5;
                    ++counterCounter;
                }
            }
            System.out.println(faculty.getDetailedReportForStudent("student1"));
        } else if (testCase==10) {
            System.out.println("TESTING PRINT COURSES");
            Faculty faculty = new Faculty();
            for (int i = 1; i <= 10; i++) {
                faculty.addStudent("student" + i, ((i % 2) == 1 ? 3 : 4));
                int courseCounter = 1;
                for (int j = 1; j < ((i % 2 == 1) ? 6 : 8); j++) {
                    for (int k = 1; k <= ((j % 2 == 1) ? 3 : 2); k++) {
                        int grade = sc.nextInt();
                        try {
                            faculty.addGradeToStudent("student" + i, j, ("course" + courseCounter), grade);
                        } catch (OperationNotAllowedException e) {
                            System.out.println(e.getMessage());
                        }
                        ++courseCounter;
                    }
                }
            }
            faculty.printCourses();
        } else if (testCase==11) {
            System.out.println("INTEGRATION TEST");
            Faculty faculty = new Faculty();
            for (int i = 1; i <= 10; i++) {
                faculty.addStudent("student" + i, ((i % 2) == 1 ? 3 : 4));
                int courseCounter = 1;
                for (int j = 1; j <= ((i % 2 == 1) ? 6 : 8); j++) {
                    for (int k = 1; k <= ((j % 2 == 1) ? 2 : 3); k++) {
                        int grade = sc.nextInt();
                        try {
                            faculty.addGradeToStudent("student" + i, j, ("course" + courseCounter), grade);
                        } catch (OperationNotAllowedException e) {
                            System.out.println(e.getMessage());
                        }
                        ++courseCounter;
                    }
                }

            }

            for (int i=11;i<15;i++) {
                faculty.addStudent("student" + i, ((i % 2) == 1 ? 3 : 4));
                int courseCounter = 1;
                for (int j = 1; j <= ((i % 2 == 1) ? 6 : 8); j++) {
                    for (int k = 1; k <= 3; k++) {
                        int grade = sc.nextInt();
                        try {
                            faculty.addGradeToStudent("student" + i, j, ("course" + courseCounter), grade);
                        } catch (OperationNotAllowedException e) {
                            System.out.println(e.getMessage());
                        }
                        ++courseCounter;
                    }
                }
            }
            System.out.println("LOGS");
            System.out.println(faculty.getFacultyLogs());
            System.out.println("DETAILED REPORT FOR STUDENT");
            System.out.println(faculty.getDetailedReportForStudent("student2"));
            try {
                System.out.println(faculty.getDetailedReportForStudent("student11"));
                System.out.println("The graduated students should be deleted!!!");
            } catch (NullPointerException e) {
                System.out.println("The graduated students are really deleted");
            }
            System.out.println("FIRST N STUDENTS");
            faculty.printFirstNStudents(10);
            System.out.println("COURSES");
            faculty.printCourses();
        }
    }
}
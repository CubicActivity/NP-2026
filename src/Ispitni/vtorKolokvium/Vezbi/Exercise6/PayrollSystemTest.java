//package Ispitni.vtorKolokvium.Vezbi.Exercise6;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.util.*;
import java.util.stream.Collectors;

abstract class Employee implements Comparable<Employee> {
    protected final String id;
    protected final String level;
    protected final double rate;

    Employee(String id, String level, double rate) {
        this.id = id;
        this.level = level;
        this.rate = rate;
    }

    abstract double calculateSalary();

    String getLevel() {
        return level;
    }

    @Override
    public int compareTo(Employee other) {
        int result = Double.compare(other.calculateSalary(), calculateSalary()); // опаѓачки
        if (result == 0) {
            result = level.compareTo(other.level);
        }
        if (result == 0) {
            result = id.compareTo(other.id); // за TreeSet да не исфрли вработен со иста плата
        }
        return result;
    }

    @Override
    public String toString() {
        return String.format(Locale.US, "Employee ID: %s Level: %s Salary: %.2f",
                id, level, calculateSalary());
    }
}

class HourlyEmployee extends Employee {
    private static final double REGULAR_LIMIT = 40;
    private static final double OVERTIME_COEFFICIENT = 1.5;

    private final double regularHours;
    private final double overtimeHours;

    HourlyEmployee(String id, String level, double rate, double hours) {
        super(id, level, rate);
        this.regularHours = Math.min(hours, REGULAR_LIMIT);
        this.overtimeHours = Math.max(hours - REGULAR_LIMIT, 0);
    }

    @Override
    double calculateSalary() {
        return regularHours * rate + overtimeHours * rate * OVERTIME_COEFFICIENT;
    }

    @Override
    public String toString() {
        return super.toString() + String.format(Locale.US,
                " Regular hours: %.2f Overtime hours: %.2f", regularHours, overtimeHours);
    }
}

class FreelanceEmployee extends Employee {
    private final List<Integer> ticketPoints;

    FreelanceEmployee(String id, String level, double rate, List<Integer> ticketPoints) {
        super(id, level, rate);
        this.ticketPoints = ticketPoints;
    }

    private int totalPoints() {
        return ticketPoints.stream().mapToInt(Integer::intValue).sum();
    }

    @Override
    double calculateSalary() {
        return totalPoints() * rate;
    }

    @Override
    public String toString() {
        return super.toString() + String.format(" Tickets count: %d Tickets points: %d",
                ticketPoints.size(), totalPoints());
    }
}

class PayrollSystem {
    private final Map<String, Double> hourlyRateByLevel;
    private final Map<String, Double> ticketRateByLevel;
    private final List<Employee> employees = new ArrayList<>();

    PayrollSystem(Map<String, Double> hourlyRateByLevel, Map<String, Double> ticketRateByLevel) {
        this.hourlyRateByLevel = hourlyRateByLevel;
        this.ticketRateByLevel = ticketRateByLevel;
    }

    void readEmployees(InputStream is) {
        new BufferedReader(new InputStreamReader(is)).lines()
                .map(String::trim)
                .filter(line -> !line.isEmpty())
                .map(this::parseEmployee)
                .forEach(employees::add);
    }

    private Employee parseEmployee(String line) {
        String[] parts = line.split(";");
        String id = parts[1];
        String level = parts[2];

        if (parts[0].equals("H")) {
            return new HourlyEmployee(id, level, hourlyRateByLevel.get(level),
                    Double.parseDouble(parts[3]));
        }
        List<Integer> points = Arrays.stream(parts)
                .skip(3)
                .map(Integer::parseInt)
                .collect(Collectors.toList());
        return new FreelanceEmployee(id, level, ticketRateByLevel.get(level), points);
    }

    // os не се користи: печатењето го прави main врз основа на вратената мапа
    Map<String, Set<Employee>> printEmployeesByLevels(OutputStream os, Set<String> levels) {
        return employees.stream()
                .filter(employee -> levels.contains(employee.getLevel()))
                .collect(Collectors.groupingBy(
                        Employee::getLevel,
                        TreeMap::new,
                        Collectors.toCollection(TreeSet::new)));
    }
}

public class PayrollSystemTest {

    public static void main(String[] args) {

        Map<String, Double> hourlyRateByLevel = new LinkedHashMap<>();
        Map<String, Double> ticketRateByLevel = new LinkedHashMap<>();
        for (int i = 1; i <= 10; i++) {
            hourlyRateByLevel.put("level" + i, 10 + i * 2.2);
            ticketRateByLevel.put("level" + i, 5 + i * 2.5);
        }

        PayrollSystem payrollSystem = new PayrollSystem(hourlyRateByLevel, ticketRateByLevel);

        System.out.println("READING OF THE EMPLOYEES DATA");
        payrollSystem.readEmployees(System.in);

        System.out.println("PRINTING EMPLOYEES BY LEVEL");
        Set<String> levels = new LinkedHashSet<>();
        for (int i = 5; i <= 10; i++) {
            levels.add("level" + i);
        }
        Map<String, Set<Employee>> result = payrollSystem.printEmployeesByLevels(System.out, levels);
        result.forEach((level, employees) -> {
            System.out.println("LEVEL: " + level);
            System.out.println("Employees: ");
            employees.forEach(System.out::println);
            System.out.println("------------");
        });
    }
}

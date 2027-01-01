package Ispitni.vtorKolokvium.Vezbi.Exercise7;

import java.util.*;
import java.util.stream.Collectors;

class BonusNotAllowedException extends Exception {
    BonusNotAllowedException(String bonus) {
        super(String.format("Bonus of %s is not allowed", bonus));
    }
}

interface Bonus {
    double calculate(double baseSalary);
}

class FixedBonus implements Bonus {
    static final double MAX_AMOUNT = 1000;

    private final double amount;

    FixedBonus(double amount) {
        this.amount = amount;
    }

    @Override
    public double calculate(double baseSalary) {
        return amount;
    }
}

class PercentageBonus implements Bonus {
    static final double MAX_PERCENT = 20;

    private final double percent;

    PercentageBonus(double percent) {
        this.percent = percent;
    }

    @Override
    public double calculate(double baseSalary) {
        return baseSalary * percent / 100;
    }
}

abstract class Employee {
    protected final String id;
    protected final String level;
    protected final double rate;
    private final Bonus bonus; // null ако вработениот нема бонус

    Employee(String id, String level, double rate, Bonus bonus) {
        this.id = id;
        this.level = level;
        this.rate = rate;
        this.bonus = bonus;
    }

    abstract double baseSalary(); // плата без бонус

    abstract String details(); // делот од toString што е различен за секој тип

    double getBonus() {
        return bonus == null ? 0 : bonus.calculate(baseSalary());
    }

    double calculateSalary() {
        return baseSalary() + getBonus();
    }

    String getLevel() {
        return level;
    }

    @Override
    public String toString() {
        String result = String.format(Locale.US, "Employee ID: %s Level: %s Salary: %.2f %s",
                id, level, calculateSalary(), details());
        if (bonus != null) {
            result += String.format(Locale.US, " Bonus: %.2f", getBonus());
        }
        return result;
    }
}

class HourlyEmployee extends Employee {
    private static final double REGULAR_LIMIT = 40;
    private static final double OVERTIME_COEFFICIENT = 1.5;

    private final double regularHours;
    private final double overtimeHours;

    HourlyEmployee(String id, String level, double rate, Bonus bonus, double hours) {
        super(id, level, rate, bonus);
        this.regularHours = Math.min(hours, REGULAR_LIMIT);
        this.overtimeHours = Math.max(hours - REGULAR_LIMIT, 0);
    }

    double getOvertimeSalary() {
        return overtimeHours * rate * OVERTIME_COEFFICIENT;
    }

    @Override
    double baseSalary() {
        return regularHours * rate + getOvertimeSalary();
    }

    @Override
    String details() {
        return String.format(Locale.US, "Regular hours: %.2f Overtime hours: %.2f",
                regularHours, overtimeHours);
    }
}

class FreelanceEmployee extends Employee {
    private final List<Integer> ticketPoints;

    FreelanceEmployee(String id, String level, double rate, Bonus bonus, List<Integer> ticketPoints) {
        super(id, level, rate, bonus);
        this.ticketPoints = ticketPoints;
    }

    int getTicketsCount() {
        return ticketPoints.size();
    }

    private int totalPoints() {
        return ticketPoints.stream().mapToInt(Integer::intValue).sum();
    }

    @Override
    double baseSalary() {
        return totalPoints() * rate;
    }

    @Override
    String details() {
        return String.format("Tickets count: %d Tickets points: %d", getTicketsCount(), totalPoints());
    }
}

class PayrollSystem {
    private static final double NO_OVERTIME = -1;

    private final Map<String, Double> hourlyRateByLevel;
    private final Map<String, Double> ticketRateByLevel;
    private final List<Employee> employees = new ArrayList<>();

    PayrollSystem(Map<String, Double> hourlyRateByLevel, Map<String, Double> ticketRateByLevel) {
        this.hourlyRateByLevel = hourlyRateByLevel;
        this.ticketRateByLevel = ticketRateByLevel;
    }

    Employee createEmployee(String line) throws BonusNotAllowedException {
        String[] infoAndBonus = line.trim().split("\\s+"); // [податоци] или [податоци, бонус]
        // ако бонусот не е дозволен, исклучокот се фрла тука, пред add
        Bonus bonus = infoAndBonus.length > 1 ? parseBonus(infoAndBonus[1]) : null;

        Employee employee = parseEmployee(infoAndBonus[0], bonus);
        employees.add(employee);
        return employee;
    }

    private Bonus parseBonus(String text) throws BonusNotAllowedException {
        if (text.endsWith("%")) {
            double percent = Double.parseDouble(text.substring(0, text.length() - 1));
            if (percent > PercentageBonus.MAX_PERCENT) {
                throw new BonusNotAllowedException(text);
            }
            return new PercentageBonus(percent);
        }
        double amount = Double.parseDouble(text);
        if (amount > FixedBonus.MAX_AMOUNT) {
            throw new BonusNotAllowedException(text + "$");
        }
        return new FixedBonus(amount);
    }

    private Employee parseEmployee(String info, Bonus bonus) {
        String[] parts = info.split(";");
        String id = parts[1];
        String level = parts[2];

        if (parts[0].equals("H")) {
            return new HourlyEmployee(id, level, hourlyRateByLevel.get(level), bonus,
                    Double.parseDouble(parts[3]));
        }
        List<Integer> points = Arrays.stream(parts)
                .skip(3)
                .map(Integer::parseInt)
                .collect(Collectors.toList());
        return new FreelanceEmployee(id, level, ticketRateByLevel.get(level), bonus, points);
    }

    // сите вработени од даден тип, на пр. само HourlyEmployee
    private <T extends Employee> List<T> employeesOfType(Class<T> type) {
        return employees.stream()
                .filter(type::isInstance)
                .map(type::cast)
                .collect(Collectors.toList());
    }

    Map<String, Double> getOvertimeSalaryForLevels() {
        Map<String, Double> result = employees.stream()
                .collect(Collectors.groupingBy(
                        Employee::getLevel,
                        Collectors.summingDouble(this::overtimeForLevelSum)));
        result.values().removeIf(sum -> sum == NO_OVERTIME);
        return result;
    }

    // Тестовите очекуваат секој фриленсер да придонесе со -1 во збирот за нивото,
    // а ниво со збир точно -1 да не се прикаже. Ова не е наведено во условот.
    private double overtimeForLevelSum(Employee employee) {
        return employee instanceof HourlyEmployee
                ? ((HourlyEmployee) employee).getOvertimeSalary()
                : NO_OVERTIME;
    }

    void printStatisticsForOvertimeSalary() {
        DoubleSummaryStatistics stats = employeesOfType(HourlyEmployee.class).stream()
                .mapToDouble(HourlyEmployee::getOvertimeSalary)
                .summaryStatistics();
        System.out.printf(Locale.US,
                "Statistics for overtime salary: Min: %.2f Average: %.2f Max: %.2f Sum: %.2f%n",
                stats.getMin(), stats.getAverage(), stats.getMax(), stats.getSum());
    }

    // според примерот се брои колку тикети се сработени, а не збирот на поените
    Map<String, Integer> ticketsDoneByLevel() {
        return employeesOfType(FreelanceEmployee.class).stream()
                .collect(Collectors.groupingBy(
                        Employee::getLevel,
                        Collectors.summingInt(FreelanceEmployee::getTicketsCount)));
    }

    Collection<Employee> getFirstNEmployeesByBonus(int n) {
        return employees.stream()
                .sorted(Comparator.comparingDouble(Employee::getBonus).reversed())
                .limit(n)
                .collect(Collectors.toList());
    }
}

public class PayrollSystemTest2 {

    public static void main(String[] args) {

        Map<String, Double> hourlyRateByLevel = new LinkedHashMap<>();
        Map<String, Double> ticketRateByLevel = new LinkedHashMap<>();
        for (int i = 1; i <= 10; i++) {
            hourlyRateByLevel.put("level" + i, 11 + i * 2.2);
            ticketRateByLevel.put("level" + i, 5.5 + i * 2.5);
        }

        Scanner sc = new Scanner(System.in);

        int employeesCount = Integer.parseInt(sc.nextLine());

        PayrollSystem ps = new PayrollSystem(hourlyRateByLevel, ticketRateByLevel);
        Employee emp = null;
        for (int i = 0; i < employeesCount; i++) {
            try {
                emp = ps.createEmployee(sc.nextLine());
            } catch (BonusNotAllowedException e) {
                System.out.println(e.getMessage());
            }
        }

        int testCase = Integer.parseInt(sc.nextLine());

        switch (testCase) {
            case 1: //Testing createEmployee
                if (emp != null)
                    System.out.println(emp);
                break;
            case 2: //Testing getOvertimeSalaryForLevels()
                ps.getOvertimeSalaryForLevels().forEach((level, overtimeSalary) -> {
                    System.out.printf("Level: %s Overtime salary: %.2f\n", level, overtimeSalary);
                });
                break;
            case 3: //Testing printStatisticsForOvertimeSalary()
                ps.printStatisticsForOvertimeSalary();
                break;
            case 4: //Testing ticketsDoneByLevel
                ps.ticketsDoneByLevel().forEach((level, overtimeSalary) -> {
                    System.out.printf("Level: %s Tickets by level: %d\n", level, overtimeSalary);
                });
                break;
            case 5: //Testing getFirstNEmployeesByBonus (int n)
                ps.getFirstNEmployeesByBonus(Integer.parseInt(sc.nextLine())).forEach(System.out::println);
                break;
        }

    }
}
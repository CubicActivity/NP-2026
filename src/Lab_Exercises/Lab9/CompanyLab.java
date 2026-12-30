//package Lab_Exercises.Lab9;
import java.util.*;

//Composite pattern
interface CompanyComponent {
    int getSalary();
    int countEmployees();
    void raiseSalary(int amount);
    void print(String indent);
}

class Employee implements CompanyComponent{
    private final String id;
    private final String name;
    private int salary;

    public Employee(String id, String name, int salary){
        this.id = id;
        this.name = name;
        this.salary = salary;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getSalary() {
        return salary;
    }

    @Override
    public int countEmployees() {
        return 1;
    }

    @Override
    public void raiseSalary(int amount) {
        this.salary += amount;
    }

    @Override
    public void print(String indent) {
        System.out.println(indent + id + " " + name + ": " + salary);
    }

    public void setSalary(int salary) {
        this.salary = salary;
    }
}

class Department implements CompanyComponent{
    private String id;
    private String name;
    private List<CompanyComponent> children;

    public Department(String id, String name) {
        this.id = id;
        this.name = name;
        this.children = new ArrayList<>();
    }

    public void add(CompanyComponent component){
        children.add(component);
    }

    @Override
    public int getSalary() {
        return children.stream().mapToInt(CompanyComponent::getSalary).sum();
    }

    @Override
    public int countEmployees() {
        return children.stream().mapToInt(CompanyComponent::countEmployees).sum();
    }

    @Override
    public void raiseSalary(int amount) {
        children.forEach(c -> c.raiseSalary(amount));
    }

    @Override
    public void print(String indent) {
        System.out.println(indent + id + " " + name +": " + getSalary());
        children.forEach(c -> c.print(indent + "  "));
    }
}

class Company {
    private final Department root;
    private final Map<String, CompanyComponent> components = new HashMap<>();
    private final Map<String, Department> departments = new HashMap<>();

    public Company(String id, String name) {
        root = new Department(id, name);
        components.put(id, root);
        departments.put(id, root);
    }

    public boolean addDepartment(String id, String name, String parentId) {
        Department department = new Department(id, name);
        if (!addComponent(id, department, parentId)) return false;
        departments.put(id, department);
        return true;
    }

    public boolean addEmployee(String id, String name, int salary, String departmentId) {
        return addComponent(id, new Employee(id, name, salary), departmentId);
    }

    private boolean addComponent(String id, CompanyComponent component, String parentId) {
        Department parent = departments.get(parentId);
        if (parent == null || components.containsKey(id)) return false;
        parent.add(component);
        components.put(id, component);
        return true;
    }
    // ?? string?
    public int getSalary(String id) {
       return components.get(id).getSalary();
    }

    public int countEmployees(String id){
        return components.get(id).countEmployees();
    }

    public void raiseSalary(String id, int amount){
        components.get(id).raiseSalary(amount);
    }

    public void print(String id){
        components.get(id).print("");
    }

    public void printCompany(){
        root.print("");
    }

}

// Другите класи / Your other classes

/** Ги чита командите од стандарден влез. Оваа класа е готова, не ја менувајте. / Do not change this class. */
public class CompanyLab {
    public static void main(String[] args) {
        Company company = new Company("D0", "TechCorp");
        Scanner in = new Scanner(System.in);
        while (in.hasNextLine()) {
            String line = in.nextLine().trim();
            if (line.isEmpty()) continue;
            String[] p = line.split("\\s+");
            boolean ok = true;
            switch (p[0]) {
                case "DEPARTMENT":
                    ok = company.addDepartment(p[1], p[2], p[3]);
                    break;
                case "EMPLOYEE":
                    ok = company.addEmployee(p[1], p[2], Integer.parseInt(p[3]), p[4]);
                    break;
                case "SALARY":
                    System.out.println(line + " = " + company.getSalary(p[1]));
                    break;
                case "COUNT":
                    System.out.println(line + " = " + company.countEmployees(p[1]));
                    break;
                case "RAISE":
                    company.raiseSalary(p[1], Integer.parseInt(p[2]));
                    break;
                case "PRINT":
                    company.print(p[1]);
                    break;
                case "PRINT_COMPANY":
                    company.printCompany();
                    break;
                default:
                    System.out.println("Unknown command: " + line);
            }
            if (!ok) System.out.println("Rejected: " + line);
        }
    }
}
/*
Students solve programming tasks in the faculty laboratories. Each laboratory keeps its own list of submitted solutions. You need to build a small system that analyses these submissions.

One submission has a student index, a task code (for example T1) and points from 0 to 100. A submission is passed if it has at least 50 points. A student may submit the same task more than once, and in any laboratory. Only the best result per task counts.

The class Submission and the method addSubmission(String room, Submission s) are already given. Implement the following methods in the class LabSystem.

    List<Submission> passedSubmissions(String task): all passed submissions for the task, sorted by points (highest first), then by index.
    Map<String, Integer> totalPointsByStudent(): for each student, the sum of their best points on every task they submitted. Sorted by index.
    int countPassedConcurrently(): the number of passed submissions. The class RoomCounter is given in the code and extends Thread. Write its run method and use one RoomCounter for each laboratory.
    Map<String, Integer> bestPointsConcurrently(String task): for each student who submitted the task, their best points. Use one thread for each laboratory. All threads write into the same ConcurrentHashMap. The result is sorted by index.
    Map<String, Integer> countSubmissionsByTask(int numThreads): the number of submissions for each task. Use numThreads threads, each processing one part of all submissions. The parts are of almost equal size. The result is sorted by task. The method must also work when there are more threads than submissions.
    Map<String, Double> averagePointsByRoom(): for each laboratory, the average points of all its submissions. Use an ExecutorService, with one Callable<Double> for each laboratory, and Future. Sorted by laboratory.
    int countPassedWithSharedCounter(): the same result as method 3, but all threads update one object of the given class SharedCounter. Use one thread for each laboratory and increment() for every passed submission. Make the class thread-safe with synchronized.

Use the Streams API in methods 1 and 2, without loops. Use threads in methods 3, 4, 5 and 7, without parallelStream().

For example:
Test 	Result

LabSystem system = load(
    "LAB117 221001 T1 80",
    "LAB117 221001 T1 95",
    "LAB117 221002 T1 40",
    "LAB117 221002 T2 70",
    "LAB138 221003 T1 95",
    "LAB138 221003 T2 50",
    "LAB138 221001 T2 60",
    "LAB200 221004 T1 30");
system.passedSubmissions("T1").forEach(s ->
    System.out.println(s.getStudentId() + " " + s.getPoints()));



221001 95
221003 95
221001 80

LabSystem system = load(
    "LAB117 221001 T1 80",
    "LAB117 221001 T1 95",
    "LAB117 221002 T1 40",
    "LAB117 221002 T2 70",
    "LAB138 221003 T1 95",
    "LAB138 221003 T2 50",
    "LAB138 221001 T2 60",
    "LAB200 221004 T1 30");
System.out.println(system.totalPointsByStudent());



{221001=155, 221002=110, 221003=145, 221004=30}

LabSystem system = load(
    "LAB117 221001 T1 80",
    "LAB117 221001 T1 95",
    "LAB117 221002 T1 40",
    "LAB117 221002 T2 70",
    "LAB138 221003 T1 95",
    "LAB138 221003 T2 50",
    "LAB138 221001 T2 60",
    "LAB200 221004 T1 30");
System.out.println(system.countPassedConcurrently());



6

LabSystem system = load(
    "LAB117 221001 T1 80",
    "LAB117 221001 T1 95",
    "LAB117 221002 T1 40",
    "LAB117 221002 T2 70",
    "LAB138 221003 T1 95",
    "LAB138 221003 T2 50",
    "LAB138 221001 T2 60",
    "LAB200 221004 T1 30");
System.out.println(system.bestPointsConcurrently("T1"));



{221001=95, 221002=40, 221003=95, 221004=30}

LabSystem system = load(
    "LAB117 221001 T1 80",
    "LAB117 221001 T1 95",
    "LAB117 221002 T1 40",
    "LAB117 221002 T2 70",
    "LAB138 221003 T1 95",
    "LAB138 221003 T2 50",
    "LAB138 221001 T2 60",
    "LAB200 221004 T1 30");
System.out.println(system.countSubmissionsByTask(3));



{T1=5, T2=3}

LabSystem system = load(
    "LAB117 221001 T1 80",
    "LAB117 221001 T1 95",
    "LAB117 221002 T1 40",
    "LAB117 221002 T2 70",
    "LAB138 221003 T1 95",
    "LAB138 221003 T2 50",
    "LAB138 221001 T2 60",
    "LAB200 221004 T1 30");
system.averagePointsByRoom().forEach((room, avg) ->
    System.out.println(room + ": " + String.format(Locale.US, "%.2f", avg)));



LAB117: 71.25
LAB138: 68.33
LAB200: 30.00

LabSystem system = load(
    "LAB117 221001 T1 80",
    "LAB117 221001 T1 95",
    "LAB117 221002 T1 40",
    "LAB117 221002 T2 70",
    "LAB138 221003 T1 95",
    "LAB138 221003 T2 50",
    "LAB138 221001 T2 60",
    "LAB200 221004 T1 30");
System.out.println(system.countPassedWithSharedCounter());



6
*/

//package Lab_exercises.Lab7A;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.*;

class Main {
    public static void main(String[] args) throws Exception {
        // пример податоци, менувајте ги за тестирање / sample data, change it while testing
        LabSystem system = new LabSystem();
        system.addSubmission("LAB117", new Submission("221001", "T1", 80));
        system.addSubmission("LAB117", new Submission("221001", "T1", 95));
        system.addSubmission("LAB117", new Submission("221002", "T1", 40));
        system.addSubmission("LAB117", new Submission("221002", "T2", 70));
        system.addSubmission("LAB138", new Submission("221003", "T1", 95));
        system.addSubmission("LAB138", new Submission("221003", "T2", 50));
        system.addSubmission("LAB138", new Submission("221001", "T2", 60));
        system.addSubmission("LAB200", new Submission("221004", "T1", 30));

        System.out.println(system.passedSubmissions("T1"));
        System.out.println(system.totalPointsByStudent());
        System.out.println(system.countPassedConcurrently());
        System.out.println(system.bestPointsConcurrently("T1"));
        System.out.println(system.countSubmissionsByTask(3));
        system.averagePointsByRoom().forEach(
                (room, avg) -> System.out.printf(Locale.US, "%s: %.2f%n", room, avg));
        System.out.println(system.countPassedWithSharedCounter());
    }
}

class Submission {
    private final String studentId;
    private final String task;
    private final int points;

    public Submission(String studentId, String task, int points) {
        this.studentId = studentId;
        this.task = task;
        this.points = points;
    }

    public String getStudentId() { return studentId; }
    public String getTask() { return task; }
    public int getPoints() { return points; }

    @Override
    public String toString() {
        return "(" + studentId + ", " + points + ")";
    }
}

class LabSystem {
    private static final int PASS = 50;
    private final Map<String, List<Submission>> rooms = new TreeMap<>();

    public void addSubmission(String room, Submission s) {
        rooms.computeIfAbsent(room, r -> new ArrayList<>()).add(s);
    }

    private Stream<Submission> all() {
        return rooms.values().stream().flatMap(List::stream);
    }

    // 1
    public List<Submission> passedSubmissions(String task) {
        // вашиот код тука / your code here
        return all().filter(s -> s.getTask().equals(task) && s.getPoints() >= PASS).sorted(Comparator.comparing(Submission::getPoints).reversed().thenComparing(Submission::getStudentId)).collect(Collectors.toList());
    }

    // 2
    public Map<String, Integer> totalPointsByStudent() {
        // вашиот код тука / your code here
        return all().collect(Collectors.groupingBy(Submission::getStudentId, TreeMap::new, Collectors.collectingAndThen(Collectors.toMap(Submission::getTask, Submission::getPoints, Math::max), best -> best.values().stream().mapToInt(i -> i).sum())));
    }

    // 3
    public int countPassedConcurrently() throws InterruptedException {
        // вашиот код тука / your code here
        List<RoomCounter> passedSubmissionsCounters = new ArrayList<>();

        // for each list per room, add a new RoomCounter
        for (List<Submission> list : rooms.values()){
            passedSubmissionsCounters.add(new RoomCounter(list));
        }

        // start all threads so the labs are counted at the same time
        for (RoomCounter c : passedSubmissionsCounters){
            c.start();
        }

        // wait for each thread to finish, then add its result
        int totalPassedSubmissions = 0;
        for (RoomCounter c : passedSubmissionsCounters) {
            c.join();
            totalPassedSubmissions += c.getPassed();
        }
        return totalPassedSubmissions;
    }

    // 4
    public Map<String, Integer> bestPointsConcurrently(String task) throws InterruptedException {
        // вашиот код тука / your code here
        ConcurrentHashMap<String, Integer> studentsBestPoints = new ConcurrentHashMap<>();
        List<Thread> threads = new ArrayList<>();

        for(List<Submission> roomSubList : rooms.values()) {
            threads.add(new Thread(() -> {
                for(Submission s : roomSubList) {
                    if(s.getTask().equals(task)) studentsBestPoints.merge(s.getStudentId(), s.getPoints(), Math::max);
                }
            }));
        }

        // start() and join() must be done separate since join() waits until the thread finishes
        // and if you join right after u start one thread, it will wait before starting another one
        // until the started thread is finished
        for(Thread t : threads){
            t.start();
        }
        for(Thread t : threads){
            t.join();
        }

        return new TreeMap<>(studentsBestPoints);
    }

    // 5
    public Map<String, Integer> countSubmissionsByTask(int numThreads) throws InterruptedException {
        // вашиот код тука / your code here
        // put the submissions from every room into one list, so it can be cut into parts
        List<Submission> allSubmissions = all().collect(Collectors.toList());
        int n = allSubmissions.size();

        // <task, its # of submissions>, concurrently shared by all threads
        ConcurrentHashMap<String, Integer> taskSubmissionCount = new ConcurrentHashMap<>();
        List<Thread> threads = new ArrayList<>();

        for(int i=0; i < numThreads; i++){
            // start and end of this thread's part
            int from = i * n / numThreads;
            int to = (i+1) * n / numThreads;

            List<Submission> part = allSubmissions.subList(from, to);

            threads.add(new Thread(() -> {
                for(Submission s : part){
                    taskSubmissionCount.merge(s.getTask(), 1, Integer::sum);
                }
            }));
        }

        for(Thread t : threads){
            t.start();
        }
        for(Thread t : threads){
            t.join();
        }

        return new TreeMap<>(taskSubmissionCount);
    }

    // 6
    public Map<String, Double> averagePointsByRoom() throws InterruptedException, ExecutionException {
        // вашиот код тука / your code here
        // <room, future average>, sorted by room
        Map<String, Future<Double>> roomAvgFutures = new TreeMap<>();
        //in case zero rooms, make a pool of at least 1 room otherwise throws an illegalArgumentException
        ExecutorService executor = Executors.newFixedThreadPool(Math.max(1, rooms.size()));

        for(String room : rooms.keySet()){
            List<Submission> roomSubList = rooms.get(room);

            //get the avg points of all submissions for the room
            Callable<Double> task = () -> roomSubList.stream().mapToInt(Submission::getPoints).average().orElse(0);

            // submit starts the work and immediately gives back a Future
            roomAvgFutures.put(room, executor.submit(task));
        }

        Map<String, Double> averages = new TreeMap<>();
        for(String room : roomAvgFutures.keySet()){
            averages.put(room, roomAvgFutures.get(room).get());
        }
        executor.shutdown();
        return averages;
    }

    // 7
    public int countPassedWithSharedCounter() throws InterruptedException {
        // вашиот код тука / your code here
        SharedCounter sharedCount = new SharedCounter();
        List<Thread> threadList = new ArrayList<>();

        for(List<Submission> roomList : rooms.values()){
            threadList.add(new Thread(() -> {
                for(Submission s : roomList){
                    if(s.getPoints() >= PASS) sharedCount.increment();
                }
            }));
        }

        for(Thread t : threadList) t.start();
        for(Thread t : threadList) t.join();

        return sharedCount.get();
    }
}

// counts total passed submissions per given List of submissions
class RoomCounter extends Thread {
    private final List<Submission> submissions;
    private int passed = 0;

    public RoomCounter(List<Submission> submissions) {
        this.submissions = submissions;
    }

    @Override
    public void run() {
        // вашиот код тука / your code here
        for (Submission s : submissions) if (s.getPoints() >= 50) passed++;
    }

    public int getPassed() {
        return passed;
    }
}

//Keeps a shared integer count
class SharedCounter {
    private int count = 0;

    public synchronized void increment() {
        count++;
    }

    public synchronized int get() {
        return count;
    }
}
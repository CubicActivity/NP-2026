package Lab_exercises.Lab7B;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.*;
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

        // Part B
        Statistics stats = system.statisticsConcurrently();
        System.out.println(stats.getTotal() + " " + stats.getPassed() + " " + stats.getSum() + " " + stats.getMax());
        System.out.println(system.studentsWithPassByRoom());
        System.out.println(system.bestStudentPerTask(3));
        System.out.println(system.bestStudentPerTask(20));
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

    // ================= PART B =================

    // B1
//    public Statistics statisticsConcurrently() throws InterruptedException {
//        Statistics stats = new Statistics();
//        List<Thread> threadList = new ArrayList<>();
//
//        // one thread per room, each records every submission of its room
//        for(List<Submission> roomList : rooms.values()){
//            threadList.add(new Thread(() -> {
//                for(Submission s : roomList) stats.record(s);
//            }));
//        }
//
//        for(Thread t : threadList) t.start();
//        for(Thread t : threadList) t.join();
//
//        return stats;
//    }
    public Statistics statisticsConcurrently() throws InterruptedException {
        Statistics stats = new Statistics();
        ExecutorService executor = Executors.newFixedThreadPool(Math.max(1, rooms.size()));

        for(List<Submission> roomList : rooms.values()){
            Runnable task = () -> {
                for(Submission s : roomList) stats.record(s);
            };
            executor.submit(task);
        }

        executor.shutdown();
        executor.awaitTermination(1, TimeUnit.MINUTES);
        return stats;
    }

    // B2
    public Map<String, Integer> studentsWithPassByRoom() throws InterruptedException, ExecutionException {
        // <room, future count of students with a pass>, sorted by room
        Map<String, Future<Integer>> roomPassFutures = new TreeMap<>();
        ExecutorService executor = Executors.newFixedThreadPool(Math.max(1, rooms.size()));

        for(String room : rooms.keySet()){
            List<Submission> roomSubList = rooms.get(room);

            // a Set keeps every student only once, no matter how many times they passed
            Callable<Integer> task = () -> {
                Set<String> passedStudents = new HashSet<>();
                for(Submission s : roomSubList){
                    if(s.getPoints() >= PASS) passedStudents.add(s.getStudentId());
                }
                return passedStudents.size();
            };

            roomPassFutures.put(room, executor.submit(task));
        }

        Map<String, Integer> studentsWithPass = new TreeMap<>();
        for(String room : roomPassFutures.keySet()){
            studentsWithPass.put(room, roomPassFutures.get(room).get());
        }
        executor.shutdown();
        return studentsWithPass;
    }

    // B3
    public Map<String, String> bestStudentPerTask(int numThreads) throws InterruptedException {
        List<Submission> allSubmissions = all().collect(Collectors.toList());
        int n = allSubmissions.size();
        int partSize = n / numThreads;

        // <task, best submission so far>, concurrently shared by all tasks
        ConcurrentHashMap<String, Submission> bestSubmissionPerTask = new ConcurrentHashMap<>();
        ExecutorService executor = Executors.newFixedThreadPool(numThreads);

        for(int i=0; i < numThreads; i++){
            // equal parts, the last part takes the rest
            int from = i * partSize;
            int to = (i == numThreads - 1) ? n : from + partSize;

            List<Submission> part = allSubmissions.subList(from, to);

            executor.submit(() -> {
                for(Submission s : part){
                    bestSubmissionPerTask.merge(s.getTask(), s, LabSystem::better);
                }
            });
        }

        // shutdown() accepts no new tasks, awaitTermination() waits until all submitted tasks are done
        executor.shutdown();
        executor.awaitTermination(1, TimeUnit.MINUTES);

        Map<String, String> bestStudents = new TreeMap<>();
        for(String task : bestSubmissionPerTask.keySet()){
            bestStudents.put(task, bestSubmissionPerTask.get(task).getStudentId());
        }
        return bestStudents;
    }

    // more points wins, on equal points the smaller index wins
    private static Submission better(Submission a, Submission b) {
        if(a.getPoints() != b.getPoints()) return a.getPoints() > b.getPoints() ? a : b;
        return a.getStudentId().compareTo(b.getStudentId()) <= 0 ? a : b;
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

// Part B: total, passed, sum and max of all recorded submissions, thread-safe with a ReentrantLock
class Statistics {
    private int total = 0;
    private int passed = 0;
    private int sum = 0;
    private int max = 0;
    private final Lock lock = new ReentrantLock();

    public void record(Submission s) {
        lock.lock();
        try {
            total++;
            if(s.getPoints() >= 50) passed++;
            sum += s.getPoints();
            max = Math.max(max, s.getPoints());
        } finally {
            lock.unlock();
        }
    }

    public int getTotal() {
        lock.lock();
        try {
            return total;
        } finally {
            lock.unlock();
        }
    }

    public int getPassed() {
        lock.lock();
        try {
            return passed;
        } finally {
            lock.unlock();
        }
    }

    public int getSum() {
        lock.lock();
        try {
            return sum;
        } finally {
            lock.unlock();
        }
    }

    public int getMax() {
        lock.lock();
        try {
            return max;
        } finally {
            lock.unlock();
        }
    }
}
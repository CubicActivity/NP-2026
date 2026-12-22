package Lab_Exercises.Lab8A;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import java.util.concurrent.locks.*;

public class Main {
    static class Ticket {
        final int id, category;

        Ticket(int id, int category) {
            this.id = id;
            this.category = category;
        }
    }
    static class Customer {
        final int id, category;

        Customer(int id, int category) {
            this.id = id;
            this.category = category;
        }
    }

    // TODO: shared state (allTickets + ReentrantReadWriteLock, BlockingQueue, salesLock, sold tickets, counters)
    static final List<Ticket> allTickets = new ArrayList<>();
    static final ReentrantReadWriteLock allTicketsLock = new ReentrantReadWriteLock();
    static final BlockingQueue<Customer> waitingCustomers = new LinkedBlockingQueue<>();
    static final ReentrantLock salesLock = new ReentrantLock();
    static final Set<Integer> soldTicketIds = new HashSet<>(); // used only while holding salesLock

    // Counters
    static final AtomicInteger handled = new AtomicInteger();
    static final AtomicInteger sold = new AtomicInteger();
    static final AtomicInteger rejected = new AtomicInteger();
    static final AtomicInteger timeouts = new AtomicInteger();

    static AtomicInteger[] soldByCategory;
    static AtomicInteger[] rejectedByCategory;

    public static void main(String[] args) throws Exception {
        Scanner sc = new Scanner(System.in);

        int K = sc.nextInt();
        int T = sc.nextInt();
        int C = sc.nextInt();

        // One counter per category (index 0 is not used)
        soldByCategory = new AtomicInteger[K + 1];
        rejectedByCategory = new AtomicInteger[K + 1];

        for (int i = 0; i <= K; i++) {
            soldByCategory[i] = new AtomicInteger();
            rejectedByCategory[i] = new AtomicInteger();
        }

        // Read tickets
        List<Ticket> inputTickets = new ArrayList<>();
        for (int i = 0; i < T; i++) {
            int ticketId = sc.nextInt();
            int category = sc.nextInt();
            inputTickets.add(new Ticket(ticketId, category));
        }
        // Read customers
        List<Customer> inputCustomers = new ArrayList<>();
        for (int i = 0; i < C; i++) {
            int customerId = sc.nextInt();
            int category = sc.nextInt();
            inputCustomers.add(new Customer(customerId, category));
        }

        // Start 4 generator threads
        Thread evenTicketsThread = new Thread(() -> addTickets(inputTickets, 0));
        Thread oddTicketsThread = new Thread(() -> addTickets(inputTickets, 1));
        Thread evenCustomersThread = new Thread(() -> addCustomers(inputCustomers, 0));
        Thread oddCustomersThread = new Thread(() -> addCustomers(inputCustomers, 1));

        evenTicketsThread.start();
        oddTicketsThread.start();
        evenCustomersThread.start();
        oddCustomersThread.start();

        evenTicketsThread.join();
        oddTicketsThread.join();
        evenCustomersThread.join();
        oddCustomersThread.join();


        ExecutorService cashiers = Executors.newFixedThreadPool(3);
        List<Future<?>> futures = new ArrayList<>();

        for (int i = 0; i < 3; i++) {
            futures.add(cashiers.submit(Main::serveCustomers));
        }
        cashiers.shutdown();

        for (Future<?> future : futures) {
            future.get();
        }


        int[] totalByCategory = new int[K + 1];
        for (Ticket ticket : allTickets) {
            totalByCategory[ticket.category]++;
        }

        for (int category = 1; category <= K; category++) {
            int free = totalByCategory[category] - soldByCategory[category].get();
            System.out.printf("CATEGORY %d SOLD %d REJECTED %d FREE %d%n",
                    category, soldByCategory[category].get(), rejectedByCategory[category].get(), free);
        }

        // Calculate double sales
        int doubleSold = sold.get() - soldTicketIds.size();

        // Print total results
        System.out.printf("HANDLED %d%nSOLD %d%nREJECTED %d%nTIMEOUTS %d%nDOUBLE_SOLD %d%n",
                handled.get(), sold.get(), rejected.get(), timeouts.get(), doubleSold);

        sc.close();
    }

    // Add every second ticket to the shared list, using the write lock
    static void addTickets(List<Ticket> inputTickets, int startIndex) {
        for (int i = startIndex; i < inputTickets.size(); i += 2) {
            allTicketsLock.writeLock().lock();

            try {
                allTickets.add(inputTickets.get(i));
            } finally {
                allTicketsLock.writeLock().unlock();
            }
        }
    }

    // Add every second customer to the blocking queue
    static void addCustomers(List<Customer> inputCustomers, int startIndex) {
        for (int i = startIndex; i < inputCustomers.size(); i += 2) {
            waitingCustomers.add(inputCustomers.get(i));
        }
    }

    // Find the free ticket with the smallest id in a category, using the read lock
    static Ticket findSmallestFreeTicket(int category) {
        allTicketsLock.readLock().lock();

        try {
            Ticket smallest = null;

            for (Ticket ticket : allTickets) {
                if (ticket.category == category && !soldTicketIds.contains(ticket.id)) {
                    if (smallest == null || ticket.id < smallest.id) {
                        smallest = ticket;
                    }
                }
            }

            return smallest;
        } finally {
            allTicketsLock.readLock().unlock();
        }
    }

    // Count a rejected customer
    static void reject(Customer customer) {
        rejected.incrementAndGet();
        rejectedByCategory[customer.category].incrementAndGet();
    }

    // Perform the actual ticket sale (salesLock must be held)
    static void sellTicket(Customer customer) {
        Ticket ticket = findSmallestFreeTicket(customer.category);

        if (ticket == null) {
            reject(customer);
            return;
        }

        soldTicketIds.add(ticket.id);
        sold.incrementAndGet();
        soldByCategory[customer.category].incrementAndGet();
    }

    // Cashier: serve customers until the queue is empty
    static void serveCustomers() {
        while (true) {
            Customer customer = waitingCustomers.poll();

            if (customer == null) {
                break;
            }

            handled.incrementAndGet();

            try {
                // Could not get the lock within 2 seconds
                if (!salesLock.tryLock(2, TimeUnit.SECONDS)) {
                    timeouts.incrementAndGet();
                    reject(customer);
                    continue;
                }

                try {
                    sellTicket(customer);
                } finally {
                    salesLock.unlock();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }
}
/*
Продажба на билети во живо

Проширете го решението од претходната задача. Програмата сега нема влез, туку сама ги создава податоците и работи околу 15 секунди.

    Создадете 3 категории со по 20 билети.
    Две нишки создаваат купувачи. На секои 50 до 150 ms (случајно), секоја нишка создава купувач со случајна категорија од 1 до 3 и го става во BlockingQueue. Работат 15 секунди, па запираат.
    Три каси работат во ExecutorService. Откако касата ќе ја добие salesLock, чека Thread.sleep од 200 до 400 ms додека сè уште ја држи. Ако купувач не успее да ја добие salesLock за 2 секунди, се одбива како timeout. Касите не запираат кога редицата е празна, туку чекаат со poll од 500 ms додека не се запре програмата.
    Со ScheduledExecutorService на секои 3 секунди испечатете ги: времето, бројот на продадени билети, одбиени купувачи, timeout-и, купувачи во редицата и слободни билети по категорија. Билетите се читаат под read lock.
    По 15 секунди запрете ги нишките што создаваат купувачи, оставете ги касите да ги завршат купувачите што се веќе во редицата, затворете ги executors со awaitTermination и испечатете го конечниот резултат во истиот формат како во претходната задача. Програмата мора сама да заврши.

Live ticket sale

Extend the solution of the previous task. The program now has no input. It creates the data itself and runs for about 15 seconds.

    Create 3 categories with 20 tickets each.
    Two threads create customers. Every 50 to 150 ms (random), each thread creates a customer with a random category from 1 to 3 and puts it into the BlockingQueue. They work for 15 seconds, then stop.
    Three cashiers run in an ExecutorService. After a cashier gets salesLock, it waits with Thread.sleep for 200 to 400 ms while still holding it. If a customer cannot get salesLock within 2 seconds, the customer is rejected as a timeout. Cashiers do not stop when the queue is empty. They wait with poll of 500 ms until the program is stopped.
    Using a ScheduledExecutorService, print every 3 seconds: the time, the number of sold tickets, rejected customers, timeouts, customers in the queue and free tickets per category. The tickets are read under the read lock.
    After 15 seconds, stop the threads that create customers, let the cashiers finish the customers already in the queue, shut down the executors with awaitTermination, and print the final result in the same format as in the previous task. The program must end by itself.
*/

package Lab_Exercises.Lab8B;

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

    static final List<Ticket> allTickets = new ArrayList<>();
    static final ReentrantReadWriteLock allTicketsLock = new ReentrantReadWriteLock();
    static final BlockingQueue<Customer> waitingCustomers = new LinkedBlockingQueue<>();
    static final ReentrantLock salesLock = new ReentrantLock(true);
    static final Set<Integer> soldTicketIds = new HashSet<>();

    static final Random r = new Random();

    // Counters
    static final AtomicInteger customerId = new AtomicInteger(1);
    static final AtomicInteger handled = new AtomicInteger();
    static final AtomicInteger sold = new AtomicInteger();
    static final AtomicInteger rejected = new AtomicInteger();
    static final AtomicInteger timeouts = new AtomicInteger();

    // One counter per category (index 0 is not used)
    static final AtomicInteger[] soldByCategory = new AtomicInteger[4];
    static final AtomicInteger[] rejectedByCategory = new AtomicInteger[4];

    public static void main(String[] args) throws InterruptedException {
        for (int i = 0; i < 4; i++) {
            soldByCategory[i] = new AtomicInteger();
            rejectedByCategory[i] = new AtomicInteger();
        }

        // 20 tickets per category
        int id = 1;
        for (int i = 0; i < 20; i++) allTickets.add(new Ticket(id++, 1));
        for (int i = 0; i < 20; i++) allTickets.add(new Ticket(id++, 2));
        for (int i = 0; i < 20; i++) allTickets.add(new Ticket(id++, 3));

        // 2 threads that create customers
        ExecutorService customers = Executors.newFixedThreadPool(2);

        for (int i = 0; i < 2; i++) {
            customers.submit(Main::addCustomers);
        }

        // 3 cashiers
        ExecutorService cashiers = Executors.newFixedThreadPool(3);

        for (int i = 0; i < 3; i++) {
            cashiers.submit(Main::serveCustomers);
        }

        // Print the current state every 3 seconds
        long start = System.currentTimeMillis();
        ScheduledExecutorService printer = Executors.newScheduledThreadPool(1);

        printer.scheduleWithFixedDelay(() -> {
            allTicketsLock.readLock().lock();

            try {
                long time = (System.currentTimeMillis() - start) / 1000;
                System.out.printf("TIME %ds SOLD %d REJECTED %d TIMEOUTS %d QUEUE %d%n",
                        time, sold.get(), rejected.get(), timeouts.get(), waitingCustomers.size());

                int[] freeByCategory = new int[4];
                for (Ticket ticket : allTickets) {
                    if (!soldTicketIds.contains(ticket.id)) {
                        freeByCategory[ticket.category]++;
                    }
                }

                for (int category = 1; category <= 3; category++) {
                    System.out.printf("CATEGORY %d FREE %d%n", category, freeByCategory[category]);
                }
                System.out.println();
            } finally {
                allTicketsLock.readLock().unlock();
            }
        }, 3, 3, TimeUnit.SECONDS);

        // Customers are created for 15 seconds
        customers.shutdown();
        if (!customers.awaitTermination(15, TimeUnit.SECONDS)) {
            customers.shutdownNow();
        }

        // The cashiers finish the queue (about 75 seconds), then stop
        cashiers.shutdown();
        if (!cashiers.awaitTermination(120, TimeUnit.SECONDS)) {
            cashiers.shutdownNow();
        }

        printer.shutdown();
        if (!printer.awaitTermination(1, TimeUnit.SECONDS)) {
            printer.shutdownNow();
        }

        // Final result, same as quizA
        for (int category = 1; category <= 3; category++) {
            int free = 20 - soldByCategory[category].get();
            System.out.printf("CATEGORY %d SOLD %d REJECTED %d FREE %d%n",
                    category, soldByCategory[category].get(), rejectedByCategory[category].get(), free);
        }

        int doubleSold = sold.get() - soldTicketIds.size();

        System.out.printf("HANDLED %d%nSOLD %d%nREJECTED %d%nTIMEOUTS %d%nDOUBLE_SOLD %d%n",
                handled.get(), sold.get(), rejected.get(), timeouts.get(), doubleSold);
    }

    static void addCustomers() {
        while (true) {
            try {
                int category = r.nextInt(1, 4);
                waitingCustomers.put(new Customer(customerId.getAndIncrement(), category));
                Thread.sleep(r.nextInt(50, 151));
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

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

    static void reject(Customer customer) {
        rejected.incrementAndGet();
        rejectedByCategory[customer.category].incrementAndGet();
    }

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

    static void serveCustomers() {
        while (true) {
            try {
                Customer customer = waitingCustomers.poll(500, TimeUnit.MILLISECONDS);

                if (customer == null) {
                    continue;
                }

                if (!salesLock.tryLock(2, TimeUnit.SECONDS)) {
                    timeouts.incrementAndGet();
                    reject(customer);
                    handled.incrementAndGet();
                    continue;
                }

                try {
                    Thread.sleep(r.nextInt(200, 401));

                    allTicketsLock.writeLock().lock();
                    try {
                        sellTicket(customer);
                        handled.incrementAndGet();
                    } finally {
                        allTicketsLock.writeLock().unlock();
                    }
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
// using the seperate Runnable approach to print
/*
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

    static final List<Ticket> allTickets = new ArrayList<>();
    static final ReentrantReadWriteLock allTicketsLock = new ReentrantReadWriteLock();
    static final BlockingQueue<Customer> waitingCustomers = new LinkedBlockingQueue<>();
    static final ReentrantLock salesLock = new ReentrantLock(true);
    static final Set<Integer> soldTicketIds = new HashSet<>();

    static final Random r = new Random();

    // Counters
    static final AtomicInteger customerId = new AtomicInteger(1);
    static final AtomicInteger handled = new AtomicInteger();
    static final AtomicInteger sold = new AtomicInteger();
    static final AtomicInteger rejected = new AtomicInteger();
    static final AtomicInteger timeouts = new AtomicInteger();

    // One counter per category (index 0 is not used)
    static final AtomicInteger[] soldByCategory = new AtomicInteger[4];
    static final AtomicInteger[] rejectedByCategory = new AtomicInteger[4];

    public static void main(String[] args) throws InterruptedException {
        for (int i = 0; i < 4; i++) {
            soldByCategory[i] = new AtomicInteger();
            rejectedByCategory[i] = new AtomicInteger();
        }

        // 20 tickets per category
        int id = 1;
        for (int i = 0; i < 20; i++) allTickets.add(new Ticket(id++, 1));
        for (int i = 0; i < 20; i++) allTickets.add(new Ticket(id++, 2));
        for (int i = 0; i < 20; i++) allTickets.add(new Ticket(id++, 3));

        // 2 threads that create customers
        ExecutorService customers = Executors.newFixedThreadPool(2);

        for (int i = 0; i < 2; i++) {
            customers.submit(Main::addCustomers);
        }

        // 3 cashiers
        ExecutorService cashiers = Executors.newFixedThreadPool(3);

        for (int i = 0; i < 3; i++) {
            cashiers.submit(Main::serveCustomers);
        }

        // Print the current state every 3 seconds
        long start = System.currentTimeMillis();

        Runnable print = () -> {
            allTicketsLock.readLock().lock();

            try {
                long time = (System.currentTimeMillis() - start) / 1000;
                System.out.printf("TIME %ds SOLD %d REJECTED %d TIMEOUTS %d QUEUE %d%n",
                        time, sold.get(), rejected.get(), timeouts.get(), waitingCustomers.size());

                int[] freeByCategory = new int[4];
                for (Ticket ticket : allTickets) {
                    if (!soldTicketIds.contains(ticket.id)) {
                        freeByCategory[ticket.category]++;
                    }
                }

                for (int category = 1; category <= 3; category++) {
                    System.out.printf("CATEGORY %d FREE %d%n", category, freeByCategory[category]);
                }
                System.out.println();
            } finally {
                allTicketsLock.readLock().unlock();
            }
        };

        ScheduledExecutorService printer = Executors.newScheduledThreadPool(1);
        printer.scheduleWithFixedDelay(print, 3, 3, TimeUnit.SECONDS);

        // Customers are created for 15 seconds
        customers.shutdown();
        if (!customers.awaitTermination(15, TimeUnit.SECONDS)) {
            customers.shutdownNow();
        }

        // The cashiers finish the queue (about 75 seconds), then stop
        cashiers.shutdown();
        if (!cashiers.awaitTermination(120, TimeUnit.SECONDS)) {
            cashiers.shutdownNow();
        }

        printer.shutdown();
        if (!printer.awaitTermination(1, TimeUnit.SECONDS)) {
            printer.shutdownNow();
        }

        // Final result, same as quizA
        for (int category = 1; category <= 3; category++) {
            int free = 20 - soldByCategory[category].get();
            System.out.printf("CATEGORY %d SOLD %d REJECTED %d FREE %d%n",
                    category, soldByCategory[category].get(), rejectedByCategory[category].get(), free);
        }

        int doubleSold = sold.get() - soldTicketIds.size();

        System.out.printf("HANDLED %d%nSOLD %d%nREJECTED %d%nTIMEOUTS %d%nDOUBLE_SOLD %d%n",
                handled.get(), sold.get(), rejected.get(), timeouts.get(), doubleSold);
    }

    static void addCustomers() {
        while (true) {
            try {
                int category = r.nextInt(1, 4);
                waitingCustomers.put(new Customer(customerId.getAndIncrement(), category));
                Thread.sleep(r.nextInt(50, 151));
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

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

    static void reject(Customer customer) {
        rejected.incrementAndGet();
        rejectedByCategory[customer.category].incrementAndGet();
    }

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

    static void serveCustomers() {
        while (true) {
            try {
                Customer customer = waitingCustomers.poll(500, TimeUnit.MILLISECONDS);

                if (customer == null) {
                    continue;
                }

                if (!salesLock.tryLock(2, TimeUnit.SECONDS)) {
                    timeouts.incrementAndGet();
                    reject(customer);
                    handled.incrementAndGet();
                    continue;
                }

                try {
                    Thread.sleep(r.nextInt(200, 401));

                    allTicketsLock.writeLock().lock();
                    try {
                        sellTicket(customer);
                        handled.incrementAndGet();
                    } finally {
                        allTicketsLock.writeLock().unlock();
                    }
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
*/
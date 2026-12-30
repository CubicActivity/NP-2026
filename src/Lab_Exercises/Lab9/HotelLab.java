//package Lab_Exercises.Lab9;
import java.util.*;

interface Booking {
    String getGuest();
    int getNights();
    int getPrice();
    String getDescription();
    void extendStay(int nights);
}

abstract class Accommodation implements Booking {
    protected String guest;
    protected int nights;
    protected int pricePerNight;

    public Accommodation(String guest, int nights, int pricePerNight) {
        this.guest = guest;
        this.nights = nights;
        this.pricePerNight = pricePerNight;
    }

    @Override
    public String getGuest() {
        return guest;
    }

    @Override
    public int getNights() {
        return nights;
    }

    @Override
    public int getPrice() {
        return nights * pricePerNight;
    }

    @Override
    public void extendStay(int nights) {
        this.nights += nights;
    }
}

class Room extends Accommodation {
    public Room(String guest, int nights, int pricePerNight) {
        super(guest, nights, pricePerNight);
    }

    @Override
    public String getDescription() {
        return "room";
    }
}

class Apartment extends Accommodation {
    public Apartment(String guest, int nights, int pricePerNight) {
        super(guest, nights, pricePerNight);
    }

    @Override
    public int getPrice() {
        return super.getPrice() + 40;
    }

    @Override
    public String getDescription() {
        return "apartment";
    }
}

abstract class ServiceDecorator implements Booking {
    protected Booking booking;

    public ServiceDecorator(Booking booking) {
        this.booking = booking;
    }

    @Override
    public String getGuest() {
        return booking.getGuest();
    }

    @Override
    public int getNights() {
        return booking.getNights();
    }

    @Override
    public void extendStay(int nights) {
        booking.extendStay(nights);
    }
}

class Breakfast extends ServiceDecorator {
    public Breakfast(Booking booking) {
        super(booking);
    }

    @Override
    public int getPrice() {
        return booking.getPrice() + 10 * getNights();
    }

    @Override
    public String getDescription() {
        return booking.getDescription() + " + breakfast";
    }
}

class Spa extends ServiceDecorator {
    public Spa(Booking booking) {
        super(booking);
    }

    @Override
    public int getPrice() {
        return booking.getPrice() + 30;
    }

    @Override
    public String getDescription() {
        return booking.getDescription() + " + spa";
    }
}

class Cancellation extends ServiceDecorator {
    public Cancellation(Booking booking) {
        super(booking);
    }

    @Override
    public int getPrice() {
        int price = booking.getPrice();
        return price + price / 10;
    }

    @Override
    public String getDescription() {
        return booking.getDescription() + " + cancellation";
    }
}

class Hotel {
    private Map<String, Booking> bookings = new LinkedHashMap<>();

    public boolean addRoom(String id, String guest, int nights, int pricePerNight) {
        return addBooking(id, new Room(guest, nights, pricePerNight));
    }

    public boolean addApartment(String id, String guest, int nights, int pricePerNight) {
        return addBooking(id, new Apartment(guest, nights, pricePerNight));
    }

    private boolean addBooking(String id, Booking booking) {
        if (bookings.containsKey(id)) return false;
        bookings.put(id, booking);
        return true;
    }

    public boolean addService(String id, String service) {
        Booking booking = bookings.get(id);
        if (booking == null) return false;

        if (service.equals("BREAKFAST")) booking = new Breakfast(booking);
        else if (service.equals("SPA")) booking = new Spa(booking);
        else if (service.equals("CANCELLATION")) booking = new Cancellation(booking);
        else return false;

        bookings.put(id, booking);
        return true;
    }

    public int getPrice(String id) {
        return bookings.get(id).getPrice();
    }

    public String getDescription(String id) {
        return bookings.get(id).getDescription();
    }

    public void extendStay(String id, int nights) {
        bookings.get(id).extendStay(nights);
    }

    public void print(String id) {
        Booking b = bookings.get(id);
        System.out.println(String.format("%s %s, nights: %d, %s, price: %d",
                id, b.getGuest(), b.getNights(), b.getDescription(), b.getPrice()));
    }

    public void printAll() {
        bookings.keySet().forEach(this::print);
    }
}

/** Ги чита командите од стандарден влез. Оваа класа е готова, не ја менувајте. / Do not change this class. */
public class HotelLab {
    public static void main(String[] args) {
        Hotel hotel = new Hotel();
        Scanner in = new Scanner(System.in);
        while (in.hasNextLine()) {
            String line = in.nextLine().trim();
            if (line.isEmpty()) continue;
            String[] p = line.split("\\s+");
            boolean ok = true;
            switch (p[0]) {
                case "ROOM":
                    ok = hotel.addRoom(p[1], p[2], Integer.parseInt(p[3]), Integer.parseInt(p[4]));
                    break;
                case "APARTMENT":
                    ok = hotel.addApartment(p[1], p[2], Integer.parseInt(p[3]), Integer.parseInt(p[4]));
                    break;
                case "SERVICE":
                    ok = hotel.addService(p[1], p[2]);
                    break;
                case "PRICE":
                    System.out.println(line + " = " + hotel.getPrice(p[1]));
                    break;
                case "DESCRIPTION":
                    System.out.println(line + " = " + hotel.getDescription(p[1]));
                    break;
                case "EXTEND":
                    hotel.extendStay(p[1], Integer.parseInt(p[2]));
                    break;
                case "PRINT":
                    hotel.print(p[1]);
                    break;
                case "PRINT_ALL":
                    hotel.printAll();
                    break;
                default:
                    System.out.println("Unknown command: " + line);
            }
            if (!ok) System.out.println("Rejected: " + line);
        }
    }
}
package Ispitni.vtorKolokvium.Vezbi.Exercise9;

import java.util.Comparator;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Scanner;

class SeatTakenException extends Exception {
}

class SeatNotAllowedException extends Exception {
}

class Sector {
    private final String code;
    private final int size;
    // клуч: број на место, вредност: тип на билет (0, 1 или 2)
    private final Map<Integer, Integer> taken = new HashMap<>();

    public Sector(String code, int size) {
        this.code = code;
        this.size = size;
    }

    public String getCode() {
        return code;
    }

    public int freeSeats() {
        return size - taken.size();
    }

    public void buyTicket(int seat, int type) throws SeatTakenException, SeatNotAllowedException {
        if (taken.containsKey(seat)) {
            throw new SeatTakenException();
        }
        // спротивниот тип на 1 е 2, и обратно (3 - 1 = 2, 3 - 2 = 1)
        if (type != 0 && taken.containsValue(3 - type)) {
            throw new SeatNotAllowedException();
        }
        taken.put(seat, type);
    }

    @Override
    public String toString() {
        return String.format(Locale.US, "%s\t%d/%d\t%.1f%%",
                code, freeSeats(), size, taken.size() * 100.0 / size);
    }
}

class Stadium {
    private final String name;
    private final Map<String, Sector> sectors = new HashMap<>();

    public Stadium(String name) {
        this.name = name;
    }

    public void createSectors(String[] sectorNames, int[] sizes) {
        for (int i = 0; i < sectorNames.length; i++) {
            sectors.put(sectorNames[i], new Sector(sectorNames[i], sizes[i]));
        }
    }

    public void buyTicket(String sectorName, int seat, int type)
            throws SeatTakenException, SeatNotAllowedException {
        sectors.get(sectorName).buyTicket(seat, type);
    }

    public void showSectors() {
        sectors.values().stream()
                .sorted(Comparator.comparingInt(Sector::freeSeats).reversed()
                        .thenComparing(Sector::getCode))
                .forEach(System.out::println);
    }
}

public class StaduimTest {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        int n = scanner.nextInt();
        scanner.nextLine();
        String[] sectorNames = new String[n];
        int[] sectorSizes = new int[n];
        String name = scanner.nextLine();
        for (int i = 0; i < n; ++i) {
            String line = scanner.nextLine();
            String[] parts = line.split(";");
            sectorNames[i] = parts[0];
            sectorSizes[i] = Integer.parseInt(parts[1]);
        }
        Stadium stadium = new Stadium(name);
        stadium.createSectors(sectorNames, sectorSizes);
        n = scanner.nextInt();
        scanner.nextLine();
        for (int i = 0; i < n; ++i) {
            String line = scanner.nextLine();
            String[] parts = line.split(";");
            try {
                stadium.buyTicket(parts[0], Integer.parseInt(parts[1]),
                        Integer.parseInt(parts[2]));
            } catch (SeatNotAllowedException e) {
                System.out.println("SeatNotAllowedException");
            } catch (SeatTakenException e) {
                System.out.println("SeatTakenException");
            }
        }
        stadium.showSectors();
    }
}
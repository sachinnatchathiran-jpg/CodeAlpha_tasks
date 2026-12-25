import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.*;

public class HotelReservationSystem {
    enum Category {
        STANDARD(1500), DELUXE(2500), SUITE(4500);
        final double rate;
        Category(double rate) { this.rate = rate; }
    }

    static class Room {
        final int number;
        final Category category;
        Room(int number, Category category) { this.number = number; this.category = category; }
    }

    static class Booking {
        final int id, room;
        final String guest;
        final LocalDate in, out;
        final double amount;
        Booking(int id, int room, String guest, LocalDate in, LocalDate out, double amount) {
            this.id = id; this.room = room; this.guest = guest;
            this.in = in; this.out = out; this.amount = amount;
        }
        String toLine() {
            return id + "|" + room + "|" + guest + "|" + in + "|" + out + "|" + amount;
        }
        public String toString() {
            return String.format("#%d | Room %d | %s | %s to %s | Rs.%.2f", id, room, guest, in, out, amount);
        }
    }

    static final String FILE = "bookings.txt";
    static final List<Room> rooms = new ArrayList<>();
    static final List<Booking> bookings = new ArrayList<>();
    static final Scanner sc = new Scanner(System.in);

    static String ask(String msg) {
        System.out.print(msg);
        if (!sc.hasNextLine()) System.exit(0);
        return sc.nextLine().trim();
    }

    static boolean isFree(int room, LocalDate in, LocalDate out) {
        for (Booking b : bookings)
            if (b.room == room && in.isBefore(b.out) && out.isAfter(b.in)) return false;
        return true;
    }

    static LocalDate[] askDates() {
        LocalDate in = LocalDate.parse(ask("Check-in (yyyy-mm-dd): "));
        LocalDate out = LocalDate.parse(ask("Check-out (yyyy-mm-dd): "));
        if (in.isBefore(LocalDate.now()) || !out.isAfter(in))
            throw new IllegalArgumentException("Invalid date range.");
        return new LocalDate[] { in, out };
    }

    static List<Room> search(LocalDate[] d) {
        Category c = Category.valueOf(ask("Category (STANDARD/DELUXE/SUITE): ").toUpperCase());
        List<Room> free = new ArrayList<>();
        for (Room r : rooms)
            if (r.category == c && isFree(r.number, d[0], d[1])) free.add(r);
        if (free.isEmpty()) System.out.println("No rooms available.");
        for (Room r : free)
            System.out.printf("Room %d - %s - Rs.%.0f/night%n", r.number, r.category, r.category.rate);
        return free;
    }

    static void book() {
        LocalDate[] d = askDates();
        List<Room> free = search(d);
        if (free.isEmpty()) return;
        int number = Integer.parseInt(ask("Room number: "));
        Room room = free.stream().filter(r -> r.number == number).findFirst().orElse(null);
        if (room == null) { System.out.println("Room not available."); return; }
        String guest = ask("Guest name: ").replace("|", " ");
        if (guest.isEmpty()) { System.out.println("Name required."); return; }
        double amount = ChronoUnit.DAYS.between(d[0], d[1]) * room.category.rate;
        System.out.printf("Amount: Rs.%.2f%n", amount);
        if (!ask("Simulate payment? (y/n): ").equalsIgnoreCase("y")) {
            System.out.println("Payment cancelled. Not booked.");
            return;
        }
        int id = bookings.stream().mapToInt(b -> b.id).max().orElse(1000) + 1;
        Booking b = new Booking(id, number, guest, d[0], d[1], amount);
        bookings.add(b);
        save();
        System.out.println("Payment successful. Booked: " + b);
    }

    static void cancel() {
        int id = Integer.parseInt(ask("Booking ID: "));
        if (bookings.removeIf(b -> b.id == id)) {
            save();
            System.out.println("Cancelled. Refund simulated.");
        } else System.out.println("Booking not found.");
    }

    static void save() {
        try (PrintWriter out = new PrintWriter(FILE)) {
            bookings.forEach(b -> out.println(b.toLine()));
        } catch (IOException e) {
            System.out.println("Save failed: " + e.getMessage());
        }
    }

    static void load() {
        File file = new File(FILE);
        if (!file.exists()) return;
        try (Scanner f = new Scanner(file)) {
            while (f.hasNextLine()) {
                String[] p = f.nextLine().split("\\|");
                bookings.add(new Booking(Integer.parseInt(p[0]), Integer.parseInt(p[1]), p[2],
                        LocalDate.parse(p[3]), LocalDate.parse(p[4]), Double.parseDouble(p[5])));
            }
        } catch (IOException e) {
            System.out.println("Load failed: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        for (int i = 1; i <= 3; i++) {
            rooms.add(new Room(100 + i, Category.STANDARD));
            rooms.add(new Room(200 + i, Category.DELUXE));
            rooms.add(new Room(300 + i, Category.SUITE));
        }
        load();
        while (true) {
            String choice = ask("\n1.Search 2.Book 3.Cancel 4.View bookings 5.Exit\nChoice: ");
            try {
                switch (choice) {
                    case "1": search(askDates()); break;
                    case "2": book(); break;
                    case "3": cancel(); break;
                    case "4":
                        if (bookings.isEmpty()) System.out.println("No bookings.");
                        bookings.forEach(System.out::println);
                        break;
                    case "5": return;
                    default: System.out.println("Invalid choice.");
                }
            } catch (DateTimeParseException e) {
                System.out.println("Use date format yyyy-mm-dd.");
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid input.");
            }
        }
    }
}

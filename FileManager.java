package hotel;

import java.io.*;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.*;

/**
 * Handles File I/O for persisting rooms and reservations to CSV files.
 * Provides load/save operations for both entities.
 */
public class FileManager {

    private static final String ROOMS_FILE        = "data/rooms.csv";
    private static final String RESERVATIONS_FILE = "data/reservations.csv";

    public FileManager() {
        // Ensure the data directory exists
        new File("data").mkdirs();
    }

    // ─────────────────────────────────────────────
    // Room Persistence
    // ─────────────────────────────────────────────

    /** Save all rooms to CSV file. */
    public void saveRooms(List<Room> rooms) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(ROOMS_FILE))) {
            bw.write("roomNumber,category,pricePerNight,capacity,available,description");
            bw.newLine();
            for (Room r : rooms) {
                bw.write(r.toCSV());
                bw.newLine();
            }
            System.out.println("[FileManager] Rooms saved to " + ROOMS_FILE);
        } catch (IOException e) {
            System.err.println("[FileManager] Error saving rooms: " + e.getMessage());
        }
    }

    /** Load rooms from CSV file. Returns empty list if file doesn't exist. */
    public List<Room> loadRooms() {
        List<Room> rooms = new ArrayList<>();
        File file = new File(ROOMS_FILE);
        if (!file.exists()) return rooms;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            boolean firstLine = true;
            while ((line = br.readLine()) != null) {
                if (firstLine) { firstLine = false; continue; } // skip header
                if (!line.isBlank()) rooms.add(Room.fromCSV(line));
            }
            System.out.println("[FileManager] Loaded " + rooms.size() + " rooms from " + ROOMS_FILE);
        } catch (IOException e) {
            System.err.println("[FileManager] Error loading rooms: " + e.getMessage());
        }
        return rooms;
    }

    // ─────────────────────────────────────────────
    // Reservation Persistence
    // ─────────────────────────────────────────────

    /** Append a new reservation to the CSV file. */
    public void appendReservation(Reservation r) {
        boolean fileExists = new File(RESERVATIONS_FILE).exists();
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(RESERVATIONS_FILE, true))) {
            if (!fileExists) {
                bw.write("reservationId|guestName|guestEmail|guestPhone|roomNumber|roomCategory|checkIn|checkOut|pricePerNight|paymentMethod|status|bookingDate");
                bw.newLine();
            }
            bw.write(r.toCSV());
            bw.newLine();
            System.out.println("[FileManager] Reservation " + r.getReservationId() + " saved.");
        } catch (IOException e) {
            System.err.println("[FileManager] Error saving reservation: " + e.getMessage());
        }
    }

    /** Rewrite all reservations to file (used when status changes, e.g. cancel). */
    public void saveAllReservations(List<Reservation> reservations) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(RESERVATIONS_FILE))) {
            bw.write("reservationId|guestName|guestEmail|guestPhone|roomNumber|roomCategory|checkIn|checkOut|pricePerNight|paymentMethod|status|bookingDate");
            bw.newLine();
            for (Reservation r : reservations) {
                bw.write(r.toCSV());
                bw.newLine();
            }
            System.out.println("[FileManager] All reservations saved.");
        } catch (IOException e) {
            System.err.println("[FileManager] Error saving reservations: " + e.getMessage());
        }
    }

    /**
     * Load reservations as raw string arrays (fields).
     * Full Reservation re-creation would need a Room reference; we store display data only.
     * Returns list of field arrays: [id, name, email, phone, room, category, in, out, price, method, status, booked]
     */
    public List<String[]> loadReservationRows() {
        List<String[]> rows = new ArrayList<>();
        File file = new File(RESERVATIONS_FILE);
        if (!file.exists()) return rows;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            boolean first = true;
            while ((line = br.readLine()) != null) {
                if (first) { first = false; continue; }
                if (!line.isBlank()) rows.add(Reservation.fromCSV(line));
            }
        } catch (IOException e) {
            System.err.println("[FileManager] Error loading reservations: " + e.getMessage());
        }
        return rows;
    }

    /** Print all reservation rows in a formatted table. */
    public void printAllReservations() {
        List<String[]> rows = loadReservationRows();
        if (rows.isEmpty()) { System.out.println("No reservations found."); return; }
        System.out.println("\n══ ALL RESERVATIONS ══════════════════════════════════════════════");
        System.out.printf("%-14s %-20s %-6s %-12s %-12s %-6s %-12s%n",
            "ID","Guest","Room","Check-In","Check-Out","Nights","Status");
        System.out.println("─".repeat(86));
        for (String[] r : rows) {
            LocalDate in  = LocalDate.parse(r[6]);
            LocalDate out = LocalDate.parse(r[7]);
            long nights = java.time.temporal.ChronoUnit.DAYS.between(in, out);
            System.out.printf("%-14s %-20s %-6s %-12s %-12s %-6d %-12s%n",
                r[0], r[1], r[4], r[6], r[7], nights, r[10]);
        }
        System.out.println("══════════════════════════════════════════════════════════════════\n");
    }
}

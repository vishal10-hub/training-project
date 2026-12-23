import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.*;

// ==========================================
// 1. ABSTRACTION & ENCAPSULATION: Vehicle
// ==========================================
abstract class Vehicle {
    private String vehicleId;
    private String registrationNumber;
    private String brand;
    private String model;
    private double dailyRate;
    private boolean available = true;

    public Vehicle(String vehicleId, String registrationNumber, String brand, String model, double dailyRate) {
        if (dailyRate < 0) {
            throw new IllegalArgumentException("Rental rate cannot be negative.");
        }
        this.vehicleId = vehicleId;
        this.registrationNumber = registrationNumber;
        this.brand = brand;
        this.model = model;
        this.dailyRate = dailyRate;
    }

    // Abstract methods overridden by subclasses (Polymorphism)
    public abstract String getCategory();
    public abstract double calculateRentalCharge(long days);
    public abstract double getRequiredDeposit();
    public abstract String getSpecificDetails();

    // Encapsulated state transitions
    public void markAsRented() {
        if (!available) {
            throw new IllegalStateException("Vehicle is already rented.");
        }
        this.available = false;
    }

    public void markAsAvailable() {
        this.available = true;
    }

    public String getVehicleId() { return vehicleId; }
    public String getRegistrationNumber() { return registrationNumber; }
    public String getBrand() { return brand; }
    public String getModel() { return model; }
    public double getDailyRate() { return dailyRate; }
    public boolean isAvailable() { return available; }

    @Override
    public String toString() {
        return String.format("[%s] %-4s | Reg: %-10s | %-13s %-11s | Rate: ₹%7.2f/day | %-18s | Status: %s",
                vehicleId, getCategory(), registrationNumber, brand, model, dailyRate,
                getSpecificDetails(), available ? "AVAILABLE" : "RENTED");
    }
}

// ==========================================
// 2. INHERITANCE & POLYMORPHISM: Car & Bike
// ==========================================
class Car extends Vehicle {
    private int seatingCapacity;
    private String fuelType;

    public Car(String id, String regNo, String brand, String model, double dailyRate, int seatingCapacity, String fuelType) {
        super(id, regNo, brand, model, dailyRate);
        this.seatingCapacity = seatingCapacity;
        this.fuelType = fuelType;
    }

    @Override
    public String getCategory() { return "Car"; }

    @Override
    public double calculateRentalCharge(long days) {
        // Car includes a flat ₹300/day insurance fee
        return (getDailyRate() + 300.0) * days;
    }

    @Override
    public double getRequiredDeposit() { return 5000.0; }

    @Override
    public String getSpecificDetails() {
        return seatingCapacity + " Seats, " + fuelType;
    }
}

class Bike extends Vehicle {
    private int engineCC;

    public Bike(String id, String regNo, String brand, String model, double dailyRate, int engineCC) {
        super(id, regNo, brand, model, dailyRate);
        this.engineCC = engineCC;
    }

    @Override
    public String getCategory() { return "Bike"; }

    @Override
    public double calculateRentalCharge(long days) {
        // Bike charges straightforward daily rate
        return getDailyRate() * days;
    }

    @Override
    public double getRequiredDeposit() { return 1000.0; }

    @Override
    public String getSpecificDetails() {
        return engineCC + "cc";
    }
}

// ==========================================
// 3. DOMAIN ENTITIES: Customer, Booking, Invoice
// ==========================================
class Customer {
    private String customerId;
    private String name;
    private String phone;
    private String licenseNumber;

    public Customer(String customerId, String name, String phone, String licenseNumber) {
        this.customerId = customerId;
        this.name = name;
        this.phone = phone;
        this.licenseNumber = licenseNumber;
    }

    public String getCustomerId() { return customerId; }
    public String getName() { return name; }
    public String getPhone() { return phone; }
    public String getLicenseNumber() { return licenseNumber; }

    @Override
    public String toString() {
        return String.format("[%s] %-15s | Phone: %-10s | DL: %s", customerId, name, phone, licenseNumber);
    }
}

class Booking {
    private String bookingId;
    private Customer customer;
    private Vehicle vehicle;
    private LocalDate startDate;
    private LocalDate endDate;
    private String status; // CONFIRMED or RETURNED

    public Booking(String bookingId, Customer customer, Vehicle vehicle, LocalDate startDate, LocalDate endDate) {
        if (endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("End date cannot be before start date.");
        }
        this.bookingId = bookingId;
        this.customer = customer;
        this.vehicle = vehicle;
        this.startDate = startDate;
        this.endDate = endDate;
        this.status = "CONFIRMED";
    }

    public boolean overlapsWith(LocalDate newStart, LocalDate newEnd) {
        if (!status.equals("CONFIRMED")) return false;
        return !startDate.isAfter(newEnd) && !endDate.isBefore(newStart);
    }

    public long getRentalDays() {
        return ChronoUnit.DAYS.between(startDate, endDate) + 1;
    }

    public void markReturned() {
        if (!status.equals("CONFIRMED")) {
            throw new IllegalStateException("Only an active booking can be returned.");
        }
        this.status = "RETURNED";
    }

    public String getBookingId() { return bookingId; }
    public Customer getCustomer() { return customer; }
    public Vehicle getVehicle() { return vehicle; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getEndDate() { return endDate; }
    public String getStatus() { return status; }

    @Override
    public String toString() {
        return String.format("[%s] %s | %s (%s) | %s to %s (%d days) | Status: %s",
                bookingId, customer.getName(), vehicle.getBrand() + " " + vehicle.getModel(),
                vehicle.getVehicleId(), startDate, endDate, getRentalDays(), status);
    }
}

class Invoice {
    private Booking booking;
    private double rentalFee;
    private double deposit;
    private double extraCharge;
    private String returnCondition;

    public Invoice(Booking booking, double extraCharge, String returnCondition) {
        if (extraCharge < 0) {
            throw new IllegalArgumentException("Additional charge cannot be negative.");
        }
        this.booking = booking;
        this.rentalFee = booking.getVehicle().calculateRentalCharge(booking.getRentalDays());
        this.deposit = booking.getVehicle().getRequiredDeposit();
        this.extraCharge = extraCharge;
        this.returnCondition = returnCondition;
    }

    public void printSummary(boolean isFinal) {
        System.out.println("\n================ " + (isFinal ? "FINAL BILL SUMMARY" : "BOOKING INVOICE") + " ================");
        System.out.println("Booking ID   : " + booking.getBookingId());
        System.out.println("Customer     : " + booking.getCustomer().getName());
        System.out.println("Vehicle      : " + booking.getVehicle().getBrand() + " " + booking.getVehicle().getModel()
                + " (" + booking.getVehicle().getCategory() + ")");
        System.out.println("Duration     : " + booking.getStartDate() + " to " + booking.getEndDate()
                + " (" + booking.getRentalDays() + " days)");
        System.out.printf("Rental Fee   : ₹%.2f%n", rentalFee);
        System.out.printf("Deposit      : ₹%.2f%n", deposit);
        if (isFinal) {
            System.out.println("Condition    : " + returnCondition);
            System.out.printf("Extra Charge : ₹%.2f%n", extraCharge);
            System.out.printf("FINAL TOTAL  : ₹%.2f (Deposit adjusted/refunded separately)%n", (rentalFee + extraCharge));
        } else {
            System.out.printf("AMOUNT DUE   : ₹%.2f (Fee + Refundable Deposit)%n", (rentalFee + deposit));
        }
        System.out.println("=====================================================\n");
    }
}

// ==========================================
// 4. SERVICE LAYER: RentalService
// ==========================================
class RentalService {
    private List<Vehicle> vehicles = new ArrayList<>();
    private List<Customer> customers = new ArrayList<>();
    private List<Booking> bookings = new ArrayList<>();
    private int bookingCounter = 1;

    public void addVehicle(Vehicle v) {
        for (Vehicle existing : vehicles) {
            if (existing.getRegistrationNumber().equalsIgnoreCase(v.getRegistrationNumber())) {
                throw new IllegalArgumentException("Registration number '" + v.getRegistrationNumber() + "' already exists!");
            }
            if (existing.getVehicleId().equalsIgnoreCase(v.getVehicleId())) {
                throw new IllegalArgumentException("Vehicle ID '" + v.getVehicleId() + "' already exists!");
            }
        }
        vehicles.add(v);
    }

    public void addCustomer(Customer c) {
        for (Customer existing : customers) {
            if (existing.getCustomerId().equalsIgnoreCase(c.getCustomerId())) {
                throw new IllegalArgumentException("Customer ID '" + c.getCustomerId() + "' already exists!");
            }
        }
        customers.add(c);
    }

    public List<Vehicle> getAllVehicles() { return vehicles; }
    public List<Customer> getAllCustomers() { return customers; }
    public List<Booking> getAllBookings() { return bookings; }

    public Vehicle findVehicleById(String id) {
        return vehicles.stream().filter(v -> v.getVehicleId().equalsIgnoreCase(id)).findFirst().orElse(null);
    }

    public Customer findCustomerById(String id) {
        return customers.stream().filter(c -> c.getCustomerId().equalsIgnoreCase(id)).findFirst().orElse(null);
    }

    public Booking findBookingById(String id) {
        return bookings.stream().filter(b -> b.getBookingId().equalsIgnoreCase(id)).findFirst().orElse(null);
    }

    public List<Vehicle> searchAvailable(String category, LocalDate start, LocalDate end) {
        if (end.isBefore(start)) {
            throw new IllegalArgumentException("End date must be after or equal to start date.");
        }
        List<Vehicle> result = new ArrayList<>();
        for (Vehicle v : vehicles) {
            if (!category.equalsIgnoreCase("ALL") && !v.getCategory().equalsIgnoreCase(category)) continue;
            if (!hasOverlap(v, start, end)) {
                result.add(v);
            }
        }
        return result;
    }

    private boolean hasOverlap(Vehicle v, LocalDate start, LocalDate end) {
        for (Booking b : bookings) {
            if (b.getVehicle().getVehicleId().equalsIgnoreCase(v.getVehicleId()) && b.overlapsWith(start, end)) {
                return true;
            }
        }
        return false;
    }

    public Invoice createBooking(String customerId, String vehicleId, LocalDate start, LocalDate end) {
        Customer c = findCustomerById(customerId);
        Vehicle v = findVehicleById(vehicleId);
        if (c == null) throw new IllegalArgumentException("Customer not found.");
        if (v == null) throw new IllegalArgumentException("Vehicle not found.");
        if (end.isBefore(start)) throw new IllegalArgumentException("End date must be after or equal to start date.");
        if (hasOverlap(v, start, end)) {
            throw new IllegalStateException("Conflict! This vehicle already has a confirmed booking during these dates.");
        }

        String bookingId = "B" + (bookingCounter++);
        Booking booking = new Booking(bookingId, c, v, start, end);
        v.markAsRented();
        bookings.add(booking);
        return new Invoice(booking, 0, "N/A");
    }

    public Invoice returnVehicle(String bookingId, String condition, double extraCharge) {
        Booking b = findBookingById(bookingId);
        if (b == null) throw new IllegalArgumentException("Booking not found.");
        b.markReturned();
        b.getVehicle().markAsAvailable();
        return new Invoice(b, extraCharge, condition);
    }
}

// ==========================================
// 5. CONSOLE APPLICATION: Main
// ==========================================
public class Main {
    private static final Scanner sc = new Scanner(System.in);
    private static final RentalService service = new RentalService();

    public static void main(String[] args) {
        seedSampleData();

        while (true) {
            System.out.println("\n===== VEHICLE RENTAL MANAGEMENT SYSTEM =====");
            System.out.println("1. View All Vehicles");
            System.out.println("2. Register New Vehicle (Car / Bike)");
            System.out.println("3. View All Customers");
            System.out.println("4. Register New Customer");
            System.out.println("5. Search Available Vehicles by Date");
            System.out.println("6. Create Rental Booking");
            System.out.println("7. Return Vehicle & Generate Final Bill");
            System.out.println("8. View All Bookings");
            System.out.println("9. Exit");
            System.out.print("Enter your choice: ");

            int choice = readInt();
            try {
                switch (choice) {
                    case 1 -> listVehicles();
                    case 2 -> registerVehicle();
                    case 3 -> listCustomers();
                    case 4 -> registerCustomer();
                    case 5 -> searchVehicles();
                    case 6 -> bookVehicle();
                    case 7 -> returnVehicle();
                    case 8 -> listBookings();
                    case 9 -> {
                        System.out.println("Exiting system. Goodbye!");
                        return;
                    }
                    default -> System.out.println("Invalid choice. Please select 1-9.");
                }
            } catch (Exception e) {
                System.out.println("ERROR: " + e.getMessage());
            }
        }
    }

    private static void seedSampleData() {
        service.addVehicle(new Car("V1", "TN38AB1234", "Hyundai", "i20", 1500, 5, "Petrol"));
        service.addVehicle(new Car("V2", "TN38CD5678", "Toyota", "Innova", 2800, 7, "Diesel"));
        service.addVehicle(new Bike("V3", "TN38EF9012", "Royal Enfield", "Classic 350", 800, 350));
        service.addVehicle(new Bike("V4", "TN38GH3456", "Honda", "Activa", 400, 110));
        service.addCustomer(new Customer("C1", "Arun Kumar", "9876543210", "TN38-2021-001122"));
    }

    private static void listVehicles() {
        System.out.println("\n--- Vehicle Inventory ---");
        if (service.getAllVehicles().isEmpty()) {
            System.out.println("No vehicles registered.");
        } else {
            service.getAllVehicles().forEach(System.out::println);
        }
    }

    private static void listCustomers() {
        System.out.println("\n--- Registered Customers ---");
        if (service.getAllCustomers().isEmpty()) {
            System.out.println("No customers registered.");
        } else {
            service.getAllCustomers().forEach(System.out::println);
        }
    }

    private static void listBookings() {
        System.out.println("\n--- All Bookings ---");
        if (service.getAllBookings().isEmpty()) {
            System.out.println("No bookings found.");
        } else {
            service.getAllBookings().forEach(System.out::println);
        }
    }

    private static void registerVehicle() {
        System.out.print("Type (1=Car, 2=Bike): ");
        int type = readInt();
        if (type != 1 && type != 2) {
            System.out.println("Invalid vehicle type.");
            return;
        }
        System.out.print("Vehicle ID (e.g. V5): ");
        String id = sc.nextLine().trim();
        System.out.print("Registration Number: ");
        String reg = sc.nextLine().trim();
        System.out.print("Brand: ");
        String brand = sc.nextLine().trim();
        System.out.print("Model: ");
        String model = sc.nextLine().trim();
        System.out.print("Daily Rate: ");
        double rate = readDouble();

        if (type == 1) {
            System.out.print("Seating Capacity: ");
            int seats = readInt();
            System.out.print("Fuel Type (Petrol/Diesel/EV): ");
            String fuel = sc.nextLine().trim();
            service.addVehicle(new Car(id, reg, brand, model, rate, seats, fuel));
        } else {
            System.out.print("Engine CC: ");
            int cc = readInt();
            service.addVehicle(new Bike(id, reg, brand, model, rate, cc));
        }
        System.out.println("Vehicle registered successfully!");
    }

    private static void registerCustomer() {
        System.out.print("Customer ID (e.g. C2): ");
        String id = sc.nextLine().trim();
        System.out.print("Name: ");
        String name = sc.nextLine().trim();
        System.out.print("Phone: ");
        String phone = sc.nextLine().trim();
        System.out.print("Driving License No: ");
        String dl = sc.nextLine().trim();
        service.addCustomer(new Customer(id, name, phone, dl));
        System.out.println("Customer registered successfully!");
    }

    private static void searchVehicles() {
        System.out.print("Category (Car / Bike / ALL): ");
        String cat = sc.nextLine().trim();
        LocalDate start = readDate("Start Date (YYYY-MM-DD): ");
        LocalDate end = readDate("End Date (YYYY-MM-DD): ");

        List<Vehicle> available = service.searchAvailable(cat, start, end);
        System.out.println("\n--- Available Vehicles ---");
        if (available.isEmpty()) {
            System.out.println("No available vehicles found for the selected criteria.");
        } else {
            available.forEach(System.out::println);
        }
    }

    private static void bookVehicle() {
        listCustomers();
        System.out.print("Enter Customer ID: ");
        String custId = sc.nextLine().trim();
        listVehicles();
        System.out.print("Enter Vehicle ID: ");
        String vehId = sc.nextLine().trim();
        LocalDate start = readDate("Start Date (YYYY-MM-DD): ");
        LocalDate end = readDate("End Date (YYYY-MM-DD): ");

        Invoice invoice = service.createBooking(custId, vehId, start, end);
        System.out.println("Booking confirmed!");
        invoice.printSummary(false);
    }

    private static void returnVehicle() {
        listBookings();
        System.out.print("Enter Booking ID (e.g. B1): ");
        String bId = sc.nextLine().trim();
        System.out.print("Return Condition (e.g. Good / Minor scratch): ");
        String cond = sc.nextLine().trim();
        System.out.print("Additional Charge (0 if none): ");
        double extra = readDouble();

        Invoice finalInvoice = service.returnVehicle(bId, cond, extra);
        System.out.println("Vehicle returned successfully!");
        finalInvoice.printSummary(true);
    }

    private static int readInt() {
        while (true) {
            try {
                return Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.print("Please enter a valid number: ");
            }
        }
    }

    private static double readDouble() {
        while (true) {
            try {
                return Double.parseDouble(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.print("Please enter a valid amount: ");
            }
        }
    }

    private static LocalDate readDate(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return LocalDate.parse(sc.nextLine().trim());
            } catch (DateTimeParseException e) {
                System.out.println("Invalid date format. Please use YYYY-MM-DD.");
            }
        }
    }
}

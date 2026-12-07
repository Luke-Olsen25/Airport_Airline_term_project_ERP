package erp.AircraftManagement;

import erp.AircraftManagement.state.AircraftState;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

/**
 * Adapter Pattern: Client
 * Depends only on the Target interface (IFlightScheduleChecker), remaining completely decoupled
 * from FlightScheduleFileReader and the pipe-delimited format of scheduled_flights.txt.
 *
 * State Pattern: Client
 * Asks the Aircraft (Context) to startMaintenance()/completeMaintenance() and lets its
 * current AircraftState decide what happens, instead of checking AircraftStatus values.
 */
public class MaintenanceService {
    private final IMaintenanceRepository maintenanceRepository;
    private final IAircraftRepository aircraftRepository;

    // Adapter Pattern: Target Interface
    private final IFlightScheduleChecker flightScheduleChecker;

    // Adapter Pattern: Dependency Injection
    // Receives any implementation of IFlightScheduleChecker
    public MaintenanceService(IMaintenanceRepository maintenanceRepository, IAircraftRepository aircraftRepository,
                              IFlightScheduleChecker flightScheduleChecker) {
        this.maintenanceRepository = maintenanceRepository;
        this.aircraftRepository = aircraftRepository;
        this.flightScheduleChecker = flightScheduleChecker;
        this.maintenanceRepository.initializeStorage();
    }

    // ===================== BUSINESS LOGIC =====================

    public MaintenanceRecord scheduleMaintenance(String tailNumber, MaintenanceType type, String startDate, String description)
            throws FlightConflictException {

        Aircraft aircraft = aircraftRepository.findByTailNumber(tailNumber)
                .orElseThrow(() -> new IllegalArgumentException("Aircraft " + tailNumber + " is not registered."));

        // State Pattern: the aircraft's current state decides whether it can enter maintenance
        // (RetiredState throws). The change is in memory only until updateAircraft() below.
        AircraftState previousState = aircraft.getState();
        aircraft.startMaintenance();

        if (maintenanceRepository.findScheduledByTailNumber(tailNumber).isPresent()) {
            throw new IllegalStateException("Aircraft " + tailNumber + " already has open maintenance scheduled.");
        }

        // Calls the Target interface method without knowing how or where flight schedules are stored.
        if (flightScheduleChecker.hasActiveFlight(tailNumber)) {
            throw new FlightConflictException("Aircraft " + tailNumber
                    + " is assigned to an active flight. Maintenance cannot be scheduled.");
        }

        if (!aircraftRepository.updateAircraft(aircraft)) {
            throw new IllegalStateException("Failed to update aircraft status in storage.");
        }

        MaintenanceRecord record = new MaintenanceRecord(tailNumber, type, startDate, description);
        if (!maintenanceRepository.save(record)) {
            // Roll back so the two files stay consistent
            aircraft.changeState(previousState);
            aircraftRepository.updateAircraft(aircraft);
            throw new IllegalStateException("Failed to write maintenance log. Aircraft status rolled back.");
        }
        return record;
    }

    public MaintenanceRecord completeMaintenance(String tailNumber) {
        Aircraft aircraft = aircraftRepository.findByTailNumber(tailNumber)
                .orElseThrow(() -> new IllegalArgumentException("Aircraft " + tailNumber + " is not registered."));

        MaintenanceRecord record = maintenanceRepository.findScheduledByTailNumber(tailNumber)
                .orElseThrow(() -> new IllegalStateException("No SCHEDULED maintenance found for " + tailNumber + "."));

        // State Pattern: the aircraft's current state performs the return-to-service transition.
        AircraftState previousState = aircraft.getState();
        aircraft.completeMaintenance();
        if (!aircraftRepository.updateAircraft(aircraft)) {
            throw new IllegalStateException("Failed to update aircraft status in storage.");
        }

        record.markCompleted();
        if (!maintenanceRepository.update(record)) {
            aircraft.changeState(previousState);
            aircraftRepository.updateAircraft(aircraft);
            throw new IllegalStateException("Failed to update maintenance log. Aircraft status rolled back.");
        }
        return record;
    }

    // ===================== TERMINAL HANDLERS =====================

    public void handleScheduleMaintenance(Scanner scanner) {
        System.out.println("\n--- SCHEDULE AIRCRAFT MAINTENANCE ---");
        System.out.print("Enter Tail Number (e.g., N12345): ");
        String tailNumber = scanner.nextLine().trim();

        MaintenanceType type = promptMaintenanceType(scanner);
        if (type == null) {
            System.out.println("\n[ABORTED] Invalid maintenance type selection.");
            pause(scanner);
            return;
        }

        System.out.print("Enter Start Date (YYYY-MM-DD, blank for today): ");
        String dateInput = scanner.nextLine().trim();
        String startDate;
        try {
            startDate = dateInput.isEmpty() ? LocalDate.now().toString() : LocalDate.parse(dateInput).toString();
        } catch (DateTimeParseException e) {
            System.out.println("\n[ABORTED] Invalid date format: " + dateInput);
            pause(scanner);
            return;
        }

        System.out.print("Enter Description: ");
        String description = scanner.nextLine();

        try {
            MaintenanceRecord record = scheduleMaintenance(tailNumber, type, startDate, description);
            System.out.println("\n[SUCCESS] Maintenance " + record.getRecordId() + " scheduled for " + tailNumber
                    + ". Aircraft status set to IN_MAINTENANCE.");
        } catch (FlightConflictException e) {
            System.out.println("\n[CONFLICT] " + e.getMessage());
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("\n[ERROR] " + e.getMessage());
        }
        pause(scanner);
    }

    public void handleCompleteMaintenance(Scanner scanner) {
        System.out.println("\n--- COMPLETE AIRCRAFT MAINTENANCE ---");
        System.out.print("Enter Tail Number (e.g., N12345): ");
        String tailNumber = scanner.nextLine().trim();

        try {
            MaintenanceRecord record = completeMaintenance(tailNumber);
            System.out.println("\n[SUCCESS] Maintenance " + record.getRecordId() + " completed. Aircraft "
                    + tailNumber + " is now ACTIVE.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("\n[ERROR] " + e.getMessage());
        }
        pause(scanner);
    }

    private MaintenanceType promptMaintenanceType(Scanner scanner) {
        MaintenanceType[] types = MaintenanceType.values();
        System.out.println("Select Maintenance Type:");
        for (int i = 0; i < types.length; i++) {
            System.out.println("     " + (i + 1) + ". " + types[i].name());
        }
        System.out.print("===> ");
        try {
            int choice = Integer.parseInt(scanner.nextLine().trim());
            return (choice >= 1 && choice <= types.length) ? types[choice - 1] : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private void pause(Scanner scanner) {
        System.out.print("\nPress Enter to return to Main Menu...");
        scanner.nextLine();
    }
}

package erp;

import erp.AircraftManagement.AircraftFileRepository;
import erp.AircraftManagement.AircraftManagementService;
import erp.AircraftManagement.MaintenanceFileRepository;
import erp.AircraftManagement.MaintenanceService;
import erp.AircraftManagement.ScheduledFlightFileAdapter;
import erp.FlightManagement.FlightManagementService;
import erp.HumanResources.EmployeeFileRepository;
import erp.HumanResources.HumanResourcesService;
import erp.TicketSales.FlightFileRepository;
import erp.TicketSales.TicketFileRepository;
import erp.TicketSales.TicketSalesService;
import erp.TicketSales.TicketSalesTerminal;
import java.util.Scanner;

public class terminal_ui {

    private static final AircraftFileRepository aircraftRepository = new AircraftFileRepository();

    private static AircraftManagementService aircraftService = new AircraftManagementService(aircraftRepository);

    private static MaintenanceService maintenanceService = new MaintenanceService(new MaintenanceFileRepository(),
            aircraftRepository, new ScheduledFlightFileAdapter());

    private static HumanResourcesService hrService = new HumanResourcesService(new EmployeeFileRepository());

    private static FlightManagementService flightService = new FlightManagementService(
            new erp.FlightManagement.FlightFileRepository(),
            aircraftRepository);

    private static TicketSalesTerminal ticketSalesTerminal = new TicketSalesTerminal(
            new TicketSalesService(new FlightFileRepository(), new TicketFileRepository()));

    public static void run() {
        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        while (running) {
            System.out.println("MAIN                   ERP Main Menu");
            System.out.println("\nSelect one of the following:");
            System.out.println("\n   === AIRCRAFT MANAGEMENT ===");
            System.out.println("     1. Register New Aircraft");
            System.out.println("     2. View Registered Aircrafts");
            System.out.println("     3. Delete Registered Aircraft");
            System.out.println("     4. Schedule Maintenance");
            System.out.println("     5. Complete Maintenance");
            System.out.println("\n   === FLIGHT MANAGEMENT ===");
            System.out.println("     6. Schedule Flight");
            System.out.println("     7. View Scheduled Flights");
            System.out.println("     8. Update Flight");
            System.out.println("\n   === TICKET SALES ===");
            System.out.println("     9. Purchase Ticket");
            System.out.println("     10. Cancel Booking");
            System.out.println("\n   === AIRPORT OPERATIONS ===");
            System.out.println("     11. Assign Gate");
            System.out.println("     12. View Gate Assignments");
            System.out.println("     13. Update Gate Assignment");
            System.out.println("\n   === HUMAN RESOURCES ===");
            System.out.println("     14. Hire New employee");
            System.out.println("     15. View Current Employees");
            System.out.println("     16. Assign Employee to Flight");
            System.out.println("     17. Assign Employee to Gate");
            System.out.println("\n     90. Sign Off\n");
            System.out.print("Selection or command\n===> ");

            String choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    aircraftService.handleRegistration(scanner);
                    break;
                case "2":
                    aircraftService.handleViewAircrafts(scanner);
                    break;
                case "3":
                    aircraftService.handleDeleteAircraft(scanner);
                    break;
                case "4":
                    maintenanceService.handleScheduleMaintenance(scanner);
                    break;
                case "5":
                    maintenanceService.handleCompleteMaintenance(scanner);
                    break;
                case "6":
                    flightService.handleScheduling(scanner);
                    break;
                case "7":
                    flightService.showScheduledFlights();
                    break;
                case "8":
                    flightService.handleUpdate(scanner);
                    break;
                case "9":
                    ticketSalesTerminal.handlePurchaseTicket(scanner);
                    break;
                case "10":
                    ticketSalesTerminal.handleCancelBooking(scanner);
                    break;
                case "11":
                    airport_ops.assignGate(scanner);
                    break;
                case "12":
                    airport_ops.showAssignments();
                    break;
                case "13":
                    airport_ops.updateGate(scanner);
                    break;
                case "14":
                    hrService.handleHiring(scanner);
                    break;
                case "15":
                    hrService.handleViewEmployees(scanner);
                    break;
                case "16":
                    hrService.handleAssignFlight(scanner);
                    break;
                case "17":
                    hrService.handleAssignGate(scanner);
                    break;
                case "90":
                    running = false;
                    System.out.println("Signing off...");
                    break;
                default:
                    System.out.println("\nInvalid selection. Press Enter to try again.");
                    scanner.nextLine();
            }
        }
        scanner.close();
    }
}

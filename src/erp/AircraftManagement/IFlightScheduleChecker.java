package erp.AircraftManagement;

/**
 * Adapter Pattern: Target Interface
 * Defines the domain-specific interface that MaintenanceService expects.
 * Asks for a boolean checking if tailNumber is assigned to an active flight, hiding all flight file details.
 */
public interface IFlightScheduleChecker {
    boolean hasActiveFlight(String tailNumber);
}

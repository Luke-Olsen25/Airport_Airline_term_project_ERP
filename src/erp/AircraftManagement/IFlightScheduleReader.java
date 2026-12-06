package erp.AircraftManagement;

import java.util.List;

/**
 * Adapter Pattern: Adaptee Interface
 * Represents the "incompatible interface" for reading flight schedules.
 * Returns a List<String> of active flight IDs rather than the boolean that MaintenanceService expects.
 */
public interface IFlightScheduleReader {
    /** Returns IDs of flights with status "Scheduled" or "In-Flight" that use this aircraft. */
    List<String> findActiveFlightIds(String tailNumber);
}

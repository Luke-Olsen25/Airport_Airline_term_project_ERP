package erp.AircraftManagement;

/**
 * Adapter Pattern: Adapter Implementation
 * Wraps the Adaptee (IFlightScheduleReader) and implements the Target interface (IFlightScheduleChecker)
 * so MaintenanceService can check for flight conflicts without depending on scheduled_flights.txt.
 */
public class ScheduledFlightFileAdapter implements IFlightScheduleChecker {
    private final IFlightScheduleReader flightScheduleReader;

    public ScheduledFlightFileAdapter() {
        this(new FlightScheduleFileReader());
    }

    public ScheduledFlightFileAdapter(String flightsFilePath) {
        this(new FlightScheduleFileReader(flightsFilePath));
    }

    public ScheduledFlightFileAdapter(IFlightScheduleReader flightScheduleReader) {
        this.flightScheduleReader = flightScheduleReader;
    }


    /**
     * Translates the Target call hasActiveFlight(tailNumber) into the Adaptee's findActiveFlightIds(tailNumber)
     * and converts the incompatible List<String> result into a boolean.
     * @param tailNumber the tail number of the aircraft to check for active flights
     * @return true if the aircraft is assigned to any active flight, false otherwise
     */
    @Override
    public boolean hasActiveFlight(String tailNumber) {
        if (tailNumber == null || tailNumber.trim().isEmpty()) {
            return false;
        }
        return !flightScheduleReader.findActiveFlightIds(tailNumber).isEmpty();
    }
}

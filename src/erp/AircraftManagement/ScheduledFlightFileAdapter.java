package erp.AircraftManagement;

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

    @Override
    public boolean hasActiveFlight(String tailNumber) {
        if (tailNumber == null || tailNumber.trim().isEmpty()) {
            return false;
        }
        return !flightScheduleReader.findActiveFlightIds(tailNumber).isEmpty();
    }
}

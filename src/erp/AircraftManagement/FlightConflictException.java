package erp.AircraftManagement;

public class FlightConflictException extends IllegalStateException {
    private static final long serialVersionUID = 1L;

    public FlightConflictException(String message) {
        super(message);
    }
}

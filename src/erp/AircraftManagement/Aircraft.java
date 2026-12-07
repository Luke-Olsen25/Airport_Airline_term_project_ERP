package erp.AircraftManagement;

import erp.AircraftManagement.state.AircraftState;
import erp.AircraftManagement.state.GroundedPendingInspectionState;

/**
 * State Pattern: Context
 * Holds its current AircraftState and delegates every status-dependent action to it.
 * Services call startMaintenance(), completeMaintenance() and isAvailableForFlight()
 * instead of checking AircraftStatus values themselves.
 */
public class Aircraft {
    private String tailNumber;
    private String manufacturer;
    private String model;
    private String serialNumber;
    private int maxFlightRange;
    private int seatingCapacity;
    private AircraftState state;

    public Aircraft(String tailNumber, String manufacturer, String model, String serialNumber, int maxFlightRange, int seatingCapacity) {
        this.tailNumber = tailNumber;
        this.manufacturer = manufacturer;
        this.model = model;
        this.serialNumber = serialNumber;
        this.maxFlightRange = maxFlightRange;
        this.seatingCapacity = seatingCapacity;
        this.state = new GroundedPendingInspectionState(this);
    }

    public String getTailNumber() {
        return tailNumber;
    }

    public String getSerialNumber() {
        return serialNumber;
    }

    public int getMaxFlightRange() {
        return maxFlightRange;
    }

    public int getSeatingCapacity() {
        return seatingCapacity;
    }

    public AircraftStatus getStatus() {
        return state.getStatus();
    }

    // ===================== STATE PATTERN =====================

    public AircraftState getState() {
        return state;
    }

    /** Switches to another state. Called by the states on a transition, and by services to roll back. */
    public void changeState(AircraftState state) {
        this.state = state;
    }

    /** Puts the aircraft into maintenance; throws IllegalStateException if its state forbids it. */
    public void startMaintenance() {
        state.startMaintenance();
    }

    /** Returns the aircraft to service after its maintenance is completed. */
    public void completeMaintenance() {
        state.completeMaintenance();
    }

    /** Whether the aircraft may be assigned to a flight. */
    public boolean isAvailableForFlight() {
        return state.isAvailableForFlight();
    }

    // ===================== FILE STORAGE =====================

    public static Aircraft fromFileRecord(String line) {
        String[] d = line.split(",", -1);
        if (d.length != 7) {
            throw new IllegalArgumentException("Malformed aircraft record: " + line);
        }
        Aircraft aircraft = new Aircraft(d[0], d[1], d[2], d[3],
                Integer.parseInt(d[4].trim()), Integer.parseInt(d[5].trim()));
        AircraftStatus savedStatus = AircraftStatus.valueOf(d[6].trim());
        aircraft.changeState(AircraftState.forStatus(savedStatus, aircraft));
        return aircraft;
    }

    public String toFileRecord() {
        return String.join(",",
                tailNumber,
                manufacturer,
                model,
                serialNumber,
                String.valueOf(maxFlightRange),
                String.valueOf(seatingCapacity),
                getStatus().name()
        );
    }
}

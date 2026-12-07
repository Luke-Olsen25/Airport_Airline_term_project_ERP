package erp.AircraftManagement.state;

import erp.AircraftManagement.Aircraft;
import erp.AircraftManagement.AircraftStatus;

/**
 * State Pattern: State
 * Declares the actions whose behavior depends on an aircraft's lifecycle status.
 * Each concrete state keeps a back-reference to its context (Aircraft) and moves the
 * aircraft to its next state by calling aircraft.changeState(...).
 */
public abstract class AircraftState {
    protected final Aircraft aircraft;

    protected AircraftState(Aircraft aircraft) {
        this.aircraft = aircraft;
    }

    /** The status saved to aircrafts.txt and shown to users. */
    public abstract AircraftStatus getStatus();

    /** Puts the aircraft into maintenance, or throws IllegalStateException if this state forbids it. */
    public abstract void startMaintenance();

    /** Returns the aircraft to service once its scheduled maintenance is completed. */
    public abstract void completeMaintenance();

    /** Whether the aircraft may be assigned to a flight. */
    public abstract boolean isAvailableForFlight();

    /** Builds the state object for a saved status, e.g. when loading aircrafts.txt. */
    public static AircraftState forStatus(AircraftStatus status, Aircraft aircraft) {
        switch (status) {
            case GROUNDED_PENDING_INSPECTION:
                return new GroundedPendingInspectionState(aircraft);
            case ACTIVE:
                return new ActiveState(aircraft);
            case IN_MAINTENANCE:
                return new InMaintenanceState(aircraft);
            case RETIRED:
                return new RetiredState(aircraft);
            default:
                throw new IllegalArgumentException("Unknown aircraft status: " + status);
        }
    }
}

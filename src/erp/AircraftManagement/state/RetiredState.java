package erp.AircraftManagement.state;

import erp.AircraftManagement.Aircraft;
import erp.AircraftManagement.AircraftStatus;

/**
 * State Pattern: Concrete State
 * An aircraft taken out of the fleet. It cannot fly and cannot be scheduled for maintenance.
 */
public class RetiredState extends AircraftState {

    public RetiredState(Aircraft aircraft) {
        super(aircraft);
    }

    @Override
    public AircraftStatus getStatus() {
        return AircraftStatus.RETIRED;
    }

    @Override
    public void startMaintenance() {
        throw new IllegalStateException("Aircraft " + aircraft.getTailNumber()
                + " is RETIRED and cannot be maintained.");
    }

    @Override
    public void completeMaintenance() {
        // Kept from the pre-State behavior: completing an open maintenance record
        // always returned the aircraft to ACTIVE, whatever its status.
        aircraft.changeState(new ActiveState(aircraft));
    }

    @Override
    public boolean isAvailableForFlight() {
        return false;
    }
}

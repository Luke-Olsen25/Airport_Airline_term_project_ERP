package erp.AircraftManagement.state;

import erp.AircraftManagement.Aircraft;
import erp.AircraftManagement.AircraftStatus;

/**
 * State Pattern: Concrete State
 * An aircraft in service. It is the only state that can be assigned to flights.
 */
public class ActiveState extends AircraftState {

    public ActiveState(Aircraft aircraft) {
        super(aircraft);
    }

    @Override
    public AircraftStatus getStatus() {
        return AircraftStatus.ACTIVE;
    }

    @Override
    public void startMaintenance() {
        aircraft.changeState(new InMaintenanceState(aircraft));
    }

    @Override
    public void completeMaintenance() {
        // Already in service; stays ACTIVE.
    }

    @Override
    public boolean isAvailableForFlight() {
        return true;
    }
}

package erp.AircraftManagement.state;

import erp.AircraftManagement.Aircraft;
import erp.AircraftManagement.AircraftStatus;

/**
 * State Pattern: Concrete State
 * An aircraft with maintenance under way. It cannot fly; completing the
 * maintenance returns it to service as ACTIVE.
 */
public class InMaintenanceState extends AircraftState {

    public InMaintenanceState(Aircraft aircraft) {
        super(aircraft);
    }

    @Override
    public AircraftStatus getStatus() {
        return AircraftStatus.IN_MAINTENANCE;
    }

    @Override
    public void startMaintenance() {
        // Already in maintenance; stays IN_MAINTENANCE.
    }

    @Override
    public void completeMaintenance() {
        aircraft.changeState(new ActiveState(aircraft));
    }

    @Override
    public boolean isAvailableForFlight() {
        return false;
    }
}

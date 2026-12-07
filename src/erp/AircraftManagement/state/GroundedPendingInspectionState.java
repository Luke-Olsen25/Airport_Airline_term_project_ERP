package erp.AircraftManagement.state;

import erp.AircraftManagement.Aircraft;
import erp.AircraftManagement.AircraftStatus;

/**
 * State Pattern: Concrete State
 * A newly registered aircraft. It cannot fly until it has been through maintenance
 * (for example an INSPECTION), which returns it to service as ACTIVE.
 */
public class GroundedPendingInspectionState extends AircraftState {

    public GroundedPendingInspectionState(Aircraft aircraft) {
        super(aircraft);
    }

    @Override
    public AircraftStatus getStatus() {
        return AircraftStatus.GROUNDED_PENDING_INSPECTION;
    }

    @Override
    public void startMaintenance() {
        aircraft.changeState(new InMaintenanceState(aircraft));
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

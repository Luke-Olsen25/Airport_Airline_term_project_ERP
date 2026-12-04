package erp.HumanResources.Strategy;

import erp.HumanResources.EmployeeRole;
import erp.HumanResources.IFlightScheduleLookup;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/**
 * Assigns flight crew (pilots, co-pilots, flight attendants, maintenance technicians)
 * to flights scheduled by Flight Management.
 */
public class FlightAssignmentStrategy implements AssignmentStrategy {
    private static final Set<EmployeeRole> FLIGHT_ROLES = EnumSet.of(
            EmployeeRole.PILOT, EmployeeRole.CO_PILOT,
            EmployeeRole.FLIGHT_ATTENDANT, EmployeeRole.MAINTENANCE_TECHNICIAN);

    private final IFlightScheduleLookup flightSchedule;

    public FlightAssignmentStrategy(IFlightScheduleLookup flightSchedule) {
        this.flightSchedule = flightSchedule;
    }

    @Override
    public String getTargetName() {
        return "flight";
    }

    @Override
    public String getTargetListLabel() {
        return "Scheduled Flights";
    }

    @Override
    public String getTargetDescription() {
        return "scheduled flight";
    }

    @Override
    public String getNoEmployeesMessage() {
        return "No active pilots, co-pilots, flight attendants, or maintenance technicians found.";
    }

    @Override
    public Set<EmployeeRole> getEligibleRoles() {
        return FLIGHT_ROLES;
    }

    @Override
    public List<String> getValidTargetIds() {
        return flightSchedule.getScheduledFlightIds();
    }
}

package erp.HumanResources.Strategy;

import erp.HumanResources.EmployeeRole;
import erp.HumanResources.IGateLookup;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/**
 * Assigns gate agents to gates owned by Airport Operations.
 */
public class GateAssignmentStrategy implements AssignmentStrategy {
    private static final Set<EmployeeRole> GATE_ROLES = EnumSet.of(EmployeeRole.GATE_AGENT);

    private final IGateLookup gateLookup;

    public GateAssignmentStrategy(IGateLookup gateLookup) {
        this.gateLookup = gateLookup;
    }

    @Override
    public String getTargetName() {
        return "gate";
    }

    @Override
    public String getTargetListLabel() {
        return "Gates";
    }

    @Override
    public String getTargetDescription() {
        return "gate";
    }

    @Override
    public String getNoEmployeesMessage() {
        return "No active gate agents found.";
    }

    @Override
    public Set<EmployeeRole> getEligibleRoles() {
        return GATE_ROLES;
    }

    @Override
    public List<String> getValidTargetIds() {
        return gateLookup.getGateIds();
    }
}

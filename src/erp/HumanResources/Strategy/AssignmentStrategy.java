package erp.HumanResources.Strategy;

import erp.HumanResources.EmployeeRole;

import java.util.List;
import java.util.Set;

/**
 * Strategy for one kind of employee assignment (a flight or a gate).
 * HumanResourcesService runs the same assignment steps for every kind and asks the
 * strategy for whatever differs: who can be assigned, what can be assigned, and the wording.
 */
public interface AssignmentStrategy {

    // Singular name of the target, e.g. "flight" or "gate"
    String getTargetName();

    // Heading for the list of valid target IDs, e.g. "Scheduled Flights"
    String getTargetListLabel();

    // Used in "No <description> found with ID (...)", e.g. "scheduled flight"
    String getTargetDescription();

    // Shown when no active employee holds an eligible role
    String getNoEmployeesMessage();

    // Roles allowed to take this kind of assignment
    Set<EmployeeRole> getEligibleRoles();

    // IDs that can currently be assigned, as the owning department stores them
    List<String> getValidTargetIds();

    default boolean isEligible(EmployeeRole role) {
        return getEligibleRoles().contains(role);
    }
}

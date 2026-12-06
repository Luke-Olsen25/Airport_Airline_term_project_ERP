# Human Resources: Strategy Pattern (Iteration 3)

This package applies the [Strategy pattern](https://refactoring.guru/design-patterns/strategy) to the **Assign Employee to Flight or Gate** feature.

## What it adds

| File | Role in the pattern | Purpose |
|------|---------------------|---------|
| `AssignmentStrategy.java` | Strategy interface | Lists everything that differs between kinds of assignment: eligible roles, valid target IDs, and the wording used in prompts and errors. |
| `FlightAssignmentStrategy.java` | Concrete strategy | Pilots, co-pilots, flight attendants and maintenance technicians can be assigned to flights. Valid IDs come from `IFlightScheduleLookup` (Flight Management's scheduled flights). |
| `GateAssignmentStrategy.java` | Concrete strategy | Gate agents can be assigned to gates. Valid IDs come from `IGateLookup` (Airport Operations' gates). |

`HumanResourcesService` is the **context**. It owns the assignment steps and hands off the parts that vary to whichever strategy it is given.

## How it works

```
terminal_ui ──► HumanResourcesService (context)
                  handleAssignFlight() ──┐
                  handleAssignGate()  ───┤  
                                         ▼
                  handleAssignment(scanner, strategy)   
                  assign(id, target, strategy)          
                                         │ asks
                                         ▼
                  «interface» AssignmentStrategy
                     ├── FlightAssignmentStrategy ──► IFlightScheduleLookup
                     └── GateAssignmentStrategy   ──► IGateLookup
```

1. The service's constructor builds one `FlightAssignmentStrategy` and one `GateAssignmentStrategy` from the lookups it is given.
2. `handleAssignFlight` and `handleAssignGate` pass the matching strategy to `handleAssignment`.
3. `handleAssignment` runs the same steps for every kind of assignment:
   - list the active employees whose role the strategy accepts (`isEligible`)
   - ask for an employee ID
   - list the strategy's valid target IDs (`getValidTargetIds`)
   - ask for a target ID
   - call `assign`
4. `assign` applies the same rules every time: the employee exists, is active and has an eligible role, the target ID is valid, and the employee isn't already assigned to it. The strategy only supplies the roles, the IDs and the wording.

The public methods `assignEmployeeToFlight` and `assignEmployeeToGate` work the same way. Each one calls `assign` with its strategy.

## Changes to the main HR files

Only `HumanResourcesService.java` changed. `terminal_ui.java`, `Employee`, the repository and the lookups are untouched. Behavior, prompts and messages are the same as before.

| Before | After |
|--------|-------|
| `FLIGHT_ROLES` and `GATE_ROLES` constants in the service | Moved into `FlightAssignmentStrategy` and `GateAssignmentStrategy` |
| `flightSchedule` and `gateLookup` fields | Replaced by `flightAssignment` and `gateAssignment` strategy fields, built in the existing constructor (both constructor signatures are the same) |
| `handleAssignment(scanner, kind, roles, noEmployeesMessage, validIds, validIdsLabel)` with `kind` as the string `"FLIGHT"` or `"GATE"` | `handleAssignment(scanner, strategy)` |
| `kind.equals("FLIGHT") ? assignEmployeeToFlight(...) : assignEmployeeToGate(...)` | `assign(employeeId, targetId, strategy)` |
| `assign(employeeId, targetId, roles, noun, validIds, validIdsNoun)` | `assign(employeeId, targetId, strategy)` |
| `getEligibleEmployees(Set<EmployeeRole> roles)` | `getEligibleEmployees(AssignmentStrategy strategy)` |
| Imports of `EnumSet` and `Set` | Removed; the service imports the three strategy classes instead |

## Benefits

- **No string flag.** The service no longer branches on `"FLIGHT"` or `"GATE"`, so a typo in the flag can't send the code down the wrong path.
- **Shorter method signatures.** Six loose parameters that always travelled together are now one object.
- **Open for extension.** A new kind of assignment, such as baggage handlers to baggage carousels, needs a new `AssignmentStrategy` class, plus one strategy field, one short `handleAssign...` method in the service and a menu option. The shared assignment flow and rules don't change (Open/Closed Principle).
- **Each kind's details live in one place.** Everything about flight assignment (roles, ID source, wording) is in one class, and the same goes for gates.
- **Easier to test.** Each strategy can be tested on its own by giving it a stub lookup with fixed IDs, without the file system or the full service.

## Downsides

- **More files.** Three new classes replace a few constants and parameters. With only two kinds of assignment, the old version was shorter.
- **Code is more spread out.** To see what a flight assignment does, you now read both the service and the strategy class.
- **Fixed interface.** If a future kind of assignment needs an extra rule, such as a maximum number of flights per day, the interface needs a new method, and every existing strategy has to implement it or get a default.
- **The wording lives in the strategies.** Messages are pieced together from strategy strings like "flight" and "scheduled flight", so changing a message can mean editing both the service and the strategies.

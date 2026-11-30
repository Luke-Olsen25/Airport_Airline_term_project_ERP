# Design Justification: Assign Employee

## Information Expert

Each responsibility goes to the class that holds the information it needs. `Employee` knows its own status, role and assignments, and `fromText`/`toText` convert it to and from a line of the file, because it knows its own fields. `EmployeeFileRepository` finds and updates employees, because it is the only class that holds `employee.txt`. `FlightScheduleLookup` and `GateLookup` supply the valid flight and gate IDs, because they talk to the departments that own that data. `HumanResourcesService` decides whether an assignment is allowed: the rule needs the employee, the role policy and the list of valid IDs together, and the service is the only class with access to all three.

## Creator

`Employee.fromText` creates `Employee` objects, because it has the data to initialize them. `HumanResourcesService` creates the two lookups, because it is the only class that uses them; a second constructor accepts them from outside so they can be swapped in tests.

## Controller

`HumanResourcesService` stays HR's controller and gains two system operations, `assignEmployeeToFlight` and `assignEmployeeToGate`. The `handleAssign…` methods only prompt and print, so the rules can be tested without a console, and `terminal_ui` only routes the menu choice.

## Low Coupling and Protected Variations

HR reads other departments' data only through `IFlightScheduleLookup` and `IGateLookup`. The two lookup classes are the only HR code that touches Flight Management or Airport Operations, and they call those departments' own repositories instead of parsing their files. If either department changes its format, only one lookup class changes.

## High Cohesion

The lookups return plain lists of IDs, so HR does not take on other departments' data models. Flights and gates share one set of rules (`assign`) and one prompt flow (`handleAssignment`), so the two paths cannot drift apart.

## Other design choices

Flights and gates are stored in one `assignments` field, renamed from `assignedFlights`, because each employee only ever holds one kind depending on their role. The file format did not change. IDs are matched without regard to case but saved exactly as the owning department writes them, so that department can still find them.

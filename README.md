# Swiss Re - Coding Challenge (Application Engineer II)

**Candidate:** Rohit Shakya
**Language:** Java 17
**Build:** Maven

## What this does
Reads a CSV of employees and reports:
- Managers that earn less than 20% above the average salary of their direct subordinates (and by how much).
- Managers that earn more than 50% above that average (and by how much).
- Employees whose reporting line to the CEO contains more than 4 managers (and by how much).

## How to run
Build & test:
```
mvn -q -DskipTests=false test
```

Run with sample CSV included:
```
mvn -q compile exec:java -Dexec.mainClass="com.example.app.Main" -Dexec.args="examples/employees.csv"
```

## Assumptions
1. Salary format: Integer values in the CSV (no currency symbol). Average salary uses double arithmetic.
2. CEO: managerId is empty for CEO. Employees with invalid managerId are still parsed but ignored in reporting-line calculations.
3. Direct subordinates only: Average salary is calculated using only direct subordinates of a manager.
4. Subordinates with unknown/empty salary: Only subordinates with a known, non-null salary are considered for average calculation.
5. Manager salary unknown or zero: If a manager has unknown or zero salary, salary violations are not calculated for them.
6. Zero direct reports: If a manager has zero direct reports, no salary rule applies.
7. Reporting line: Employees with more than 4 managers between them and the CEO are reported.
8. File size: CSV file ≤ 1000 rows; all processing is in-memory.
9. Empty fields: firstName and lastName can be empty; id is mandatory. Missing salary is treated as 0.0 (with warning).

## Project structure
```
/src
  /main/java
    /com/example/employee
      Employee.java
      EmployeeReader.java
      CsvReader.java
      JsonReader.java
      EmployeeReaderFactory.java
    /com/example/analysis
      OrganizationAnalyzer.java
      SalaryViolation.java
      ReportingViolation.java
    /com/example/app
      Main.java
  /test/java
    /com/example/employee
      CsvReaderTest.java
    /com/example/analysis
      OrganizationAnalyzerTest.java
examples/employees.csv
README.md
pom.xml
```

## Notes
- Unit tests use JUnit 5.
- Keep code small and focused on clarity and testability.


## Design Decisions

- Factory Pattern for scalability:
EmployeeReaderFactory is used to select the appropriate reader (CSV, JSON, etc.). Currently, only CSV is implemented because JSON input was not part of the requirement. The factory makes it easy to add new file types in the future without changing the main application logic.

- Maps for fast lookup:
Employee data is stored in employeesById and employeesByManagerId maps. This makes lookups and average salary calculation simple and efficient, avoiding repeated scans.

- Salary calculation logic:
Only subordinates with valid salaries contribute to averages. Managers with zero or null salary are skipped for violation checks to avoid misleading results.

- Warnings for CSV issues:
Missing or invalid salaries, missing IDs, and empty lines trigger warnings but do not stop processing.

## Example Input (examples/employees.csv)

```csv
id,firstName,lastName,salary,managerId
123,Joe,Doe,60000,
124,Martin,Chekov,45000,123
125,Bob,Ronstad,47000,123
300,Alice,Hasacat,50000,124
305,Brett,Hardleaf,30000,300
310,Charlie,Spring,25000,305
320,Diana,Leaf,20000,310
330,Evan,Stone,15000,320
```

## Example Reporting Hierarchy (examples/employees.csv)

```csv
Joe Doe (123)           ← CEO
├─ Martin Chekov (124)
│  └─ Alice Hasacat (300)
│     └─ Brett Hardleaf (305)
│        └─ Charlie Spring (310)
│           └─ Diana Leaf (320)
│              └─ Evan Stone (330)
└─ Bob Ronstad (125)

```

## Example Output (examples/employees.csv)

```csv
--- Salary violations ---
Manager Alice Hasacat (ID 300) earns too much: 5000.00 above maximum.
Manager Martin Chekov (ID 124) earns too little: 15000.00 below minimum.

--- Reporting line violations (more than 4 managers to CEO) ---
Employee Evan Stone (ID 330) has 6 managers to CEO (exceeds by 2).
Employee Diana Leaf (ID 320) has 5 managers to CEO (exceeds by 1).
```
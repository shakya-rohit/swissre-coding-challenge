package com.example.app;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;

import com.example.analysis.OrganizationAnalyzer;
import com.example.analysis.ReportingViolation;
import com.example.analysis.SalaryViolation;
import com.example.employee.Employee;
import com.example.employee.EmployeeReader;
import com.example.employee.EmployeeReaderFactory;

public class Main {
	public static void main(String[] args) throws Exception {
		Path path = args.length > 0 ? Paths.get(args[0]) : Paths.get("examples/employees.csv");

		EmployeeReader reader = EmployeeReaderFactory.getReader(path);
		List<Employee> employees = reader.read(path);

		// Print all employees
		printEmployees(employees);

		OrganizationAnalyzer analyzer = new OrganizationAnalyzer(employees);

		// Print subordinates map
		printSubordinates(analyzer);

		System.out.println("\n--- Salary violations ---");
		List<SalaryViolation> salaryViolations = analyzer.computeSalaryViolations();
		if (salaryViolations.isEmpty()) {
			System.out.println("No salary violations found.");
		} else {
			for (SalaryViolation sv : salaryViolations) {
				String manager = sv.manager.info();
				if (sv.tooHigh) {
					System.out.printf("Manager %s earns too much: %.2f above maximum.%n", manager, sv.difference);
				} else {
					System.out.printf("Manager %s earns too little: %.2f below minimum.%n", manager, sv.difference);
				}
			}
		}
		
		System.out.println("\n--- Reporting line violations (more than 4 managers to CEO) ---");
		List<ReportingViolation> reportingViolations = analyzer.computeReportingLineViolations();
		if (reportingViolations.isEmpty()) {
			System.out.println("No reporting-line violations found.");
		} else {
			for (ReportingViolation rv : reportingViolations) {
				System.out.printf("Employee %s has %d managers to CEO (exceeds by %d).%n", rv.employee.info(),
						rv.totalManagers, rv.extraLevels);
			}
		}
	}

	private static void printSubordinates(OrganizationAnalyzer analyzer) {
		System.out.println("\nSubordinates by Manager:");
		Map<String, List<Employee>> subordinatesMap = analyzer.getSubordinatesByManagerId();
		
		for (Map.Entry<String, List<Employee>> entry : subordinatesMap.entrySet()) {
			String managerId = entry.getKey();
			List<Employee> subs = entry.getValue();
			
			System.out.printf("Manager ID %s has %d subordinate(s):%n", managerId, subs.size());
			for (Employee sub : subs) {
				System.out.printf("  - %s, Salary: %.2f%n", sub.info(), sub.getSalary());
			}
		}
	}

	private static void printEmployees(List<Employee> employees) {
		System.out.println("All Employees:");
		for (Employee e : employees) {
			System.out.println(e);
		}
	}
}

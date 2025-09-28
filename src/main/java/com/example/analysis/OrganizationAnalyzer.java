package com.example.analysis;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.example.employee.Employee;

public class OrganizationAnalyzer {
	
	private static final double MIN_MANAGER_SALARY_FACTOR = 1.2;
    private static final double MAX_MANAGER_SALARY_FACTOR = 1.5;
    public static final int ALLOWED_MANAGERS = 4;

	private final Map<String, Employee> employeesById = new HashMap<>();
	private final Map<String, List<Employee>> subordinatesByManagerId = new HashMap<>();

	public OrganizationAnalyzer(List<Employee> employees) {
		for (Employee e : employees) {
			employeesById.put(e.getId(), e);

			String managerId = e.getManagerId();
			if (managerId != null && !managerId.isEmpty()) {
				subordinatesByManagerId.computeIfAbsent(managerId, k -> new ArrayList<>()).add(e);
			}
		}
	}
	
	// --- Salary violation ---
	public List<SalaryViolation> computeSalaryViolations() {
		List<SalaryViolation> salaryViolations = new ArrayList<>();

		for (Map.Entry<String, List<Employee>> entry : subordinatesByManagerId.entrySet()) {
			Employee manager = employeesById.get(entry.getKey());

			if (manager == null|| manager.getSalary() == null) {
				continue;
			}

			List<Employee> subordinates = entry.getValue();
			List<Employee> subordinatesWithSalary = subordinates.stream()
			        .filter(e -> e.getSalary() != null)
			        .toList();
			
			if (subordinatesWithSalary.isEmpty()) {
				 System.out.printf("Warning: Manager %s (ID=%s) has no subordinates with known salary.%n", manager.getFirstName(), manager.getId());
				continue;
			}

			double avgSalary = subordinatesWithSalary.stream().mapToDouble(Employee::getSalary).average().orElse(0.0);
			double minAvgSalary = avgSalary * MIN_MANAGER_SALARY_FACTOR;
			double maxAvgSalary = avgSalary * MAX_MANAGER_SALARY_FACTOR;

			double salary = manager.getSalary();
			if (salary < minAvgSalary) {
				salaryViolations.add(new SalaryViolation(manager, round(minAvgSalary - salary), false));
			} else if (salary > maxAvgSalary) {
				salaryViolations.add(new SalaryViolation(manager, round(salary - maxAvgSalary), true));
			}
		}

		return salaryViolations;
	}
	
	// --- Reporting line violation ---
	public List<ReportingViolation> computeReportingLineViolations() {
		List<ReportingViolation> reportingViolations = new ArrayList<>();
		
		for (Employee e : employeesById.values()) {
			int count = countManagersBetween(e.getId());
			
			if (count > ALLOWED_MANAGERS) {
				reportingViolations.add(new ReportingViolation(e, count - ALLOWED_MANAGERS, count));
			}
		}
		
		return reportingViolations;
	}

	private int countManagersBetween(String empId) {
		int count = 0;
		String curr = empId;
		Set<String> visited = new HashSet<>();
		
		while (true) {
			Employee emp = employeesById.get(curr);
			if (emp == null)
				break;
			
			String managerId = emp.getManagerId();
			if (managerId == null)
				break;
			
			if (visited.contains(curr))
				break;
			
			visited.add(curr);
			count++;
			curr = managerId;
		}
		
		return count;
	}

	private static double round(double v) {
		return Math.round(v * 100.0) / 100.0;
	}

	public Map<String, List<Employee>> getSubordinatesByManagerId() {
		return subordinatesByManagerId;
	}
}

package com.example.analysis;

import com.example.employee.Employee;

public class ReportingViolation {
	public final Employee employee;
	public final int extraLevels;
	public final int totalManagers;

	public ReportingViolation(Employee employee, int extraLevels, int totalManagers) {
		this.employee = employee;
		this.extraLevels = extraLevels;
		this.totalManagers = totalManagers;
	}
}

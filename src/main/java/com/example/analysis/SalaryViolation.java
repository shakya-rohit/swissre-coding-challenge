package com.example.analysis;

import com.example.employee.Employee;

public class SalaryViolation {
	public final Employee manager;
	public final double difference;
	public final boolean tooHigh;

	public SalaryViolation(Employee manager, double difference, boolean tooHigh) {
		this.manager = manager;
		this.difference = difference;
		this.tooHigh = tooHigh;
	}
}

package com.example.employee;

public class Employee {
    private final String id;
    private final String firstName;
    private final String lastName;
    private final Double salary;
    private final String managerId;

    public Employee(String id, String firstName, String lastName, Double salary, String managerId) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.salary = salary;
        this.managerId = (managerId != null && managerId.trim().length() > 0) ? managerId.trim() : null;
    }

    public String getId() { return id; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public Double getSalary() { return salary; }
    public String getManagerId() { return managerId; }
    
    public String info() {
        return firstName + " " + lastName + " (ID " + id + ")";
    }

	@Override
	public String toString() {
		return "Employee [id=" + id + ", firstName=" + firstName + ", lastName=" + lastName + ", salary=" + salary
				+ ", managerId=" + managerId + "]";
	}
}
package com.example.employee;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class CsvReader implements EmployeeReader {
	
	@Override
	public List<Employee> read(Path path) throws IOException {
		List<Employee> employees = new ArrayList<>();

		try (BufferedReader br = Files.newBufferedReader(path)) {
			String header = br.readLine(); // ignore header
			if (header == null) {
                System.out.println("Warning: CSV file is empty");
                return employees;
            }

			String line;
			int lineNumber = 1; // header is line 1
			
			while(true){
				lineNumber++;
				line = br.readLine();
				
			    if (line == null) {
			        break; // end of file
			    }
			    
				if (line.trim().isEmpty()) {
					continue; // skip empty lines
				}
				
				String[] parts = line.split(",");
				String id = parts.length > 0 ? parts[0].trim() : "";
				String firstName = parts.length > 1 ? parts[1].trim() : "";
				String lastName = parts.length > 2 ? parts[2].trim() : "";
				String salaryStr = parts.length > 3 ? parts[3].trim() : "";
				String managerId = parts.length > 4 ? parts[4].trim() : null;
				
				// Id is mandatory
                if (id.isEmpty()) {
                    System.out.printf("Warning: Skipping line %d because ID is missing%n", lineNumber);
                    continue;
                }
				
                // Salary parsing
                Double salary = null;
                if (salaryStr.isEmpty()) {
                    System.out.printf("Warning: Salary missing for employee ID %s at line %d. Salary set as unknown.%n", id, lineNumber);
                } else {
                    try {
                        salary = Double.parseDouble(salaryStr);
                    } catch (NumberFormatException e) {
                        System.out.printf("Warning: Invalid salary '%s' for employee ID %s at line %d. Salary set as unknown.%n", salaryStr, id, lineNumber);
                    }
                }

                
				employees.add(new Employee(id, firstName, lastName, salary, managerId));
			}
		}
		
		return employees;
	}
}

package com.example.employee;

import java.nio.file.Path;

public class EmployeeReaderFactory {
	public static EmployeeReader getReader(Path path) {
		String fileName = path.getFileName().toString().toLowerCase();
		
		if (fileName.endsWith(".csv")) {
			return new CsvReader();
		}
		else if (fileName.endsWith(".json")) {
			return new JsonReader();
		}
		throw new IllegalArgumentException("Unsupported file type: " + fileName);
	}
}
package com.example.employee;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.example.employee.CsvReader;
import com.example.employee.Employee;

class CsvReaderTest {
	
	CsvReader reader = new CsvReader();

    @Test
    void testReadEmptyFile() throws IOException {
        Path temp = Files.createTempFile("empty", ".csv");
        List<Employee> employees = reader.read(temp);
        assertTrue(employees.isEmpty(), "Expected empty employee list for empty file");
    }

    @Test
    void testReadFileWithOnlyHeader() throws IOException {
        Path temp = Files.createTempFile("headerOnly", ".csv");
        Files.write(temp, List.of("Id,firstName,lastName,salary,managerId"));
        List<Employee> employees = reader.read(temp);
        assertTrue(employees.isEmpty(), "Expected empty employee list for file with only header");
    }

    @Test
    void testReadCsvWithValidData() throws IOException {
        Path temp = Files.createTempFile("validData", ".csv");
        Files.write(temp, List.of(
            "Id,firstName,lastName,salary,managerId",
            "123,Joe,Doe,60000,",
            "124,Martin,Chekov,45000,123",
            "125,Bob,Ronstad,47000,123"
        ));

        List<Employee> employees = reader.read(temp);
        assertEquals(3, employees.size(), "Expected 3 employees");
        
        Employee e1 = employees.get(0);
        assertEquals("123", e1.getId());
        assertEquals("Joe", e1.getFirstName());
        assertEquals("Doe", e1.getLastName());
        assertEquals(60000.0, e1.getSalary(), 0.001);
        assertNull(e1.getManagerId());
    }

    @Test
    void testReadCsvWithInvalidSalary() throws IOException {
        Path temp = Files.createTempFile("invalidSalary", ".csv");
        Files.write(temp, List.of(
            "Id,firstName,lastName,salary,managerId",
            "125,Bob,Ronstad,notANumber,123"
        ));

        List<Employee> employees = reader.read(temp);
        assertEquals(1, employees.size(), "Expected 1 employee");
        assertNull(employees.get(0).getSalary(), "Invalid salary should be null");
    }

    @Test
    void testReadCsvWithMissingFields() throws IOException {
        Path temp = Files.createTempFile("missingFields", ".csv");
        Files.write(temp, List.of(
            "Id,firstName,lastName,salary,managerId",
            "126,Anna,,55000,124",
            "127,,,65000,"
        ));

        List<Employee> employees = reader.read(temp);
        assertEquals(2, employees.size(), "Expected 2 employees");

        Employee e1 = employees.get(0);
        assertEquals("Anna", e1.getFirstName());
        assertEquals("", e1.getLastName());
        assertEquals(55000.0, e1.getSalary(), 0.001);
        assertEquals("124", e1.getManagerId());

        Employee e2 = employees.get(1);
        assertEquals("", e2.getFirstName());
        assertEquals("", e2.getLastName());
        assertEquals(65000.0, e2.getSalary(), 0.001);
        assertNull(e2.getManagerId());
    }

    @Test
    void testReadCsvWithEmptyLines() throws IOException {
        Path temp = Files.createTempFile("emptyLines", ".csv");
        Files.write(temp, List.of(
            "Id,firstName,lastName,salary,managerId",
            "",
            "128,Sam,Smith,48000,123",
            "   ",
            "129,Lily,Brown,51000,124"
        ));

        List<Employee> employees = reader.read(temp);
        assertEquals(2, employees.size(), "Empty lines should be ignored");
        assertEquals("Sam", employees.get(0).getFirstName());
        assertEquals(48000.0, employees.get(0).getSalary(), 0.001);
        assertEquals("Lily", employees.get(1).getFirstName());
        assertEquals(51000.0, employees.get(1).getSalary(), 0.001);
    }
}
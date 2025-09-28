package com.example.analysis;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.example.analysis.OrganizationAnalyzer;
import com.example.analysis.ReportingViolation;
import com.example.analysis.SalaryViolation;
import com.example.employee.Employee;

public class OrganizationAnalyzerTest {

    @Test
    public void testSalaryViolationTooLow() {
        // Manager earns less than 20% above average
        Employee m = new Employee("1", "M", "One", 23000.0, null);
        Employee s1 = new Employee("2", "S", "A", 20000.0, "1");
        Employee s2 = new Employee("3", "S", "B", 20000.0, "1");

        OrganizationAnalyzer analyzer = new OrganizationAnalyzer(Arrays.asList(m, s1, s2));
        List<SalaryViolation> violations = analyzer.computeSalaryViolations();

        assertEquals(1, violations.size());
        assertFalse(violations.get(0).tooHigh);
    }

    @Test
    public void testSalaryViolationTooHigh() {
        // Manager earns more than 50% above average
        Employee m = new Employee("1", "M", "One", 40000.0, null);
        Employee s1 = new Employee("2", "S", "A", 20000.0, "1");
        Employee s2 = new Employee("3", "S", "B", 20000.0, "1");

        OrganizationAnalyzer analyzer = new OrganizationAnalyzer(Arrays.asList(m, s1, s2));
        List<SalaryViolation> violations = analyzer.computeSalaryViolations();

        assertEquals(1, violations.size());
        assertTrue(violations.get(0).tooHigh);
    }

    @Test
    public void testSalaryViolationNone() {
        // Manager earns within valid range
        Employee m = new Employee("1", "M", "One", 27000.0, null);
        Employee s1 = new Employee("2", "S", "A", 20000.0, "1");
        Employee s2 = new Employee("3", "S", "B", 20000.0, "1");

        OrganizationAnalyzer analyzer = new OrganizationAnalyzer(Arrays.asList(m, s1, s2));
        List<SalaryViolation> violations = analyzer.computeSalaryViolations();

        assertTrue(violations.isEmpty());
    }

    @Test
    public void testSalaryViolationWithUnknownSubordinateSalary() {
        // One subordinate has unknown salary, should still compute average with known salaries
        Employee m = new Employee("1", "M", "One", 27000.0, null);
        Employee s1 = new Employee("2", "S", "A", null, "1"); // unknown salary
        Employee s2 = new Employee("3", "S", "B", 20000.0, "1");

        OrganizationAnalyzer analyzer = new OrganizationAnalyzer(Arrays.asList(m, s1, s2));
        List<SalaryViolation> violations = analyzer.computeSalaryViolations();

        assertTrue(violations.isEmpty(), "Manager salary within range using known subordinate salaries");
    }

    @Test
    public void testSalaryViolationManagerUnknownSalary() {
        // Manager salary unknown, should skip violation
        Employee m = new Employee("1", "M", "One", null, null);
        Employee s1 = new Employee("2", "S", "A", 20000.0, "1");
        Employee s2 = new Employee("3", "S", "B", 20000.0, "1");

        OrganizationAnalyzer analyzer = new OrganizationAnalyzer(Arrays.asList(m, s1, s2));
        List<SalaryViolation> violations = analyzer.computeSalaryViolations();

        assertTrue(violations.isEmpty(), "Manager with unknown salary should not produce violation");
    }

    @Test
    public void testReportingLineViolation() {
        // CEO -> A -> B -> C -> D -> E  (5 managers between CEO and E)
        Employee ceo = new Employee("1", "CEO", "", 100000.0, null);
        Employee a = new Employee("2", "A", "", 90000.0, "1");
        Employee b = new Employee("3", "B", "", 80000.0, "2");
        Employee c = new Employee("4", "C", "", 70000.0, "3");
        Employee d = new Employee("5", "D", "", 60000.0, "4");
        Employee e = new Employee("6", "E", "", 50000.0, "5");

        OrganizationAnalyzer analyzer = new OrganizationAnalyzer(Arrays.asList(ceo, a, b, c, d, e));
        List<ReportingViolation> violations = analyzer.computeReportingLineViolations();

        assertEquals(1, violations.size());
        ReportingViolation v = violations.get(0);
        assertEquals("6", v.employee.getId());
        assertEquals(5, v.totalManagers);
        assertEquals(1, v.extraLevels);
    }

    @Test
    public void testReportingLineNoViolation() {
        // CEO -> A -> B -> C  (3 managers between CEO and C)
        Employee ceo = new Employee("1", "CEO", "", 100000.0, null);
        Employee a = new Employee("2", "A", "", 90000.0, "1");
        Employee b = new Employee("3", "B", "", 80000.0, "2");
        Employee c = new Employee("4", "C", "", 70000.0, "3");

        OrganizationAnalyzer analyzer = new OrganizationAnalyzer(Arrays.asList(ceo, a, b, c));
        List<ReportingViolation> violations = analyzer.computeReportingLineViolations();

        assertTrue(violations.isEmpty());
    }
}
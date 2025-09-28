package com.example.employee;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

public interface EmployeeReader {
    public List<Employee> read(Path path) throws IOException;
}
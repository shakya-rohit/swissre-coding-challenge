package com.example.employee;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

public class JsonReader implements EmployeeReader {

    @Override
    public List<Employee> read(Path path) throws IOException {
        // JSON input is not part of the current requirements.
        // Implementation is intentionally omitted to focus on CSV processing as specified.
        return null;
    }
}

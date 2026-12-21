package com.hospital.persistence.serializer;

import com.hospital.exception.DataCorruptionException;
import com.hospital.model.hospital.Department;
import java.util.List;

public class DepartmentSerializer implements EntitySerializer<Department> {
    public String serialize(Department department) {
        return PipeCodec.join(List.of(department.getId(), department.getName(), Boolean.toString(department.isActive())));
    }

    public Department deserialize(String line) throws DataCorruptionException {
        try {
            List<String> fields = PipeCodec.split(line);
            if (fields.size() != 3 || fields.get(0).isBlank() || fields.get(1).isBlank()) {
                throw new IllegalArgumentException("Invalid department fields");
            }
            if (!fields.get(2).equals("true") && !fields.get(2).equals("false")) {
                throw new IllegalArgumentException("Invalid active status");
            }
            return new Department(fields.get(0), fields.get(1), Boolean.parseBoolean(fields.get(2)));
        } catch (IllegalArgumentException e) {
            throw new DataCorruptionException("Invalid department record", e);
        }
    }
}

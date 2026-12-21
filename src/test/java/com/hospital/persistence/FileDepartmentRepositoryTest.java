package com.hospital.persistence;

import com.hospital.exception.DataCorruptionException;
import com.hospital.model.hospital.Department;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Path;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

public class FileDepartmentRepositoryTest {
    @TempDir
    Path directory;

    @Test
    void roundTrip() throws Exception {
        FileDepartmentRepository repository = new FileDepartmentRepository(new FileDataStore(directory));
        repository.save(new Department("D1", "Heart | Care", true));
        repository = new FileDepartmentRepository(new FileDataStore(directory));
        assertEquals("D1", repository.findByName("heart | care").orElseThrow().getId());
        repository.save(new Department("D1", "Heart Care", false));
        assertFalse(repository.findById("D1").orElseThrow().isActive());
        repository.delete("D1");
        assertFalse(repository.exists("D1"));
    }

    @Test
    void corruptRecord() throws Exception {
        FileDataStore store = new FileDataStore(directory);
        store.writeAll("departments", List.of("id|name|active", "D1|Heart|invalid"));
        FileDepartmentRepository repository = new FileDepartmentRepository(store);
        assertThrows(DataCorruptionException.class, repository::findAll);
    }
}

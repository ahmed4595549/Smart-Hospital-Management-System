package com.hospital.persistence;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Path;
import java.nio.file.Files;
import java.util.List;
import com.hospital.exception.*;

public class FileDataStoreTest {
    @TempDir
    Path directory;

    @Test
    void saveAndReload() throws Exception {
        FileDataStore store = new FileDataStore(directory);
        assertTrue(store.readAll("patients").isEmpty());
        store.writeAll("patients", List.of("PAT-1|Ali"));
        assertEquals(List.of("PAT-1|Ali"), new FileDataStore(directory).readAll("patients"));
    }

    @Test
    void restoreSnapshot() throws Exception {
        FileDataStore store = new FileDataStore(directory);
        store.writeAll("patients", List.of("old"));
        StoreSnapshot snapshot = store.snapshot();
        store.writeAll("patients", List.of("new"));
        store.writeAll("extra", List.of("extra"));
        store.restore(snapshot);
        assertEquals(List.of("old"), store.readAll("patients"));
        assertTrue(store.readAll("extra").isEmpty());
    }

    @Test
    void invalidStorage() throws Exception {
        Path file = Files.createFile(directory.resolve("file"));
        assertThrows(StorageUnavailableException.class, () -> new FileDataStore(file));
    }
}

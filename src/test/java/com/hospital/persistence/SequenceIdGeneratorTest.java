package com.hospital.persistence;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Path;
import java.nio.file.Files;
import java.util.List;
import com.hospital.exception.*;

public class SequenceIdGeneratorTest {
    @TempDir
    Path directory;

    @Test
    void sequenceSurvivesRestart() throws Exception {
        SequenceIdGenerator ids = new SequenceIdGenerator(new FileDataStore(directory));
        assertEquals("PAT-1", ids.nextId("PAT"));
        assertEquals("DOC-1", ids.nextId("DOC"));
        ids = new SequenceIdGenerator(new FileDataStore(directory));
        assertEquals("PAT-2", ids.nextId("PAT"));
    }

    @Test
    void corruptedCounter() throws Exception {
        FileDataStore store = new FileDataStore(directory);
        store.writeAll("counters", List.of("prefix|lastNumber", "PAT|bad"));
        SequenceIdGenerator ids = new SequenceIdGenerator(store);
        assertThrows(DataCorruptionException.class, () -> ids.nextId("PAT"));
    }
}

package com.hospital.persistence;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Path;
import java.nio.file.Files;
import java.util.List;
import com.hospital.exception.*;

public class TransactionManagerTest {
    @TempDir
    Path directory;

    @Test
    void commit() throws Exception {
        FileDataStore store = new FileDataStore(directory);
        TransactionManager manager = new TransactionManager(store);
        manager.execute(() -> {
            store.writeAll("patients", List.of("new"));
            store.writeAll("invoices", List.of("invoice"));
            return null;
        });
        FileDataStore reopened = new FileDataStore(directory);
        assertEquals(List.of("new"), reopened.readAll("patients"));
        assertEquals(List.of("invoice"), reopened.readAll("invoices"));
    }

    @Test
    void rollback() throws Exception {
        FileDataStore store = new FileDataStore(directory);
        store.writeAll("patients", List.of("old"));
        TransactionManager manager = new TransactionManager(store);
        assertThrows(BusinessRuleException.class, () -> manager.execute(() -> {
            store.writeAll("patients", List.of("new"));
            store.writeAll("invoices", List.of("invoice"));
            throw new BusinessRuleException("Test failure");
        }));
        FileDataStore reopened = new FileDataStore(directory);
        assertEquals(List.of("old"), reopened.readAll("patients"));
        assertTrue(reopened.readAll("invoices").isEmpty());
    }
}

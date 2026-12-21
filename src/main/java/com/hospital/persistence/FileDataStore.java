package com.hospital.persistence;

import com.hospital.exception.*;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;

public class FileDataStore implements DataStore {
    private final Path baseDirectory;
    private final Path journal;
    private Map<String, List<String>> staged;

    public FileDataStore(Path baseDirectory) throws PersistenceException {
        this.baseDirectory = baseDirectory;
        journal = baseDirectory.resolve(".transaction");
        try {
            Files.createDirectories(baseDirectory);
            if (Files.exists(journal)) {
                if (Files.exists(journal.resolve("ready"))) apply(readDirectory(journal));
                clearJournal();
            }
        } catch (IOException e) {
            throw new StorageUnavailableException("Cannot initialize storage", e);
        }
    }

    private Path path(String collection) {
        if (!collection.matches("[A-Za-z0-9_]+(\\.txt)?")) throw new IllegalArgumentException("Invalid collection");
        return baseDirectory.resolve(collection.endsWith(".txt") ? collection : collection + ".txt");
    }

    public List<String> readAll(String collection) throws PersistenceException {
        String name = path(collection).getFileName().toString();
        if (staged != null) return new ArrayList<>(staged.getOrDefault(name, List.of()));
        try {
            Path file = path(collection);
            return Files.exists(file) ? Files.readAllLines(file) : new ArrayList<>();
        } catch (IOException e) {
            throw new StorageUnavailableException("Cannot read " + name, e);
        }
    }

    public void writeAll(String collection, List<String> lines) throws PersistenceException {
        Path file = path(collection);
        if (staged != null) {
            staged.put(file.getFileName().toString(), new ArrayList<>(lines));
            return;
        }
        try {
            writeToTempThenMove(file, lines);
        } catch (IOException e) {
            throw new SaveFailedException("Cannot save " + collection, e);
        }
    }

    private void backup(Path file) throws IOException {
        if (Files.exists(file)) Files.copy(file, file.resolveSibling(file.getFileName() + ".bak"), StandardCopyOption.REPLACE_EXISTING);
    }

    private void writeToTempThenMove(Path file, List<String> lines) throws IOException {
        Path temp = Files.createTempFile(file.getParent(), "save-", ".tmp");
        try {
            Files.write(temp, lines);
            backup(file);
            try {
                Files.move(temp, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temp);
        }
    }

    private Map<String, List<String>> readDirectory(Path directory) throws IOException {
        Map<String, List<String>> data = new LinkedHashMap<>();
        try (DirectoryStream<Path> files = Files.newDirectoryStream(directory, "*.txt")) {
            for (Path file : files) data.put(file.getFileName().toString(), Files.readAllLines(file));
        }
        return data;
    }

    public StoreSnapshot snapshot() throws PersistenceException {
        try {
            return new StoreSnapshot(staged == null ? readDirectory(baseDirectory) : staged);
        } catch (IOException e) {
            throw new StorageUnavailableException("Cannot read snapshot", e);
        }
    }

    private void apply(Map<String, List<String>> data) throws IOException {
        for (String name : data.keySet()) writeToTempThenMove(path(name), data.get(name));
        try (DirectoryStream<Path> files = Files.newDirectoryStream(baseDirectory, "*.txt")) {
            for (Path file : files) if (!data.containsKey(file.getFileName().toString())) Files.delete(file);
        }
    }

    private void clearJournal() throws IOException {
        Files.deleteIfExists(journal.resolve("ready"));
        try (DirectoryStream<Path> files = Files.newDirectoryStream(journal)) {
            for (Path file : files) Files.delete(file);
        }
        Files.delete(journal);
    }

    public void restore(StoreSnapshot snapshot) throws PersistenceException {
        if (staged != null) {
            staged = snapshot.getData();
            return;
        }
        commit(snapshot.getData());
    }

    void begin() throws PersistenceException {
        if (staged != null) throw new SaveFailedException("Nested transactions are not supported");
        staged = snapshot().getData();
    }

    void finish() throws PersistenceException {
        Map<String, List<String>> data = staged;
        staged = null;
        commit(data);
    }

    void cancel() {
        staged = null;
    }

    private void commit(Map<String, List<String>> data) throws PersistenceException {
        try {
            Files.createDirectory(journal);
            for (Map.Entry<String, List<String>> entry : readDirectory(baseDirectory).entrySet()) {
                Files.write(journal.resolve(entry.getKey()), entry.getValue());
            }
            Files.createFile(journal.resolve("ready"));
            apply(data);
            Files.delete(journal.resolve("ready"));
        } catch (IOException e) {
            try {
                if (Files.exists(journal.resolve("ready"))) {
                    apply(readDirectory(journal));
                    clearJournal();
                } else if (Files.exists(journal)) clearJournal();
            } catch (IOException recovery) {
                e.addSuppressed(recovery);
            }
            throw new SaveFailedException("Transaction save failed", e);
        }
        try {
            clearJournal();
        } catch (IOException e) {
            throw new SaveFailedException("Saved data but journal cleanup failed", e);
        }
    }
}

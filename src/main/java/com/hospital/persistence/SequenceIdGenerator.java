package com.hospital.persistence;

import com.hospital.exception.*;
import java.util.*;

public class SequenceIdGenerator implements IdGenerator {
    private final DataStore store;

    public SequenceIdGenerator(DataStore store) {
        this.store = store;
    }

    public String nextId(String prefix) throws PersistenceException {
        if (!prefix.matches("[A-Za-z]+")) throw new IllegalArgumentException("Invalid prefix");
        List<String> lines = store.readAll("counters");
        Map<String, Long> counters = new LinkedHashMap<>();
        if (!lines.isEmpty() && !lines.get(0).equals("prefix|lastNumber")) throw new DataCorruptionException("Invalid counter header");
        try {
            for (int i = 1; i < lines.size(); i++) {
                String[] fields = lines.get(i).split("\\|", -1);
                if (fields.length != 2 || !fields[0].matches("[A-Za-z]+")) throw new IllegalArgumentException();
                long number = Long.parseLong(fields[1]);
                if (number < 0 || counters.containsKey(fields[0])) throw new IllegalArgumentException();
                counters.put(fields[0], number);
            }
            long next = Math.addExact(counters.getOrDefault(prefix, 0L), 1L);
            counters.put(prefix, next);
            List<String> updated = new ArrayList<>();
            updated.add("prefix|lastNumber");
            for (String key : counters.keySet()) updated.add(key + "|" + counters.get(key));
            store.writeAll("counters", updated);
            return prefix + "-" + next;
        } catch (IllegalArgumentException | ArithmeticException e) {
            throw new DataCorruptionException("Invalid counter data", e);
        }
    }
}

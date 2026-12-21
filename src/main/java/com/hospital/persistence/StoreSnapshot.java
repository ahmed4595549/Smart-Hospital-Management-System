package com.hospital.persistence;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class StoreSnapshot {
    private final Map<String, List<String>> data;

    public StoreSnapshot(Map<String, List<String>> data) {
        this.data = copyData(data);
    }

    public Map<String, List<String>> getData() {
        return copyData(data);
    }

    private Map<String, List<String>> copyData(Map<String, List<String>> source) {
        Map<String, List<String>> copy = new LinkedHashMap<>();
        for (String collection : source.keySet()) {
            copy.put(collection, new ArrayList<>(source.get(collection)));
        }
        return copy;
    }
}

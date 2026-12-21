package com.hospital.model.clinical;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

public class TestRequest {
    public enum TestStatus {REQUESTED, COMPLETED}

    private final String id, name;
    private final BigDecimal price;
    private final LocalDateTime requestedAt = LocalDateTime.now();
    private TestStatus status = TestStatus.REQUESTED;
    private String result;

    public TestRequest(String id, String name, BigDecimal price) {
        this.id = Objects.requireNonNull(id);
        if (name == null || name.isBlank() || price == null || price.signum() < 0)
            throw new IllegalArgumentException("Invalid test request");
        this.name = name;
        this.price = price;
    }

    public void recordResult(String value) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException("Result required");
        result = value;
        status = TestStatus.COMPLETED;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getPrice() {
        return price;
    }
}

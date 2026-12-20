package com.hospital.model.person;

import java.math.BigDecimal;

public record Doctor(String id, String fullName, BigDecimal consultationFee) {
}

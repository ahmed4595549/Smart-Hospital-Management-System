package com.hospital.model.clinical;

public record VitalSigns(int systolicBP, int diastolicBP, int heartRate, double temperatureC, int oxygenSaturation) {
    public VitalSigns {
        if (systolicBP <= 0 || diastolicBP <= 0 || heartRate <= 0 || temperatureC < 25 || oxygenSaturation < 0 || oxygenSaturation > 100)
            throw new IllegalArgumentException("Invalid vital signs");
    }
}

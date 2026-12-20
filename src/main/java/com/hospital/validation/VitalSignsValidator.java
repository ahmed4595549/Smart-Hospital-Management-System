package com.hospital.validation;
import com.hospital.model.clinical.VitalSigns; import java.util.*;
public class VitalSignsValidator {
    public List<String> validate(VitalSigns v){
        List<String> e=new ArrayList<>();
        if(v==null){e.add("Vital signs are required");
            return e;}
        if(v.systolicBP()<50||v.systolicBP()>300)
                e.add("Systolic blood pressure must be 50-300");
        if(v.diastolicBP()<30||v.diastolicBP()>200)
            e.add("Diastolic blood pressure must be 30-200");
        if(v.heartRate()<20||v.heartRate()>250)
            e.add("Heart rate must be 20-250");
        if(v.temperatureC()<30||v.temperatureC()>45)
            e.add("Temperature must be 30-45 C");
        if(v.oxygenSaturation()<50||v.oxygenSaturation()>100)
            e.add("Oxygen saturation must be 50-100%");
        return List.copyOf(e);
    }
}

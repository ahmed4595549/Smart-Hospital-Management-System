package com.hospital.validation;
import com.hospital.model.clinical.*; import java.util.*;
public class PrescriptionValidator {
    public List<String> validate(List<PrescriptionItem> items){
        List<String> e=new ArrayList<>();
        if(items==null||items.isEmpty())
            e.add("At least one prescription item is required");
        else for(int i=0;i<items.size();i++)
            if(items.get(i)==null)
                e.add("Prescription item "+(i+1)+" is required");
            return List.copyOf(e);
    }
}

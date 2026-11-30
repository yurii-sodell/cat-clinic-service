package be.kdg.pro3.catclinic.application.dto;

import be.kdg.pro3.catclinic.domain.Medication;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public class GroupedPrescriptionResponseEntity{
    private final Map<Medication, Integer> medicationAndAmountPrescripted;

    public GroupedPrescriptionResponseEntity(Map<Medication, Integer> medicationAndAmountPrescripted){
        this.medicationAndAmountPrescripted = Collections.unmodifiableMap(new LinkedHashMap<>(medicationAndAmountPrescripted));
    }

    public Map<Medication, Integer> getMedicationAndAmountPrescripted(){
        return medicationAndAmountPrescripted;
    }
}
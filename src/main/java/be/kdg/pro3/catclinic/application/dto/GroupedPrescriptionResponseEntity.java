package be.kdg.pro3.catclinic.application.dto;

import be.kdg.pro3.catclinic.domain.Medication;

import java.util.HashMap;
import java.util.Map;

public class GroupedPrescriptionResponseEntity{
    private final Map<Medication, Integer> medicationAndAmountPrescripted;

    public GroupedPrescriptionResponseEntity(){
        this.medicationAndAmountPrescripted = new HashMap<>();
    }

    public void add(Medication medication) {
        medicationAndAmountPrescripted.merge(medication, 1, Integer::sum);
    }

    public Map<Medication, Integer> getMedicationAndAmountPrescripted(){
        return medicationAndAmountPrescripted;
    }
}

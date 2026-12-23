package be.kdg.pro3.catclinic.application;

import be.kdg.pro3.catclinic.application.dto.GroupedPrescriptionResponseEntity;
import be.kdg.pro3.catclinic.domain.CatId;
import be.kdg.pro3.catclinic.domain.Medication;
import be.kdg.pro3.catclinic.domain.MedicationId;

import java.util.List;

public interface PrescriptionService{
    GroupedPrescriptionResponseEntity getAllPrescriptionsFor(CatId catId);
    void assignMedicationFor(CatId catId, MedicationId medicationId);
    List<Medication> getMedicationThatCanBePrescribedFor(CatId catId);
}

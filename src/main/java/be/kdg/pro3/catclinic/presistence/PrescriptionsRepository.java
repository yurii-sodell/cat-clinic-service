package be.kdg.pro3.catclinic.presistence;

import be.kdg.pro3.catclinic.application.dto.GroupedPrescriptionResponseEntity;
import be.kdg.pro3.catclinic.domain.CatId;
import be.kdg.pro3.catclinic.domain.Medication;
import be.kdg.pro3.catclinic.domain.MedicationId;

import java.util.List;

public interface PrescriptionsRepository{
    GroupedPrescriptionResponseEntity getMedicationPrescriptedByCatId(CatId catId);
    void assignPrescription(MedicationId medicationId, CatId catId);
}

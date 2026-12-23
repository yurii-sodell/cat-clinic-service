package be.kdg.pro3.catclinic.presistence;

import be.kdg.pro3.catclinic.application.dto.GroupedPrescriptionResponseEntity;
import be.kdg.pro3.catclinic.domain.CatId;
import be.kdg.pro3.catclinic.domain.MedicationId;

public interface PrescriptionsRepository{
    GroupedPrescriptionResponseEntity getMedicationPrescriptedByCatId(CatId catId);
    void assignPrescription(MedicationId medicationId, CatId catId);
}

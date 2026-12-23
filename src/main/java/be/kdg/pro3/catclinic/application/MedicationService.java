package be.kdg.pro3.catclinic.application;

import be.kdg.pro3.catclinic.domain.Medication;
import be.kdg.pro3.catclinic.domain.MedicationId;
import be.kdg.pro3.catclinic.domain.MedicationType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface MedicationService{
    List<Medication> getAllMedications();
    List<Medication> getAllMedicationsPaged(int page, int offset);
    Medication getMedicationById(MedicationId medicationId);
    List<Medication> getMedicationFilteredByPrescriptionNeed(boolean isPrescriptionNeeded);
    List<Medication> getMedicationFilteredByPrice(BigDecimal minPrice, BigDecimal maxPrice);
    void registerNewMedication(String title, BigDecimal price,
                               int weeksAfterBirthToStartMedication, LocalDate marketReleaseDate,
                               MedicationType medicationType, boolean isPrescriptionNeeded,
                               boolean canBeGiftedOnCatsBirthday, String photo);
    void deleteMedication(MedicationId medicationId);
    int getTotalAmountOfMedication();
}

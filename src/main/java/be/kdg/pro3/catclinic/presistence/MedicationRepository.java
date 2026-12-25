package be.kdg.pro3.catclinic.presistence;

import be.kdg.pro3.catclinic.domain.Medication;
import be.kdg.pro3.catclinic.domain.MedicationId;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface MedicationRepository{
    void save(Medication medication);
    void saveMedications(List<Medication> medications);
    List<Medication> getMedications();
    List<Medication> getMedicationFilteredByPrescriptionNeed(boolean isPrescriptionNeeded);
    List<Medication> getMedicationFilteredByPrice(BigDecimal minPrice, BigDecimal maxPrice);
    List<Medication> getMedicationsBySearchRequest(BigDecimal minPrice, BigDecimal maxPrice, Boolean prescriptionNeeded, int size, int pageNumber);
    int getTotalAmountOfMedicationsBySearchRequest(BigDecimal minPrice, BigDecimal maxPrice, Boolean prescriptionNeeded);
    Optional<Medication> getMedicationByName(String name);
    Optional<Medication> getMedicationById(MedicationId medicationId);
    List<Medication> getMedicationsByAgeAllowance(long weeks);
    void deleteMedicationById(MedicationId id);
}

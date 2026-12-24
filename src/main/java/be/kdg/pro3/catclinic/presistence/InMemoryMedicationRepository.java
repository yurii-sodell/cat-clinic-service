package be.kdg.pro3.catclinic.presistence;

import be.kdg.pro3.catclinic.domain.Medication;
import be.kdg.pro3.catclinic.domain.MedicationId;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;


@Profile("list")
@Repository
public class InMemoryMedicationRepository implements MedicationRepository{
    private static HashSet<Medication> medications = new HashSet<>();

    @Override
    public void save(Medication medication){
        medications.remove(medication);
        medications.add(medication);
    }

    @Override
    public void saveMedications(List<Medication> newMedications){
        medications.addAll(newMedications);
    }

    @Override
    public List<Medication> getMedications(){
        return List.copyOf(medications);
    }

    @Override
    public List<Medication> getMedicationFilteredByPrescriptionNeed(boolean isPrescriptionNeeded){
        return medications.stream()
                .filter(medication -> medication.isPrescriptionNeeded() == isPrescriptionNeeded)
                .toList();
    }

    @Override
    public List<Medication> getMedicationFilteredByPrice(BigDecimal minPrice, BigDecimal maxPrice){
        return medications.stream()
                .filter(medication -> medication.getPrice().compareTo(minPrice) >= 0
                        && medication.getPrice().compareTo(maxPrice) <= 0)
                .sorted(Comparator.comparing(Medication::getPrice))
                .toList();
    }

    @Override
    public List<Medication> getMedicationsBySearchRequest(BigDecimal minPrice, BigDecimal maxPrice, Boolean prescriptionNeeded, int size, int pageNumber){
        return medications.stream()
                .filter(medication -> minPrice == null || medication.getPrice().compareTo(minPrice) >= 0)
                .filter(medication -> maxPrice == null || medication.getPrice().compareTo(maxPrice) <= 0)
                .filter(medication -> prescriptionNeeded == null || medication.isPrescriptionNeeded() == prescriptionNeeded)
                .sorted(Comparator.comparing(Medication::getTitle, String.CASE_INSENSITIVE_ORDER))
                .skip((long) pageNumber * size)
                .limit(size)
                .toList();
    }

    @Override
    public int getTotalAmountOfMedicationsBySearchRequest(BigDecimal minPrice, BigDecimal maxPrice, Boolean prescriptionNeeded){
        return (int) medications.stream()
                .filter(medication -> minPrice == null || medication.getPrice().compareTo(minPrice) >= 0)
                .filter(medication -> maxPrice == null || medication.getPrice().compareTo(maxPrice) <= 0)
                .filter(medication -> prescriptionNeeded == null || medication.isPrescriptionNeeded() == prescriptionNeeded)
                .count();
    }

    @Override
    public Optional<Medication> getMedicationByName(String name){
        return medications.stream().filter(medication ->
                medication.getTitle().equalsIgnoreCase(name))
                .findAny();
    }

    @Override
    public Optional<Medication> getMedicationById(MedicationId medicationId){
        return medications.stream()
                .filter(medication -> medication.getMedicationId().equals(medicationId))
                .findAny();
    }

    @Override
    public List<Medication> getMedicationsByAgeAllowance(long catAgeInWeeks){
        return medications.stream()
                .filter(medication ->
                                !medication.isPrescriptionNeeded() ||
                        catAgeInWeeks > medication.getWeeksAfterBirthToStartMedication())
                .toList();
    }

    @Override
    public void deleteMedicationById(MedicationId id){
        getMedicationById(id).ifPresent(medications::remove);
    }
}

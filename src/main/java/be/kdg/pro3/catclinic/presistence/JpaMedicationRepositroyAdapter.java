package be.kdg.pro3.catclinic.presistence;

import be.kdg.pro3.catclinic.domain.Medication;
import be.kdg.pro3.catclinic.domain.MedicationId;
import jakarta.transaction.Transactional;
import org.springframework.boot.data.autoconfigure.web.DataWebProperties;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
@Profile("jpa")
public class JpaMedicationRepositroyAdapter implements MedicationRepository{
    private SpringDataMedicationrepository jpa;

    public JpaMedicationRepositroyAdapter(SpringDataMedicationrepository jpaMedicationrepository){
        this.jpa = jpaMedicationrepository;
    }

    @Override
    public void save(Medication medication){
        jpa.save(medication);
    }

    @Override
    public void saveMedications(List<Medication> medications){
        jpa.saveAll(medications);
    }

    @Override
    public List<Medication> getMedications(){
        return jpa.findAll();
    }

    @Override
    public List<Medication> getMedicationFilteredByPrescriptionNeed(boolean isPrescriptionNeeded){
        return jpa.getMedicationsByIsPrescriptionNeeded(isPrescriptionNeeded);
    }

    @Override
    public List<Medication> getMedicationFilteredByPrice(BigDecimal minPrice, BigDecimal maxPrice){
        return jpa.findAllByPriceIsBetween(minPrice, maxPrice);
    }

    @Override
    public Optional<Medication> getMedicationByName(String name){
        return jpa.findByTitleIsIgnoreCase(name);
    }

    @Override
    public Optional<Medication> getMedicationById(MedicationId medicationId){
        return jpa.findById(medicationId);
    }

    @Override
    public List<Medication> getMedicationsByAgeAllowance(long weeks){
        return jpa.findByWeeksAfterBirthToStartMedicationLessThanEqual(weeks);
    }

    @Override
    @Transactional
    public void deleteMedicationById(MedicationId id){
        jpa.deletePrescriptions(id);
        jpa.deleteById(id);
    }

    @Override
    public List<Medication> getMedicationsPaged(int size, int pageNumber){
        return jpa.findAll(Pageable.ofSize(size).withPage(pageNumber)).toList();
    }

    @Override
    public int getTotalAmountOfMedications(){
        return (int) jpa.count();
    }
}

package be.kdg.pro3.catclinic.presistence;

import be.kdg.pro3.catclinic.domain.Medication;
import be.kdg.pro3.catclinic.domain.MedicationId;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
@Profile("jpa")
public class JpaMedicationRepositroyAdapter implements MedicationRepository{
    private SpringDataMedicationrepository jpaMedicationrepository;

    public JpaMedicationRepositroyAdapter(SpringDataMedicationrepository jpaMedicationrepository){
        this.jpaMedicationrepository = jpaMedicationrepository;
    }

    @Override
    public void save(Medication medication){

    }

    @Override
    public void saveMedications(List<Medication> medications){

    }

    @Override
    public List<Medication> getMedications(){
        return List.of();
    }

    @Override
    public List<Medication> getMedicationFilteredByPrescriptionNeed(boolean isPrescriptionNeeded){
        return List.of();
    }

    @Override
    public List<Medication> getMedicationFilteredByPrice(BigDecimal minPrice, BigDecimal maxPrice){
        return List.of();
    }

    @Override
    public Optional<Medication> getMedicationIdByName(String name){
        return Optional.empty();
    }

    @Override
    public Optional<Medication> getMedicationById(MedicationId medicationId){
        return Optional.empty();
    }

    @Override
    public List<Medication> getMedicationsByAgeAllowance(long weeks){
        return List.of();
    }

    @Override
    public void deleteMedicationById(MedicationId id){

    }
}

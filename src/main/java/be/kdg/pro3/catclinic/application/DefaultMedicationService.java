package be.kdg.pro3.catclinic.application;

import be.kdg.pro3.catclinic.application.exceptions.MedicationNotFoundException;
import be.kdg.pro3.catclinic.domain.Medication;
import be.kdg.pro3.catclinic.domain.MedicationId;
import be.kdg.pro3.catclinic.domain.MedicationType;
import be.kdg.pro3.catclinic.presistence.MedicationRepository;
import org.springframework.transaction.annotation.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@Slf4j
public class DefaultMedicationService implements MedicationService{
    private final MedicationRepository medicationRepository;
    public DefaultMedicationService(MedicationRepository medicationRepository){
        this.medicationRepository = medicationRepository;
    }

    @Override
    public List<Medication> getAllMedications(){
        return medicationRepository.getMedications();
    }

    @Override
    public List<Medication> getMedicationBySearchRequest(BigDecimal minPrice, BigDecimal maxPrice, Boolean prescriptionNeeded, int size, int page){
        log.debug("Searching medications: price {}-{}, prescription {}, page {}, size {}", minPrice, maxPrice, prescriptionNeeded, page, size);
        return medicationRepository.getMedicationsBySearchRequest(minPrice, maxPrice, prescriptionNeeded, size, page);
    }

    @Override
    public int getTotalAmountOfMedicationBySearchRequest(BigDecimal minPrice, BigDecimal maxPrice, Boolean prescriptionNeeded){
        log.debug("Counting medications: price {}-{}, prescription {}", minPrice, maxPrice, prescriptionNeeded);
        return medicationRepository.getTotalAmountOfMedicationsBySearchRequest(minPrice, maxPrice, prescriptionNeeded);
    }
    @Override
    public List<Medication> getMedicationFilteredByPrescriptionNeed(boolean isPrescriptionNeeded){
        log.debug("Filtering medications by prescription need: {}", isPrescriptionNeeded);
        return medicationRepository.getMedicationFilteredByPrescriptionNeed(isPrescriptionNeeded);
    }

    @Override
    public List<Medication> getMedicationFilteredByPrice(BigDecimal minPrice, BigDecimal maxPrice){
        log.debug("Filtering medications by price {}-{}", minPrice, maxPrice);
        return medicationRepository.getMedicationFilteredByPrice(minPrice, maxPrice);
    }

    @Override
    public void registerNewMedication(String title, BigDecimal price, int weeksAfterBirthToStartMedication, LocalDate marketReleaseDate, MedicationType medicationType, boolean isPrescriptionNeeded, boolean canBeGiftedOnCatsBirthday, String photo){
        Medication medication = new Medication(title, price, MedicationId.random(), weeksAfterBirthToStartMedication, marketReleaseDate, medicationType, isPrescriptionNeeded, canBeGiftedOnCatsBirthday, photo);
        log.debug("Registering new medication {}", title);
        medicationRepository.save(medication);
    }

    @Override
    @Transactional
    public void deleteMedication(MedicationId medicationId){
        log.debug("Deleting medication {}", medicationId);
        medicationRepository.deleteMedicationById(medicationId);
    }

    @Override
    public Medication getMedicationById(MedicationId medicationId){
        return medicationRepository.getMedicationById(medicationId)
                .orElseThrow(MedicationNotFoundException::new);
    }


}

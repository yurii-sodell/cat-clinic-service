package be.kdg.pro3.catclinic.application;

import be.kdg.pro3.catclinic.application.dto.GroupedPrescriptionResponseEntity;
import be.kdg.pro3.catclinic.application.exceptions.CatNotFoundException;
import be.kdg.pro3.catclinic.application.exceptions.MedicationNotFoundException;
import be.kdg.pro3.catclinic.domain.Cat;
import be.kdg.pro3.catclinic.domain.CatId;
import be.kdg.pro3.catclinic.domain.Medication;
import be.kdg.pro3.catclinic.domain.MedicationId;
import be.kdg.pro3.catclinic.presistence.CatRepository;
import be.kdg.pro3.catclinic.presistence.MedicationRepository;
import org.springframework.transaction.annotation.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.util.List;

@Profile({"list", "jpa", "em"})
@Service
@Slf4j
public class DefaultPrescriptionsService implements PrescriptionService{
    private final MedicationRepository medicationRepository;
    private final CatRepository catRepository;

    public DefaultPrescriptionsService(CatRepository catRepository, MedicationRepository medicationRepository){
        this.catRepository = catRepository;
        this.medicationRepository = medicationRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public GroupedPrescriptionResponseEntity getAllPrescriptionsFor(CatId catId){
        log.debug("Getting all prescriptions for cat {}", catId);
        Cat cat = catRepository.getCatById(catId)
                .orElseThrow(CatNotFoundException::new);
        return  new GroupedPrescriptionResponseEntity(cat.getMedicationsThatWasAssignedToCat());
    }

    @Override
    @Transactional
    public void assignMedicationFor(CatId catId, MedicationId medicationId)
            throws CatNotFoundException, MedicationNotFoundException{
        log.debug("Assigning medication {} to cat {}", medicationId, catId);
        Medication medication = medicationRepository.getMedicationById(medicationId)
                .orElseThrow(MedicationNotFoundException::new);
        Cat cat = catRepository.getCatById(catId)
                .orElseThrow(CatNotFoundException::new);

        cat.prescribe(medication);
        catRepository.save(cat);
    }

    @Override
    public List<Medication> getMedicationThatCanBePrescribedFor(CatId catId){
        Cat cat = catRepository.getCatById(catId)
                .orElseThrow(CatNotFoundException::new);
        log.debug("Getting medications allowed for cat {} aged {} weeks", catId, cat.getAgeInWeeks());
        return medicationRepository.getMedicationsByAgeAllowance(cat.getAgeInWeeks());
    }
}

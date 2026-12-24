package be.kdg.pro3.catclinic.application;

import be.kdg.pro3.catclinic.application.dto.GroupedPrescriptionResponseEntity;
import be.kdg.pro3.catclinic.application.exceptions.CatNotFoundException;
import be.kdg.pro3.catclinic.domain.Cat;
import be.kdg.pro3.catclinic.domain.CatId;
import be.kdg.pro3.catclinic.domain.Medication;
import be.kdg.pro3.catclinic.domain.MedicationId;
import be.kdg.pro3.catclinic.presistence.CatRepository;
import be.kdg.pro3.catclinic.presistence.MedicationRepository;
import be.kdg.pro3.catclinic.presistence.PrescriptionsRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.util.List;

@Profile("h2")
@Service
@Slf4j
public class H2PrescriptionService implements PrescriptionService{
    private final PrescriptionsRepository prescriptionsRepository;
    private final CatRepository catRepository;
    private final MedicationRepository medicationRepository;

    public H2PrescriptionService(PrescriptionsRepository prescriptionsRepository,
                                 CatRepository catRepository,
                                 MedicationRepository medicationRepository){
        log.debug("H2 Service is used");
        this.prescriptionsRepository = prescriptionsRepository;
        this.catRepository = catRepository;
        this.medicationRepository = medicationRepository;
    }

    @Override
    public GroupedPrescriptionResponseEntity getAllPrescriptionsFor(CatId catId){
        return new GroupedPrescriptionResponseEntity(prescriptionsRepository.getMedicationPrescriptedByCatId(catId));
    }

    @Override
    public void assignMedicationFor(CatId catId, MedicationId medicationId){
        log.debug("Assigning medication {} to cat {}", medicationId, catId);
        prescriptionsRepository.assignPrescription(medicationId, catId);
    }

    @Override
    public List<Medication> getMedicationThatCanBePrescribedFor(CatId catId){
        Cat cat = catRepository.getCatById(catId)
                .orElseThrow(CatNotFoundException::new);
        log.debug("Getting medications allowed for cat {} aged {} weeks", catId, cat.getAgeInWeeks());
        return medicationRepository.getMedicationsByAgeAllowance(cat.getAgeInWeeks());
    }
}

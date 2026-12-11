package be.kdg.pro3.catclinic.application;

import be.kdg.pro3.catclinic.domain.Cat;
import be.kdg.pro3.catclinic.domain.CatId;
import be.kdg.pro3.catclinic.domain.Medication;
import be.kdg.pro3.catclinic.domain.MedicationId;
import be.kdg.pro3.catclinic.application.dto.GroupedPrescriptionResponseEntity;
import be.kdg.pro3.catclinic.presistence.CatRepository;
import be.kdg.pro3.catclinic.presistence.MedicationRepository;
import be.kdg.pro3.catclinic.application.exceptions.CatNotFoundException;
import be.kdg.pro3.catclinic.application.exceptions.MedicationNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;

@Profile({"list", "jpa"})
@Service
public class DefaultPrescriptionsService implements PrescriptionService{
    private MedicationRepository medicationRepository;
    private CatRepository catRepository;

    public DefaultPrescriptionsService(CatRepository catRepository, MedicationRepository medicationRepository){
        this.catRepository = catRepository;
        this.medicationRepository = medicationRepository;
    }

    //still not the best solution, could be better with subtable
    @Override
    public GroupedPrescriptionResponseEntity getAllPrescriptionsFor(CatId catId){
        Cat cat = catRepository.getCatById(catId)
                .orElseThrow(CatNotFoundException::new);

//        HashMap<Medication, Integer> prescr = new HashMap<>();
//
//        cat.getMedicationsThatWasAssignedToCat()
//                .keySet()
//                .forEach(medication -> prescr.merge(medication, 1, Integer::sum));
        return  new GroupedPrescriptionResponseEntity(cat.getMedicationsThatWasAssignedToCat());
    }

    @Override
    @Transactional
    public void assignMedicationFor(CatId catId, MedicationId medicationId)
            throws CatNotFoundException, MedicationNotFoundException{
        //not a best solution, but we don't have subtable that would solve many to many, so it is what it is

        Medication medication = medicationRepository.getMedicationById(medicationId)
                .orElseThrow(MedicationNotFoundException::new);
        Cat cat = catRepository.getCatById(catId)
                .orElseThrow(CatNotFoundException::new);

        cat.prescribe(medication);
        catRepository.save(cat); //tbh we don't even need it, since here it will work on "list" profile, so it is just a reference
    }

    @Override
    public List<Medication> getMedicationThatCanBePrescribedFor(CatId catId){
        Cat cat = catRepository.getCatById(catId)
                .orElseThrow(CatNotFoundException::new);

        return medicationRepository.getMedicationsByAgeAllowance(cat.getAgeInWeeks());
    }
}

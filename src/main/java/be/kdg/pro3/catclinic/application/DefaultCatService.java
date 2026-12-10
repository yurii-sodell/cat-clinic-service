package be.kdg.pro3.catclinic.application;

import be.kdg.pro3.catclinic.domain.Cat;
import be.kdg.pro3.catclinic.domain.CatId;
import be.kdg.pro3.catclinic.domain.CatOwnerId;
import be.kdg.pro3.catclinic.domain.Medication;
import be.kdg.pro3.catclinic.application.exceptions.CatNotFoundException;
import be.kdg.pro3.catclinic.application.exceptions.MedicationNotFoundException;
import be.kdg.pro3.catclinic.presistence.CatRepository;
import be.kdg.pro3.catclinic.presentation.web.CatEditForm;
import be.kdg.pro3.catclinic.presistence.MedicationRepository;
import jakarta.transaction.Transactional;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@Profile({"list", "jpa"})
public class DefaultCatService implements CatService{
    private final CatRepository catRepository;
    private final MedicationRepository medicationRepository;

    public DefaultCatService(CatRepository catRepository, MedicationRepository medicationRepository){
        this.catRepository = catRepository;
        this.medicationRepository = medicationRepository;
    }

    public List<Cat> getAllCats(){
        return catRepository.getCats();
    }

    @Override
    public List<Cat> getCatsFilteredByAgeAndByWeight(int minAge, int maxAge, int minWeight, int maxWeight){
        return catRepository.getCatsFilteredByAgeAndByWeight(minAge, maxAge, minWeight, maxWeight);
    }

    @Override
    public List<Cat> getCatsFilteredByMedicationName(String medicationName){
        Optional<Medication> medication = medicationRepository.getMedicationIdByName(medicationName);
        if(medication.isEmpty()) return List.of();
        return catRepository.getCatsFilteredByMedicationId(medication.get().getMedicationId());
    }

    @Override
    public List<Cat> getCatBySearchRequest(String catName, Integer minAge, Integer maxAge, Integer minWeight, Integer maxWeight){
        return catRepository.getCatsBySearchRequest(catName, minAge, maxAge, minWeight, maxWeight);
    }

    @Override
    public Cat getCatById(CatId uuid) throws CatNotFoundException{
        Optional<Cat> found = catRepository.getCatById(uuid);
        if(found.isEmpty()) throw new CatNotFoundException();
        return found.get();
    }

    @Override
    public List<Cat> getCatsForOwner(CatOwnerId catOwnerId){
        return catRepository.getCatByIdOfOwner(catOwnerId);
    }

    @Override
    @Transactional
    public void updateCat(CatId catsId, CatEditForm catEditForm) throws CatNotFoundException, IllegalArgumentException{
        Optional<Cat> found = catRepository.getCatById(catsId);
        if(found.isEmpty()) throw new CatNotFoundException();
        Cat theCat = found.get();
        theCat.setGender(catEditForm.getKeptGender());
        theCat.setDateOfBirth(catEditForm.getKeptDateOfBirth());
        theCat.setName(catEditForm.getKeptName());
        theCat.setPhoto(catEditForm.getKeptPhoto());
        theCat.setWeightInKilos(catEditForm.getKeptWeightInKilos());
        catRepository.save(theCat);
    }

    @Override
    public void deleteCatById(CatId catId){
        catRepository.deleteCatWithAllPrescriptions(catId);
    }

}

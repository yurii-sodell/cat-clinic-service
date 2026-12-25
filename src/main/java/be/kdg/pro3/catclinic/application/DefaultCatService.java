package be.kdg.pro3.catclinic.application;

import be.kdg.pro3.catclinic.application.exceptions.CatNotFoundException;
import be.kdg.pro3.catclinic.application.exceptions.OwnerNotFoundException;
import be.kdg.pro3.catclinic.presistence.CatOwnerRepository;
import be.kdg.pro3.catclinic.domain.Cat;
import be.kdg.pro3.catclinic.domain.CatId;
import be.kdg.pro3.catclinic.domain.CatOwnerId;
import be.kdg.pro3.catclinic.domain.Gender;
import be.kdg.pro3.catclinic.presistence.CatRepository;
import be.kdg.pro3.catclinic.presistence.MedicationRepository;
import org.springframework.transaction.annotation.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@Slf4j
public class DefaultCatService implements CatService{
    private final CatRepository catRepository;
    private final MedicationRepository medicationRepository;
    private final CatOwnerRepository catOwnerRepository;

    public DefaultCatService(CatRepository catRepository, MedicationRepository medicationRepository,
                             CatOwnerRepository catOwnerRepository){
        this.catRepository = catRepository;
        this.medicationRepository = medicationRepository;
        this.catOwnerRepository = catOwnerRepository;
    }

    public List<Cat> getAllCats(){
        return catRepository.getCats();
    }

    @Override
    public List<Cat> getCatsFilteredByAgeAndByWeight(int minAge, int maxAge, int minWeight, int maxWeight){
        log.debug("Filtering cats by age {}-{} and weight {}-{}", minAge, maxAge, minWeight, maxWeight);
        return catRepository.getCatsFilteredByAgeAndByWeight(minAge, maxAge, minWeight, maxWeight);
    }

    @Override
    public List<Cat> getCatsFilteredByMedicationName(String medicationName){
        log.debug("Filtering cats by medication name: {}", medicationName);
        return medicationRepository.getMedicationByName(medicationName)
                .map(medication -> catRepository.getCatsFilteredByMedicationId(medication.getMedicationId()))
                .orElse(List.of());
    }

    @Override
    public List<Cat> getCatBySearchRequest(String catName, Integer minAge, Integer maxAge, Integer minWeight, Integer maxWeight){
        log.debug("Searching cats: name={}, age {}-{}, weight {}-{}", catName, minAge, maxAge, minWeight, maxWeight);
        return catRepository.getCatsBySearchRequest(catName, minAge, maxAge, minWeight, maxWeight);
    }

    @Override
    public Cat getCatById(CatId uuid) throws CatNotFoundException{
        return catRepository.getCatById(uuid)
                .orElseThrow(CatNotFoundException::new);
    }

    @Override
    public List<Cat> getCatsForOwner(CatOwnerId catOwnerId){
        return catRepository.getCatByIdOfOwner(catOwnerId);
    }

    @Override
    @Transactional
    public void updateCat(CatId catsId, String name, LocalDate dateOfBirth, Gender gender,
                          double weightInKilos, String photo) throws CatNotFoundException, IllegalArgumentException{
        log.debug("Updating cat {}", catsId);
        Cat theCat = catRepository.getCatById(catsId)
                .orElseThrow(CatNotFoundException::new);
        theCat.setGender(gender);
        theCat.setDateOfBirth(dateOfBirth);
        theCat.setName(name);
        theCat.setPhoto(photo);
        theCat.setWeightInKilos(weightInKilos);
        catRepository.save(theCat);
        log.debug("Cat {} updated", catsId);
    }

    @Override
    public void registerNewCat(CatOwnerId ownerId, String name, LocalDate dateOfBirth, Gender gender,
                               double weightInKilos, String photo) throws OwnerNotFoundException, IllegalArgumentException{
        log.debug("Registering new cat {} for owner {}", name, ownerId);
        catOwnerRepository.getCatOwnerById(ownerId)
                .orElseThrow(OwnerNotFoundException::new);
        catRepository.save(new Cat(name, dateOfBirth, gender, CatId.random(),
                weightInKilos, 0, false, photo, ownerId));
    }

    @Override
    public void deleteCatById(CatId catId){
        log.debug("Deleting cat {} with all prescriptions", catId);
        catRepository.deleteCatWithAllPrescriptions(catId);
    }

}

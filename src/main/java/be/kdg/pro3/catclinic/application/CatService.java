package be.kdg.pro3.catclinic.application;

import be.kdg.pro3.catclinic.domain.Cat;
import be.kdg.pro3.catclinic.domain.CatId;
import be.kdg.pro3.catclinic.domain.CatOwnerId;
import be.kdg.pro3.catclinic.domain.Gender;

import java.time.LocalDate;
import java.util.List;

public interface CatService{
    List<Cat> getAllCats();
    List<Cat> getCatsFilteredByAgeAndByWeight(int minAge, int maxAge, int minWeight, int maxWeight);
    List<Cat> getCatsFilteredByMedicationName(String medicationName);
    List<Cat> getCatBySearchRequest(String catName, Integer minAge, Integer maxAge, Integer minWeight, Integer maxWeight);
    Cat getCatById(CatId id);
    void updateCat(CatId id, String name, LocalDate dateOfBirth, Gender gender, double weightInKilos, String photo);
    void registerNewCat(CatOwnerId ownerId, String name, LocalDate dateOfBirth, Gender gender, double weightInKilos, String photo);
    List<Cat> getCatsForOwner(CatOwnerId catOwnerId);
    void deleteCatById(CatId catId);
}

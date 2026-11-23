package be.kdg.pro3.catclinic.presistence;

import be.kdg.pro3.catclinic.domain.Cat;
import be.kdg.pro3.catclinic.domain.CatId;
import be.kdg.pro3.catclinic.domain.CatOwnerId;
import be.kdg.pro3.catclinic.domain.MedicationId;

import java.util.List;
import java.util.Optional;

public class CatRepositoryH2 implements CatRepository{
    @Override
    public void save(Cat cat){

    }

    @Override
    public void saveCats(List<Cat> cats){

    }

    @Override
    public List<Cat> getCats(){
        return List.of();
    }

    @Override
    public List<Cat> getCatsFilteredByAgeAndByWeight(int minAge, int maxAge, int minWeight, int maxWeight){
        return List.of();
    }

    @Override
    public List<Cat> getCatsFilteredByMedicationId(MedicationId medicationId){
        return List.of();
    }

    @Override
    public List<Cat> getCatsBySearchRequest(String catName, Integer minAge, Integer maxAge, Integer minWeight, Integer maxWeight){
        return List.of();
    }

    @Override
    public Optional<Cat> getCatById(CatId id){
        return Optional.empty();
    }

    @Override
    public List<Cat> getCatByName(String name){
        return List.of();
    }

    @Override
    public List<Cat> getCatByIdOfOwner(CatOwnerId id){
        return List.of();
    }
}

package be.kdg.pro3.catclinic.presistence;

import be.kdg.pro3.catclinic.domain.Cat;
import be.kdg.pro3.catclinic.domain.CatId;
import be.kdg.pro3.catclinic.domain.CatOwnerId;
import be.kdg.pro3.catclinic.domain.MedicationId;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
@Profile("jpa")
public class JpaCatRepositoryAdapter implements CatRepository{
    private SpringDataCatRepository jpa;

    public JpaCatRepositoryAdapter(SpringDataCatRepository jpa){
        this.jpa = jpa;
    }

    @Override
    public void save(Cat cat){
        jpa.save(cat);
    }

    @Override
    public void saveCats(List<Cat> cats){
        jpa.saveAll(cats);
    }

    @Override
    public List<Cat> getCats(){
        return jpa.findAll();
    }

    @Override  //console app
    public List<Cat> getCatsFilteredByAgeAndByWeight(int minAge, int maxAge, int minWeight, int maxWeight){
        return getCatsBySearchRequest(null, minAge, maxAge, minWeight, maxWeight);
    }

    @Override
    public List<Cat> getCatsBySearchRequest(String catName, Integer minAge, Integer maxAge, Integer minWeight, Integer maxWeight){
        LocalDate today = LocalDate.now();

        String name = catName == null ? "" : catName.trim();
        LocalDate bornFrom = maxAge == null
                ? LocalDate.of(1900, 1, 1)
                : today.minusYears(maxAge + 1).plusDays(1);
        LocalDate bornTo = minAge == null ? today : today.minusYears(minAge);
        double weightFrom = minWeight == null ? 0 : minWeight;
        double weightTo = maxWeight == null ? Double.MAX_VALUE : maxWeight;

        return jpa.findByNameContainingIgnoreCaseAndDateOfBirthBetweenAndWeightInKilosBetween(
                name, bornFrom, bornTo, weightFrom, weightTo);
    }

    @Override
    public List<Cat> getCatsFilteredByMedicationId(MedicationId medicationId){
        return jpa.findAllByMedicationId(medicationId);
    }

    @Override
    public Optional<Cat> getCatById(CatId id){
        return jpa.findById(id);
    }

    @Override
    public List<Cat> getCatByName(String name){
        return jpa.findByName(name);
    }

    @Override
    public List<Cat> getCatByIdOfOwner(CatOwnerId id){
        return jpa.findByOwnerId(id);
    }

    @Override
    public void deleteCatWithAllPrescriptions(CatId catId){
        jpa.deleteById(catId);
    }

    @Override
    public void deleteCatsByOwnerId(CatOwnerId ownerId){
        jpa.deleteByOwnerId(ownerId);
    }
}

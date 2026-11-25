package be.kdg.pro3.catclinic.presistence;

import be.kdg.pro3.catclinic.domain.Cat;
import be.kdg.pro3.catclinic.domain.CatId;
import be.kdg.pro3.catclinic.domain.CatOwnerId;
import be.kdg.pro3.catclinic.domain.MedicationId;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class H2CatRepository implements CatRepository{
    private final JdbcClient client;

    public H2CatRepository(JdbcClient client){
        this.client = client;
    }

    @Override
    public void save(Cat cat){
        client.sql("MERGE INTO cats (cat_id, name, date_of_birth, gender, weight_in_kilos, visits, is_hospitalized, photo, belonging_owner_id) " +
                        "KEY (cat_id) " +
                        "VALUES (:cat_id, :name, :date_of_birth, :gender, :weight_in_kilos, :visits, :is_hospitalized, :photo, :belonging_owner_id)")
                .param("cat_id", cat.getCatId().id())
                .param("name", cat.getName())
                .param("date_of_birth", cat.getDateOfBirth())
                .param("gender", cat.getGender().name())
                .param("weight_in_kilos", cat.getWeightInKilos())
                .param("visits", cat.getVisits())
                .param("is_hospitalized", cat.isHospitalized())
                .param("photo", cat.getPhoto())
                .param("belonging_owner_id", cat.getBelongingOwnerId().id())
                .update();
    }

    @Override
    public void saveCats(List<Cat> cats){
        cats.forEach(this::save);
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

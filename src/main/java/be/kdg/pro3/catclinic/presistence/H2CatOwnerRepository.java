package be.kdg.pro3.catclinic.presistence;

import be.kdg.pro3.catclinic.domain.*;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
public class H2CatOwnerRepository implements CatOwnerRepository{
    private final JdbcClient client;

    public H2CatOwnerRepository(JdbcClient client){
        this.client = client;
    }

    @Override
    public void save(CatOwner catOwner){

    }

    @Override
    public void saveOwners(List<CatOwner> owners){

    }

    @Override
    public List<CatOwner> getCatOwners(){
        return List.of();
    }

    @Override
    public List<CatOwner> getCatOwnerByItsName(String name){
        return List.of();
    }

    @Override
    public List<CatOwner> getCatOwnerByItsLanguage(PreferredCommunicationLanguage language){
        return List.of();
    }

    @Override
    public List<CatOwner> getOwnersByRegistrationDate(LocalDate registrationDate){
        return List.of();
    }

    @Override
    public List<CatOwner> getCatOwnerByCatsId(CatId id){
        return List.of();
    }

    @Override
    public Optional<CatOwner> getCatOwnerById(CatOwnerId id){
        return Optional.empty();
    }
}
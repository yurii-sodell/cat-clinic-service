package be.kdg.pro3.catclinic.presistence;

import be.kdg.pro3.catclinic.domain.CatOwner;
import be.kdg.pro3.catclinic.domain.CatOwnerId;
import be.kdg.pro3.catclinic.domain.PreferredCommunicationLanguage;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
@Profile("jpa")
public class JpaCatOwnerRepositoryAdapter implements CatOwnerRepository{

    private JpaCatOwnerRepository jpa;

    public JpaCatOwnerRepositoryAdapter(JpaCatOwnerRepository jpa){
        this.jpa = jpa;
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
    public Optional<CatOwner> getCatOwnerById(CatOwnerId id){
        return Optional.empty();
    }

    @Override
    public void deleteOwner(CatOwnerId catOwnerId){

    }
}

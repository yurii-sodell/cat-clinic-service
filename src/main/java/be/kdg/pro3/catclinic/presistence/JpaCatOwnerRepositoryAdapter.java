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

    private SpringDataCatOwnerRepository jpa;

    public JpaCatOwnerRepositoryAdapter(SpringDataCatOwnerRepository jpa){
        this.jpa = jpa;
    }

    @Override
    public void save(CatOwner catOwner){
        jpa.save(catOwner);
    }

    @Override
    public void saveOwners(List<CatOwner> owners){
        jpa.saveAll(owners);
    }

    @Override
    public List<CatOwner> getCatOwners(){
        return jpa.findAll();
    }

    @Override
    public List<CatOwner> getCatOwnerByItsName(String name){
        return jpa.findByName(name);
    }

    @Override
    public List<CatOwner> getCatOwnerByItsLanguage(PreferredCommunicationLanguage language){
        return jpa.findByPreferredCommunicationLanguage(language);
    }

    @Override
    public List<CatOwner> getOwnersByRegistrationDate(LocalDate registrationDate){
        return jpa.findByRegistrationDate(registrationDate);
    }

    @Override
    public Optional<CatOwner> getCatOwnerById(CatOwnerId id){
        return jpa.findById(id);
    }

    @Override
    public void deleteOwner(CatOwnerId catOwnerId){
        jpa.deleteById(catOwnerId);
    }
}

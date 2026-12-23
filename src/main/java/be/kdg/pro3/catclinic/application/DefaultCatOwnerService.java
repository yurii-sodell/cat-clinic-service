package be.kdg.pro3.catclinic.application;

import be.kdg.pro3.catclinic.application.exceptions.OwnerNotFoundException;
import be.kdg.pro3.catclinic.domain.Cat;
import be.kdg.pro3.catclinic.domain.CatOwner;
import be.kdg.pro3.catclinic.domain.CatOwnerId;
import be.kdg.pro3.catclinic.domain.PreferredCommunicationLanguage;
import be.kdg.pro3.catclinic.presistence.CatOwnerRepository;
import be.kdg.pro3.catclinic.presistence.CatRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class DefaultCatOwnerService implements CatOwnerService{
    private final CatOwnerRepository catOwnerRepository;
    private final CatRepository catRepository;

    public DefaultCatOwnerService(CatOwnerRepository catOwnerRepository, CatRepository catRepository){
        this.catOwnerRepository = catOwnerRepository;
        this.catRepository = catRepository;
    }

    @Override
    public List<CatOwner> getAllOwners(){
        return catOwnerRepository.getCatOwners();
    }

    @Override
    public List<CatOwner> getCatOwnerByCatsName(String name){
        List<Cat> foundCats = catRepository.getCatByName(name);
        return foundCats.stream()
                .map(Cat::getOwnerId)
                .map(catOwnerRepository::getCatOwnerById)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .toList();
    }


    @Override
    public List<CatOwner> getCatOwnerByItsName(String name){
        return catOwnerRepository.getCatOwnerByItsName(name);
    }

    @Override
    public List<CatOwner> getCatOwnerByItsLanguage(PreferredCommunicationLanguage language){
        return catOwnerRepository.getCatOwnerByItsLanguage(language);
    }

    @Override
    public List<CatOwner> getOwnersByRegistrationDate(LocalDate registrationDate){
        return catOwnerRepository.getOwnersByRegistrationDate(registrationDate);
    }

    @Override
    public void registerNewOwner(String name, String familyName,
                                 double livingSpaceSquareMeters, int amountOfKids,
                                 String ownerPersonsPhone, String photoOfOwnersIdCard,
                                 PreferredCommunicationLanguage preferredCommunicationLanguage,
                                 boolean smokesAtHome){
        catOwnerRepository.save(
                new CatOwner(
                        amountOfKids,
                        familyName,
                        livingSpaceSquareMeters,
                        name,
                        CatOwnerId.random(),
                        ownerPersonsPhone,
                        photoOfOwnersIdCard,
                        preferredCommunicationLanguage,
                        LocalDate.now(),
                        smokesAtHome
                ));

    }

    @Override
    public CatOwner getCatOwnerById(CatOwnerId id)  throws OwnerNotFoundException{
        return catOwnerRepository.getCatOwnerById(id)
                .orElseThrow(OwnerNotFoundException::new);
    }

    @Override
    public void deleteCatOwnerById(CatOwnerId catOwnerId){
        catOwnerRepository.deleteOwner(catOwnerId);
    }
}

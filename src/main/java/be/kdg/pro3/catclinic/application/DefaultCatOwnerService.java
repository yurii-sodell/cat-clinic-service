package be.kdg.pro3.catclinic.application;

import be.kdg.pro3.catclinic.application.exceptions.OwnerNotFoundException;
import be.kdg.pro3.catclinic.domain.Cat;
import be.kdg.pro3.catclinic.domain.CatOwner;
import be.kdg.pro3.catclinic.domain.CatOwnerId;
import be.kdg.pro3.catclinic.domain.PreferredCommunicationLanguage;
import be.kdg.pro3.catclinic.presistence.CatOwnerRepository;
import be.kdg.pro3.catclinic.presistence.CatRepository;
import org.springframework.transaction.annotation.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@Slf4j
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
        log.debug("Found {} cats with name {}, looking up their owners", foundCats.size(), name);
        return foundCats.stream()
                .map(Cat::getOwnerId)
                .map(catOwnerRepository::getCatOwnerById)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .toList();
    }


    @Override
    public List<CatOwner> getCatOwnerByItsName(String name){
        log.debug("Filtering owners by name: {}", name);
        return catOwnerRepository.getCatOwnerByItsName(name);
    }

    @Override
    public List<CatOwner> getCatOwnerByItsLanguage(PreferredCommunicationLanguage language){
        log.debug("Filtering owners by language: {}", language);
        return catOwnerRepository.getCatOwnerByItsLanguage(language);
    }

    @Override
    public List<CatOwner> getOwnersByRegistrationDate(LocalDate registrationDate){
        log.debug("Filtering owners by registration date: {}", registrationDate);
        return catOwnerRepository.getOwnersByRegistrationDate(registrationDate);
    }

    @Override
    public void registerNewOwner(String name, String familyName,
                                 double livingSpaceSquareMeters, int amountOfKids,
                                 String ownerPersonsPhone, String photoOfOwnersIdCard,
                                 PreferredCommunicationLanguage preferredCommunicationLanguage,
                                 boolean smokesAtHome){
        log.debug("Registering new owner {} {}", name, familyName);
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
    @Transactional
    public void deleteCatOwnerById(CatOwnerId catOwnerId){
        log.debug("Deleting cats of owner {}", catOwnerId);
        catRepository.deleteCatsByOwnerId(catOwnerId);
        log.debug("Deleting owner {}", catOwnerId);
        catOwnerRepository.deleteOwner(catOwnerId);
    }
}

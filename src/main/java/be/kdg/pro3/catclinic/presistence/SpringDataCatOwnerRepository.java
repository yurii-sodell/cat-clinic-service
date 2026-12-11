package be.kdg.pro3.catclinic.presistence;

import be.kdg.pro3.catclinic.domain.CatOwner;
import be.kdg.pro3.catclinic.domain.CatOwnerId;
import be.kdg.pro3.catclinic.domain.PreferredCommunicationLanguage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface SpringDataCatOwnerRepository extends JpaRepository<CatOwner, CatOwnerId>{
    List<CatOwner> findByName(String name);
    List<CatOwner> findByPreferredCommunicationLanguage(PreferredCommunicationLanguage language);
    List<CatOwner> findByRegistrationDate(LocalDate registrationDate);
}

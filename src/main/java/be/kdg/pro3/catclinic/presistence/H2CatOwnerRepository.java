package be.kdg.pro3.catclinic.presistence;

import be.kdg.pro3.catclinic.domain.CatId;
import be.kdg.pro3.catclinic.domain.CatOwner;
import be.kdg.pro3.catclinic.domain.CatOwnerId;
import be.kdg.pro3.catclinic.domain.PreferredCommunicationLanguage;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public class H2CatOwnerRepository implements CatOwnerRepository{
    private final JdbcClient client;

    public H2CatOwnerRepository(JdbcClient client){
        this.client = client;
    }

    @Override
    public void save(CatOwner catOwner){
        client.sql("MERGE INTO cat_owners (owner_id, name, family_name, living_space_square_meters, amount_of_kids, owner_persons_phone, photo_of_owners_id_card, registration_date, smokes_at_home, preferred_communication_language) " +
                        "KEY (owner_id) " +
                        "VALUES (:owner_id, :name, :family_name, :living_space_square_meters, :amount_of_kids, :owner_persons_phone, :photo_of_owners_id_card, :registration_date, :smokes_at_home, :preferred_communication_language)")
                .param("owner_id", catOwner.getOwnerId().id())
                .param("name", catOwner.getName())
                .param("family_name", catOwner.getFamilyName())
                .param("living_space_square_meters", catOwner.getLivingSpaceSquareMeters())
                .param("amount_of_kids", catOwner.getAmountOfKids())
                .param("owner_persons_phone", catOwner.getOwnerPersonsPhone())
                .param("photo_of_owners_id_card", catOwner.getPhotoOfOwnersIdCard())
                .param("registration_date", catOwner.getRegistrationDate())
                .param("smokes_at_home", catOwner.isSmokesAtHome())
                .param("preferred_communication_language", catOwner.getPreferredCommunicationLanguage().name())
                .update();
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

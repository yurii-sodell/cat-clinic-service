package be.kdg.pro3.catclinic.presistence;

import be.kdg.pro3.catclinic.domain.CatId;
import be.kdg.pro3.catclinic.domain.CatOwner;
import be.kdg.pro3.catclinic.domain.CatOwnerId;
import be.kdg.pro3.catclinic.domain.PreferredCommunicationLanguage;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Profile("h2")
@Repository
public class H2CatOwnerRepository implements CatOwnerRepository{
    private final JdbcClient client;

    private final RowMapper<CatOwner> catOwnerRowMapper = (rs, rowNum) -> new CatOwner(
            rs.getInt("amount_of_kids"),
            rs.getString("family_name"),
            rs.getDouble("living_space_square_meters"),
            rs.getString("name"),
            new CatOwnerId(rs.getObject("owner_id", UUID.class)),
            rs.getString("owner_persons_phone"),
            rs.getString("photo_of_owners_id_card"),
            PreferredCommunicationLanguage.valueOf(rs.getString("preferred_communication_language")),
            rs.getObject("registration_date", LocalDate.class),
            rs.getBoolean("smokes_at_home")
    );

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
        owners.forEach(this::save);
    }

    @Override
    public List<CatOwner> getCatOwners(){
        return client.sql("SELECT * FROM cat_owners")
                .query(catOwnerRowMapper)
                .list();
    }

    @Override
    public List<CatOwner> getCatOwnerByItsName(String name){
        return client.sql("""
                        SELECT * FROM cat_owners
                        WHERE LOWER(name) LIKE :name
                           OR LOWER(family_name) LIKE :name
                           OR LOWER(CONCAT(name, ' ', family_name)) LIKE :name
                        """)
                .param("name", "%" + name.trim().toLowerCase() + "%")
                .query(catOwnerRowMapper)
                .list();
    }

    @Override
    public List<CatOwner> getCatOwnerByItsLanguage(PreferredCommunicationLanguage language){
       return client.sql("SELECT * FROM cat_owners WHERE preferred_communication_language = :language")
                .param("language", language.name())
                .query(catOwnerRowMapper)
                .list();
    }

    @Override
    public List<CatOwner> getOwnersByRegistrationDate(LocalDate registrationDate){
        return client.sql("SELECT * FROM cat_owners WHERE registration_date = :registration_date")
                .param("registration_date", registrationDate)
                .query(catOwnerRowMapper)
                .list();
    }

    @Override
    public Optional<CatOwner> getCatOwnerById(CatOwnerId id){
        return client.sql("SELECT * FROM cat_owners WHERE owner_id = :owner_id")
                .param("owner_id", id.id())
                .query(catOwnerRowMapper)
                .list().stream().findFirst();
    }

    @Override
    public void deleteOwner(CatOwnerId catOwnerId){
        client.sql("DELETE FROM CATS WHERE BELONGING_OWNER_ID = :owner_id")
                .param("owner_id", catOwnerId.id())
                .update();

        client.sql("DELETE FROM cat_owners WHERE owner_id = :owner_id")
                .param("owner_id", catOwnerId.id())
                .update();
    }

}
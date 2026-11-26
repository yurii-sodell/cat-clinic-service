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
            rs.getBoolean("smokes_at_home"),
            new ArrayList<>()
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
        List<CatOwner> owners = client.sql("SELECT * FROM cat_owners")
                .query(catOwnerRowMapper)
                .list();

        return withCats(owners);
    }

    @Override
    public List<CatOwner> getCatOwnerByItsName(String name){
        List<CatOwner> owners = client.sql("""
                        SELECT * FROM cat_owners
                        WHERE LOWER(name) LIKE :name
                           OR LOWER(family_name) LIKE :name
                           OR LOWER(CONCAT(name, ' ', family_name)) LIKE :name
                        """)
                .param("name", "%" + name.trim().toLowerCase() + "%")
                .query(catOwnerRowMapper)
                .list();

        return withCats(owners);
    }

    @Override
    public List<CatOwner> getCatOwnerByItsLanguage(PreferredCommunicationLanguage language){
        List<CatOwner> owners = client.sql("SELECT * FROM cat_owners WHERE preferred_communication_language = :language")
                .param("language", language.name())
                .query(catOwnerRowMapper)
                .list();

        return withCats(owners);
    }

    @Override
    public List<CatOwner> getOwnersByRegistrationDate(LocalDate registrationDate){
        List<CatOwner> owners = client.sql("SELECT * FROM cat_owners WHERE registration_date = :registration_date")
                .param("registration_date", registrationDate)
                .query(catOwnerRowMapper)
                .list();

        return withCats(owners);
    }

    @Override
    public List<CatOwner> getCatOwnerByCatsId(CatId id){
        List<CatOwner> owners = client.sql("""
                        SELECT o.*
                        FROM cat_owners o
                        JOIN cats c ON c.belonging_owner_id = o.owner_id
                        WHERE c.cat_id = :cat_id
                        """)
                .param("cat_id", id.id())
                .query(catOwnerRowMapper)
                .list();

        return withCats(owners);
    }

    @Override
    public Optional<CatOwner> getCatOwnerById(CatOwnerId id){
        List<CatOwner> owners = client.sql("SELECT * FROM cat_owners WHERE owner_id = :owner_id")
                .param("owner_id", id.id())
                .query(catOwnerRowMapper)
                .list();

        return withCats(owners).stream().findFirst();
    }

    private List<CatOwner> withCats(List<CatOwner> owners){
        if(owners.isEmpty()) return owners;

        Map<CatOwnerId, CatOwner> ownersById = owners.stream()
                .collect(Collectors.toMap(CatOwner::getOwnerId, Function.identity()));

        client.sql("SELECT cat_id, belonging_owner_id FROM cats WHERE belonging_owner_id IN (:owner_ids)")
                .param("owner_ids", ownersById.keySet().stream().map(CatOwnerId::id).toList())
                .query((rs, rowNum) -> Map.entry(
                        rs.getObject("belonging_owner_id", UUID.class),
                        rs.getObject("cat_id", UUID.class)))
                .list()
                .forEach(pair -> ownersById.get(new CatOwnerId(pair.getKey()))
                        .getCats()
                        .add(new CatId(pair.getValue())));

        return owners;
    }
}
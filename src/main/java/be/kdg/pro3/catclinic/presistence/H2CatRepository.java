package be.kdg.pro3.catclinic.presistence;

import be.kdg.pro3.catclinic.domain.Cat;
import be.kdg.pro3.catclinic.domain.CatId;
import be.kdg.pro3.catclinic.domain.CatOwnerId;
import be.kdg.pro3.catclinic.domain.Gender;
import be.kdg.pro3.catclinic.domain.Medication;
import be.kdg.pro3.catclinic.domain.MedicationId;
import be.kdg.pro3.catclinic.domain.MedicationType;
import be.kdg.pro3.catclinic.domain.Vaccine;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.RowCallbackHandler;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Profile("h2")
@Repository
public class H2CatRepository implements CatRepository{
    private final JdbcClient client;

    private final RowMapper<Cat> catRowMapper = (rs, rowNum) -> new Cat(
            rs.getString("name"),
            rs.getObject("date_of_birth", LocalDate.class),
            Gender.valueOf(rs.getString("gender")),
            new CatId(rs.getObject("cat_id", UUID.class)),
            rs.getDouble("weight_in_kilos"),
            rs.getInt("visits"),
            rs.getBoolean("is_hospitalized"),
            rs.getString("photo"),
            new CatOwnerId(rs.getObject("belonging_owner_id", UUID.class))
    );

    private final RowMapper<Medication> medicationRowMapper = (rs, rowNum) -> {
        Integer activationWindow = rs.getObject("activation_window", Integer.class);

        if(activationWindow != null){
            return new Vaccine(
                    rs.getString("title"),
                    rs.getBigDecimal("price"),
                    new MedicationId(rs.getObject("medication_id", UUID.class)),
                    rs.getInt("weeks_after_birth_to_start_medication"),
                    rs.getObject("market_release_date", LocalDate.class),
                    MedicationType.valueOf(rs.getString("medication_type")),
                    rs.getBoolean("is_prescription_needed"),
                    rs.getBoolean("can_be_gifted_on_cats_birthday"),
                    rs.getString("photo"),
                    activationWindow,
                    rs.getString("description")
            );
        }

        return new Medication(
                rs.getString("title"),
                rs.getBigDecimal("price"),
                new MedicationId(rs.getObject("medication_id", UUID.class)),
                rs.getInt("weeks_after_birth_to_start_medication"),
                rs.getObject("market_release_date", LocalDate.class),
                MedicationType.valueOf(rs.getString("medication_type")),
                rs.getBoolean("is_prescription_needed"),
                rs.getBoolean("can_be_gifted_on_cats_birthday"),
                rs.getString("photo")
        );
    };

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
                .param("belonging_owner_id", cat.getOwnerId().id())
                .update();
    }

    @Override
    @Transactional
    public void saveCats(List<Cat> cats){
        cats.forEach(this::save);
    }

    @Override
    public List<Cat> getCats(){
        List<Cat> cats = client.sql("SELECT * FROM cats")
                .query(catRowMapper)
                .list();

        return withPrescriptions(cats);
    }

    @Override //console app
    public List<Cat> getCatsFilteredByAgeAndByWeight(int minAge, int maxAge, int minWeight, int maxWeight){
        return getCatsBySearchRequest(null, minAge, maxAge, minWeight, maxWeight);
    }

    @Override
    public List<Cat> getCatsFilteredByMedicationId(MedicationId medicationId){
        List<Cat> cats = client.sql("""
                        SELECT c.*
                        FROM cats c
                        JOIN prescriptions p ON p.cat_id = c.cat_id
                        WHERE p.medication_id = :medication_id
                        """)
                .param("medication_id", medicationId.id())
                .query(catRowMapper)
                .list();

        return withPrescriptions(cats);
    }

    @Override
    public List<Cat> getCatsBySearchRequest(String catName, Integer minAge, Integer maxAge, Integer minWeight, Integer maxWeight){
        StringBuilder sql = new StringBuilder("SELECT * FROM cats WHERE 1 = 1");
        Map<String, Object> params = new HashMap<>();
        LocalDate today = LocalDate.now();

        if(catName != null && !catName.isBlank()){
            sql.append(" AND LOWER(name) LIKE :name");
            params.put("name", "%" + catName.trim().toLowerCase() + "%");
        }
        if(minAge != null){
            sql.append(" AND date_of_birth <= :latest_birth_date");
            params.put("latest_birth_date", today.minusYears(minAge));
        }
        if(maxAge != null){
            sql.append(" AND date_of_birth > :earliest_birth_date");
            params.put("earliest_birth_date", today.minusYears(maxAge + 1L));
        }
        if(minWeight != null){
            sql.append(" AND weight_in_kilos >= :min_weight");
            params.put("min_weight", minWeight);
        }
        if(maxWeight != null){
            sql.append(" AND weight_in_kilos <= :max_weight");
            params.put("max_weight", maxWeight);
        }

        List<Cat> cats = client.sql(sql.toString())
                .params(params)
                .query(catRowMapper)
                .list();

        return withPrescriptions(cats);
    }

    @Override
    public Optional<Cat> getCatById(CatId id){
        List<Cat> cats = client.sql("SELECT * FROM cats WHERE cat_id = :cat_id")
                .param("cat_id", id.id())
                .query(catRowMapper)
                .list();

        return withPrescriptions(cats).stream().findFirst();
    }

    @Override
    public List<Cat> getCatByName(String name){
        List<Cat> cats = client.sql("SELECT * FROM cats WHERE LOWER(name) LIKE :name")
                .param("name", "%" + name.trim().toLowerCase() + "%")
                .query(catRowMapper)
                .list();

        return withPrescriptions(cats);
    }

    @Override
    public List<Cat> getCatByIdOfOwner(CatOwnerId id){
        List<Cat> cats = client.sql("SELECT * FROM cats WHERE belonging_owner_id = :owner_id")
                .param("owner_id", id.id())
                .query(catRowMapper)
                .list();

        return withPrescriptions(cats);
    }

    private List<Cat> withPrescriptions(List<Cat> cats){
        if(cats.isEmpty()) return cats;

        Map<CatId, Cat> catsById = cats.stream()
                .collect(Collectors.toMap(Cat::getCatId, Function.identity()));

        client.sql("""
                    SELECT p.cat_id,
                           p.quantity,
                           m.title,
                           m.price,
                           m.medication_id,
                           m.weeks_after_birth_to_start_medication,
                           m.market_release_date,
                           m.medication_type,
                           m.is_prescription_needed,
                           m.can_be_gifted_on_cats_birthday,
                           m.photo,
                           v.activation_window,
                           v.description
                    FROM prescriptions p
                    JOIN medications m ON m.medication_id = p.medication_id
                    LEFT JOIN vaccines v ON v.medication_id = m.medication_id
                    WHERE p.cat_id IN (:cat_ids)
                    """)
                .param("cat_ids", catsById.keySet().stream().map(CatId::id).toList())
                .query((RowCallbackHandler) rs -> {
                    Cat cat = catsById.get(new CatId(rs.getObject("cat_id", UUID.class)));
                    Medication medication = medicationRowMapper.mapRow(rs, rs.getRow());

                    int quantity = rs.getInt("quantity");
                    IntStream.range(0, quantity).forEach(i -> cat.prescribe(medication));
                });

        return cats;
    }

    @Override
    public void deleteCatWithAllPrescriptions(CatId catId){
        client.sql("DELETE FROM CATS WHERE CAT_ID = :cat_id")
                .param("cat_id", catId.id())
                .update();
    }

    @Override
    public void deleteCatsByOwnerId(CatOwnerId ownerId){
        client.sql("DELETE FROM cats WHERE belonging_owner_id = :owner_id")
                .param("owner_id", ownerId.id())
                .update();
    }
}
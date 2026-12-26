package be.kdg.pro3.catclinic.presistence;

import be.kdg.pro3.catclinic.domain.Medication;
import be.kdg.pro3.catclinic.domain.MedicationId;
import be.kdg.pro3.catclinic.domain.MedicationType;
import be.kdg.pro3.catclinic.domain.Vaccine;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Profile("h2")
@Repository
public class H2MedicationRepository implements MedicationRepository{
    private final JdbcClient client;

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

    public H2MedicationRepository(JdbcClient client){
        this.client = client;
    }

    @Override
    @Transactional
    public void save(Medication medication){
        client.sql("MERGE INTO medications(medication_id, title, price, weeks_after_birth_to_start_medication, market_release_date, medication_type, is_prescription_needed, can_be_gifted_on_cats_birthday, photo) " +
                        "KEY (medication_id) " +
                        "VALUES (:medication_id, :title, :price, :weeks_after_birth_to_start_medication, :market_release_date, :medication_type, :is_prescription_needed, :can_be_gifted_on_cats_birthday, :photo)")
                .param("medication_id", medication.getMedicationId().id())
                .param("title", medication.getTitle())
                .param("price", medication.getPrice())
                .param("weeks_after_birth_to_start_medication", medication.getWeeksAfterBirthToStartMedication())
                .param("market_release_date", medication.getMarketReleaseDate())
                .param("medication_type", medication.getMedicationType().name())
                .param("is_prescription_needed", medication.isPrescriptionNeeded())
                .param("can_be_gifted_on_cats_birthday", medication.isCanBeGiftedOnCatsBirthday())
                .param("photo", medication.getPhoto())
                .update();

        if(medication instanceof Vaccine vaccine){
            client.sql("MERGE INTO vaccines(medication_id, activation_window, description) " +
                            "KEY (medication_id) " +
                            "VALUES (:medication_id, :activation_window, :description)")
                    .param("medication_id", vaccine.getMedicationId().id())
                    .param("activation_window", vaccine.getActivationWindow())
                    .param("description", vaccine.getDescription())
                    .update();
        }
    }

    @Override
    @Transactional
    public void saveMedications(List<Medication> medications){
        medications.forEach(this::save);
    }

    @Override
    public List<Medication> getMedications(){
        return client.sql("""
                        SELECT m.*, v.activation_window, v.description
                        FROM medications m
                        LEFT JOIN vaccines v ON v.medication_id = m.medication_id
                        """)
                .query(medicationRowMapper)
                .list();
    }

    @Override
    public List<Medication> getMedicationFilteredByPrescriptionNeed(boolean isPrescriptionNeeded){
        return client.sql("""
                        SELECT m.*, v.activation_window, v.description
                        FROM medications m
                        LEFT JOIN vaccines v ON v.medication_id = m.medication_id
                        WHERE m.is_prescription_needed = :is_prescription_needed
                        """)
                .param("is_prescription_needed", isPrescriptionNeeded)
                .query(medicationRowMapper)
                .list();
    }

    @Override
    public List<Medication> getMedicationFilteredByPrice(BigDecimal minPrice, BigDecimal maxPrice){
        return client.sql("""
                        SELECT m.*, v.activation_window, v.description
                        FROM medications m
                        LEFT JOIN vaccines v ON v.medication_id = m.medication_id
                        WHERE m.price BETWEEN :min_price AND :max_price
                        ORDER BY m.price
                        """)
                .param("min_price", minPrice)
                .param("max_price", maxPrice)
                .query(medicationRowMapper)
                .list();
    }

    @Override
    public List<Medication> getMedicationsBySearchRequest(BigDecimal minPrice, BigDecimal maxPrice, Boolean prescriptionNeeded, int size, int pageNumber){
        StringBuilder sql = new StringBuilder("SELECT m.*, v.activation_window, v.description FROM medications m " +
                "LEFT JOIN vaccines v ON v.medication_id = m.medication_id WHERE 1 = 1");
        Map<String, Object> params = new HashMap<>();

        if(minPrice != null){
            sql.append(" AND price >= :min_price");
            params.put("min_price", minPrice);
        }
        if(maxPrice != null){
            sql.append(" AND price <= :max_price");
            params.put("max_price", maxPrice);
        }
        if(prescriptionNeeded != null){
            sql.append(" AND is_prescription_needed = :is_prescription_needed");
            params.put("is_prescription_needed", prescriptionNeeded);
        }
        sql.append(" ORDER BY m.title LIMIT :size OFFSET :offset");
        params.put("size", size);
        params.put("offset", pageNumber * size);

        return client.sql(sql.toString())
                .params(params)
                .query(medicationRowMapper)
                .list();
    }

    @Override
    public int getTotalAmountOfMedicationsBySearchRequest(BigDecimal minPrice, BigDecimal maxPrice, Boolean prescriptionNeeded){
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM medications WHERE 1 = 1");
        Map<String, Object> params = new HashMap<>();

        if(minPrice != null){
            sql.append(" AND price >= :min_price");
            params.put("min_price", minPrice);
        }
        if(maxPrice != null){
            sql.append(" AND price <= :max_price");
            params.put("max_price", maxPrice);
        }
        if(prescriptionNeeded != null){
            sql.append(" AND is_prescription_needed = :is_prescription_needed");
            params.put("is_prescription_needed", prescriptionNeeded);
        }

        return client.sql(sql.toString())
                .params(params)
                .query(Integer.class)
                .single();
    }

    @Override
    public Optional<Medication> getMedicationByName(String name){
        return client.sql("""
                        SELECT m.*, v.activation_window, v.description
                        FROM medications m
                        LEFT JOIN vaccines v ON v.medication_id = m.medication_id
                        WHERE LOWER(m.title) = LOWER(:title) LIMIT 1
                        """)
                .param("title", name.trim())
                .query(medicationRowMapper)
                .optional();
    }

    @Override
    public Optional<Medication> getMedicationById(MedicationId medicationId){
        return client.sql("""
                        SELECT m.*, v.activation_window, v.description
                        FROM medications m
                        LEFT JOIN vaccines v ON v.medication_id = m.medication_id
                        WHERE m.medication_id = :medication_id
                        """)
                .param("medication_id", medicationId.id())
                .query(medicationRowMapper)
                .optional();
    }

    @Override
    public List<Medication> getMedicationsByAgeAllowance(long weeks){
        return client.sql("""
                        SELECT m.*, v.activation_window, v.description
                        FROM medications m
                        LEFT JOIN vaccines v ON v.medication_id = m.medication_id
                        WHERE m.weeks_after_birth_to_start_medication <= :weeks
                        """)
                .param("weeks", weeks)
                .query(medicationRowMapper)
                .list();
    }

    @Override
    public void deleteMedicationById(MedicationId id){
        client.sql("DELETE FROM medications WHERE medication_id = :id")
                .param("id", id.id())
                .update();
    }

}
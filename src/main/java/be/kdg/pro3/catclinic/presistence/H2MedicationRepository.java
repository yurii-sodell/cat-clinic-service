package be.kdg.pro3.catclinic.presistence;

import be.kdg.pro3.catclinic.domain.CatId;
import be.kdg.pro3.catclinic.domain.Medication;
import be.kdg.pro3.catclinic.domain.MedicationId;
import be.kdg.pro3.catclinic.domain.MedicationType;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.RowCallbackHandler;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Profile("h2")
@Repository
public class H2MedicationRepository implements MedicationRepository{
    private final JdbcClient client;

    private final RowMapper<Medication> medicationRowMapper = (rs, rowNum) -> new Medication(
            rs.getString("title"),
            rs.getBigDecimal("price"),
            new MedicationId(rs.getObject("product_id", UUID.class)),
            rs.getInt("weeks_after_birth_to_start_medication"),
            rs.getObject("market_release_date", LocalDate.class),
            MedicationType.valueOf(rs.getString("medication_type")),
            rs.getBoolean("is_prescription_needed"),
            rs.getBoolean("can_be_gifted_on_cats_birthday"),
            rs.getString("photo")
    );

    public H2MedicationRepository(JdbcClient client){
        this.client = client;
    }

    @Override
    public void save(Medication medication){
        client.sql("MERGE INTO medications (product_id, title, price, weeks_after_birth_to_start_medication, market_release_date, medication_type, is_prescription_needed, can_be_gifted_on_cats_birthday, photo) " +
                        "KEY (product_id) " +
                        "VALUES (:product_id, :title, :price, :weeks_after_birth_to_start_medication, :market_release_date, :medication_type, :is_prescription_needed, :can_be_gifted_on_cats_birthday, :photo)")
                .param("product_id", medication.getProductId().uuid())
                .param("title", medication.getTitle())
                .param("price", medication.getPrice())
                .param("weeks_after_birth_to_start_medication", medication.getWeeksAfterBirthToStartMedication())
                .param("market_release_date", medication.getMarketReleaseDate())
                .param("medication_type", medication.getMedicationType().name())
                .param("is_prescription_needed", medication.isPrescriptionNeeded())
                .param("can_be_gifted_on_cats_birthday", medication.isCanBeGiftedOnCatsBirthday())
                .param("photo", medication.getPhoto())
                .update();
    }

    @Override
    public void saveMedications(List<Medication> medications){
        medications.forEach(this::save);
    }

    @Override
    public List<Medication> getMedications(){
        List<Medication> medications = client.sql("SELECT * FROM medications")
                .query(medicationRowMapper)
                .list();

        return withAssignedCats(medications);
    }

    @Override
    public List<Medication> getMedicationFilteredByPrescriptionNeed(boolean isPrescriptionNeeded){
        List<Medication> medications = client.sql("SELECT * FROM medications WHERE is_prescription_needed = :is_prescription_needed")
                .param("is_prescription_needed", isPrescriptionNeeded)
                .query(medicationRowMapper)
                .list();

        return withAssignedCats(medications);
    }

    @Override
    public List<Medication> getMedicationFilteredByPrice(BigDecimal minPrice, BigDecimal maxPrice){
        List<Medication> medications = client.sql("""
                        SELECT * FROM medications
                        WHERE price BETWEEN :min_price AND :max_price
                        ORDER BY price
                        """)
                .param("min_price", minPrice)
                .param("max_price", maxPrice)
                .query(medicationRowMapper)
                .list();

        return withAssignedCats(medications);
    }

    @Override
    public Optional<Medication> getMedicationIdByName(String name){
        List<Medication> medications = client.sql("SELECT * FROM medications WHERE LOWER(title) = LOWER(:title) LIMIT 1")
                .param("title", name.trim())
                .query(medicationRowMapper)
                .list();

        return withAssignedCats(medications).stream().findFirst();
    }

    @Override
    public Optional<Medication> getMedicationIdById(MedicationId medicationId){
        List<Medication> medications = client.sql("SELECT * FROM medications WHERE product_id = :product_id")
                .param("product_id", medicationId.uuid())
                .query(medicationRowMapper)
                .list();

        return withAssignedCats(medications).stream().findFirst();
    }

    @Override
    public List<Medication> getMedicationsByAgeAllowance(long weeks){
        List<Medication> medications = client.sql("""
                        SELECT * FROM medications
                        WHERE weeks_after_birth_to_start_medication <= :weeks
                        """)
                .param("weeks", weeks)
                .query(medicationRowMapper)
                .list();

        return withAssignedCats(medications);
    }

    private List<Medication> withAssignedCats(List<Medication> medications){
        if(medications.isEmpty()) return medications;

        Map<MedicationId, Medication> medicationsById = medications.stream()
                .collect(Collectors.toMap(Medication::getProductId, Function.identity()));

        client.sql("SELECT cat_id, medication_id, quantity FROM prescriptions WHERE medication_id IN (:medication_ids)")
                .param("medication_ids", medicationsById.keySet().stream().map(MedicationId::uuid).toList())
                .query((RowCallbackHandler) rs -> {
                    Medication medication = medicationsById.get(new MedicationId(rs.getObject("medication_id", UUID.class)));
                    CatId catId = new CatId(rs.getObject("cat_id", UUID.class));
                    int quantity = rs.getInt("quantity");
                    for(int i = 0; i < quantity; i++){
                        medication.prescribeTo(catId);
                    }
                });

        return medications;
    }
}
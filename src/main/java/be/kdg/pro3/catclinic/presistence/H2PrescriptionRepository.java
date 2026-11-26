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

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Profile("h2")
@Repository
public class H2PrescriptionRepository implements PrescriptionsRepository{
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

    public H2PrescriptionRepository(JdbcClient client){
        this.client = client;
    }

    @Override
    public List<Medication> getMedicationPrescriptedByCatId(CatId catId){
        List<Map.Entry<Medication, Integer>> rows = client.sql("""
                        SELECT m.*, p.quantity
                        FROM prescriptions p
                        JOIN medications m ON m.product_id = p.medication_id
                        WHERE p.cat_id = :cat_id
                        """)
                .param("cat_id", catId.id())
                .query((rs, rowNum) -> Map.entry(
                        medicationRowMapper.mapRow(rs, rowNum),
                        rs.getInt("quantity")))
                .list();

        List<Medication> distinctMedications = rows.stream().map(Map.Entry::getKey).toList();
        withAssignedCats(distinctMedications);

        return rows.stream()
                .flatMap(row -> Collections.nCopies(row.getValue(), row.getKey()).stream())
                .toList();
    }

    @Override
    public void assignPrescription(MedicationId medicationId, CatId catId){
        int updatedRows = client.sql("""
                        UPDATE prescriptions
                        SET quantity = quantity + 1
                        WHERE cat_id = :cat_id AND medication_id = :medication_id
                        """)
                .param("cat_id", catId.id())
                .param("medication_id", medicationId.uuid())
                .update();

        if(updatedRows == 0){
            client.sql("INSERT INTO prescriptions (cat_id, medication_id, quantity) VALUES (:cat_id, :medication_id, 1)")
                    .param("cat_id", catId.id())
                    .param("medication_id", medicationId.uuid())
                    .update();
        }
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
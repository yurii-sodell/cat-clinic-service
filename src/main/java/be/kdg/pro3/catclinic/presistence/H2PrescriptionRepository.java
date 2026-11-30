package be.kdg.pro3.catclinic.presistence;

import be.kdg.pro3.catclinic.application.dto.GroupedPrescriptionResponseEntity;
import be.kdg.pro3.catclinic.domain.CatId;
import be.kdg.pro3.catclinic.domain.Medication;
import be.kdg.pro3.catclinic.domain.MedicationId;
import be.kdg.pro3.catclinic.domain.MedicationType;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Profile("h2")
@Repository
public class H2PrescriptionRepository implements PrescriptionsRepository{
    private final JdbcClient client;

    private final RowMapper<Map.Entry<Medication, Integer>> prescriptionRowMapper = (rs, rowNum) -> Map.entry(
            new Medication(
                    rs.getString("title"),
                    rs.getBigDecimal("price"),
                    new MedicationId(rs.getObject("product_id", UUID.class)),
                    rs.getInt("weeks_after_birth_to_start_medication"),
                    rs.getObject("market_release_date", LocalDate.class),
                    MedicationType.valueOf(rs.getString("medication_type")),
                    rs.getBoolean("is_prescription_needed"),
                    rs.getBoolean("can_be_gifted_on_cats_birthday"),
                    rs.getString("photo")
            ),
            rs.getInt("quantity")
    );

    public H2PrescriptionRepository(JdbcClient client){
        this.client = client;
    }

    @Override
    public GroupedPrescriptionResponseEntity getMedicationPrescriptedByCatId(CatId catId){
        Map<Medication, Integer> medicationsWithQuantity = client.sql("""
                        SELECT m.*, p.quantity
                        FROM prescriptions p
                        JOIN medications m ON m.product_id = p.medication_id
                        WHERE p.cat_id = :cat_id
                        """)
                .param("cat_id", catId.id())
                .query(prescriptionRowMapper)
                .list()
                .stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        Integer::sum,
                        LinkedHashMap::new
                ));

        return new GroupedPrescriptionResponseEntity(medicationsWithQuantity);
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
}
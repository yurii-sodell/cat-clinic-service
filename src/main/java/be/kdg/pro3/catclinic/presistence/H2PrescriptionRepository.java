package be.kdg.pro3.catclinic.presistence;

import be.kdg.pro3.catclinic.domain.CatId;
import be.kdg.pro3.catclinic.domain.Medication;
import be.kdg.pro3.catclinic.domain.MedicationId;
import be.kdg.pro3.catclinic.domain.MedicationType;
import be.kdg.pro3.catclinic.domain.Vaccine;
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

    private final RowMapper<Map.Entry<Medication, Integer>> prescriptionRowMapper = (rs, rowNum) -> {
        Integer activationWindow = rs.getObject("activation_window", Integer.class);

        if(activationWindow != null){
            return Map.entry(
                    new Vaccine(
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
                    ),
                    rs.getInt("quantity")
            );
        }

        return Map.entry(
                new Medication(
                        rs.getString("title"),
                        rs.getBigDecimal("price"),
                        new MedicationId(rs.getObject("medication_id", UUID.class)),
                        rs.getInt("weeks_after_birth_to_start_medication"),
                        rs.getObject("market_release_date", LocalDate.class),
                        MedicationType.valueOf(rs.getString("medication_type")),
                        rs.getBoolean("is_prescription_needed"),
                        rs.getBoolean("can_be_gifted_on_cats_birthday"),
                        rs.getString("photo")
                ),
                rs.getInt("quantity")
        );
    };

    public H2PrescriptionRepository(JdbcClient client){
        this.client = client;
    }

    @Override
    public Map<Medication, Integer> getMedicationPrescriptedByCatId(CatId catId){
        return client.sql("""
                        SELECT m.*, p.quantity, v.activation_window, v.description
                        FROM prescriptions p
                        JOIN medications m ON m.medication_id = p.medication_id
                        LEFT JOIN vaccines v ON v.medication_id = m.medication_id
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
    }

    @Override
    public void assignPrescription(MedicationId medicationId, CatId catId){
        client.sql("""
                        MERGE INTO prescriptions p
                        USING (SELECT CAST(:cat_id AS UUID) AS cat_id, CAST(:medication_id AS UUID) AS medication_id) s
                        ON p.cat_id = s.cat_id AND p.medication_id = s.medication_id
                        WHEN MATCHED THEN UPDATE SET quantity = p.quantity + 1
                        WHEN NOT MATCHED THEN INSERT (cat_id, medication_id, quantity) VALUES (s.cat_id, s.medication_id, 1)
                        """)
                .param("cat_id", catId.id())
                .param("medication_id", medicationId.id())
                .update();
    }
}
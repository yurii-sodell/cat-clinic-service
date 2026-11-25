package be.kdg.pro3.catclinic.presistence;

import be.kdg.pro3.catclinic.domain.CatId;
import be.kdg.pro3.catclinic.domain.Medication;
import be.kdg.pro3.catclinic.domain.MedicationId;
import be.kdg.pro3.catclinic.domain.MedicationType;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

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
        List<Medication> medications = client.sql("""
                        SELECT m.*
                        FROM prescriptions p
                        JOIN medications m ON m.product_id = p.medication_id
                        WHERE p.cat_id = :cat_id
                        """)
                .param("cat_id", catId.id())
                .query(medicationRowMapper)
                .list();
        return withAssignedCats(medications);
    }

    private List<Medication> withAssignedCats(List<Medication> medications){
        if(medications.isEmpty()) return medications;

        Map<MedicationId, Medication> medicationsById = medications.stream()
                .collect(Collectors.toMap(Medication::getProductId, Function.identity()));

        client.sql("SELECT cat_id, medication_id FROM prescriptions WHERE medication_id IN (:medication_ids)")
                .param("medication_ids", medicationsById.keySet().stream().map(MedicationId::uuid).toList())
                .query((rs, rowNum) -> Map.entry(
                        rs.getObject("medication_id", UUID.class),
                        rs.getObject("cat_id", UUID.class)))
                .list()
                .forEach(pair -> medicationsById.get(new MedicationId(pair.getKey()))
                        .prescribeTo(new CatId(pair.getValue())));

        return medications;
    }
}
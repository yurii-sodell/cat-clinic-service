package be.kdg.pro3.catclinic.presistence;

import be.kdg.pro3.catclinic.domain.Medication;
import be.kdg.pro3.catclinic.domain.MedicationId;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public class H2MedicationRepository implements MedicationRepository{
    private final JdbcClient client;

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
        return List.of();
    }

    @Override
    public List<Medication> getMedicationFilteredByPrescriptionNeed(boolean isPrescriptionNeeded){
        return List.of();
    }

    @Override
    public List<Medication> getMedicationFilteredByPrice(BigDecimal minPrice, BigDecimal maxPrice){
        return List.of();
    }

    @Override
    public Optional<Medication> getMedicationIdByName(String name){
        return Optional.empty();
    }

    @Override
    public Optional<Medication> getMedicationIdById(MedicationId medicationId){
        return Optional.empty();
    }

    @Override
    public List<Medication> getMedicationsByAgeAllowance(long weeks){
        return List.of();
    }
}

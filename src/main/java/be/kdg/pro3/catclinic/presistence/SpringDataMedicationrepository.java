package be.kdg.pro3.catclinic.presistence;

import be.kdg.pro3.catclinic.domain.Medication;
import be.kdg.pro3.catclinic.domain.MedicationId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;


interface SpringDataMedicationrepository extends JpaRepository<Medication, MedicationId>{
    List<Medication> getMedicationsByIsPrescriptionNeeded(boolean isPrescriptionNeeded);
    List<Medication> findAllByPriceIsBetween(BigDecimal min, BigDecimal max);
    Optional<Medication> findByTitleIsIgnoreCase(String title);
    List<Medication> findByWeeksAfterBirthToStartMedicationLessThanEqual(long ageInWeeks);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query(value = "delete from prescriptions where medication_id = :#{#id.id()}", nativeQuery = true)
    void deletePrescriptions(@Param("id") MedicationId id);
}

package be.kdg.pro3.catclinic.presistence;

import be.kdg.pro3.catclinic.domain.Cat;
import be.kdg.pro3.catclinic.domain.CatId;
import be.kdg.pro3.catclinic.domain.CatOwnerId;
import be.kdg.pro3.catclinic.domain.MedicationId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;

public interface SpringDataCatRepository extends JpaRepository<Cat, CatId>{
    List<Cat> findByName(String name);
    List<Cat> findByOwnerId(CatOwnerId id);
    void deleteByOwnerId(CatOwnerId id);
    List<Cat> findByNameContainingIgnoreCaseAndDateOfBirthBetweenAndWeightInKilosBetween(String name, LocalDate start, LocalDate end, Double min, Double max);

    @Query("select c from Cat c join c.medicationsThatWasAssignedToCat m where key(m).medicationId = :medicationId")
    List<Cat> findAllByMedicationId(MedicationId medicationId);
}

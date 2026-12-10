package be.kdg.pro3.catclinic.presistence;

import be.kdg.pro3.catclinic.domain.Cat;
import be.kdg.pro3.catclinic.domain.CatId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface SpringDataCatRepository extends JpaRepository<Cat, CatId>{
    List<Cat> findByNameContainingIgnoreCaseAndDateOfBirthBetweenAndWeightInKilosBetween(String name, LocalDate start, LocalDate end, Double min, Double max);
}

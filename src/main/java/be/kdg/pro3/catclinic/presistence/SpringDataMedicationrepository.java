package be.kdg.pro3.catclinic.presistence;

import be.kdg.pro3.catclinic.domain.Medication;
import be.kdg.pro3.catclinic.domain.MedicationId;
import org.springframework.data.jpa.repository.JpaRepository;

interface SpringDataMedicationrepository extends JpaRepository<Medication, MedicationId>{
}

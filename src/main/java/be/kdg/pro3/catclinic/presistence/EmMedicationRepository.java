package be.kdg.pro3.catclinic.presistence;

import be.kdg.pro3.catclinic.domain.Medication;
import be.kdg.pro3.catclinic.domain.MedicationId;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
@Profile("em")
public class EmMedicationRepository implements MedicationRepository{
    @PersistenceContext
    private EntityManager em;

    @Override
    @Transactional
    public void save(Medication medication){
        em.merge(medication);
    }

    @Override
    @Transactional
    public void saveMedications(List<Medication> medications){
        medications.forEach(em::merge);
    }

    @Override
    public List<Medication> getMedications(){
        return em.createQuery("SELECT m FROM Medication m", Medication.class)
                .getResultList();
    }

    @Override
    public List<Medication> getMedicationFilteredByPrescriptionNeed(boolean isPrescriptionNeeded){
        return em.createQuery("SELECT m FROM Medication m WHERE m.isPrescriptionNeeded = :needed", Medication.class)
                .setParameter("needed", isPrescriptionNeeded)
                .getResultList();
    }

    @Override
    public List<Medication> getMedicationFilteredByPrice(BigDecimal minPrice, BigDecimal maxPrice){
        return em.createQuery("SELECT m FROM Medication m WHERE m.price BETWEEN :minPrice AND :maxPrice", Medication.class)
                .setParameter("minPrice", minPrice)
                .setParameter("maxPrice", maxPrice)
                .getResultList();
    }

    @Override
    public List<Medication> getMedicationsBySearchRequest(BigDecimal minPrice, BigDecimal maxPrice, Boolean prescriptionNeeded, int size, int pageNumber){
        BigDecimal priceFrom = minPrice == null ? BigDecimal.ZERO : minPrice;
        BigDecimal priceTo = maxPrice == null ? BigDecimal.valueOf(Integer.MAX_VALUE) : maxPrice;

        String jpql = "SELECT m FROM Medication m WHERE m.price BETWEEN :priceFrom AND :priceTo"
                + (prescriptionNeeded == null ? "" : " AND m.isPrescriptionNeeded = :needed")
                + " ORDER BY m.title";

        TypedQuery<Medication> query = em.createQuery(jpql, Medication.class)
                .setParameter("priceFrom", priceFrom)
                .setParameter("priceTo", priceTo);
        if (prescriptionNeeded != null){
            query.setParameter("needed", prescriptionNeeded);
        }

        return query.setFirstResult(pageNumber * size)
                .setMaxResults(size)
                .getResultList();
    }

    @Override
    public int getTotalAmountOfMedicationsBySearchRequest(BigDecimal minPrice, BigDecimal maxPrice, Boolean prescriptionNeeded){
        BigDecimal priceFrom = minPrice == null ? BigDecimal.ZERO : minPrice;
        BigDecimal priceTo = maxPrice == null ? BigDecimal.valueOf(Integer.MAX_VALUE) : maxPrice;

        String jpql = "SELECT COUNT(m) FROM Medication m WHERE m.price BETWEEN :priceFrom AND :priceTo"
                + (prescriptionNeeded == null ? "" : " AND m.isPrescriptionNeeded = :needed");

        TypedQuery<Long> query = em.createQuery(jpql, Long.class)
                .setParameter("priceFrom", priceFrom)
                .setParameter("priceTo", priceTo);
        if (prescriptionNeeded != null){
            query.setParameter("needed", prescriptionNeeded);
        }

        return query.getSingleResult().intValue();
    }

    @Override
    public Optional<Medication> getMedicationByName(String name){
        return em.createQuery("SELECT m FROM Medication m WHERE LOWER(m.title) = LOWER(:title)", Medication.class)
                .setParameter("title", name)
                .getResultStream()
                .findFirst();
    }

    @Override
    public Optional<Medication> getMedicationById(MedicationId medicationId){
        return Optional.ofNullable(em.find(Medication.class, medicationId));
    }

    @Override
    public List<Medication> getMedicationsByAgeAllowance(long weeks){
        return em.createQuery("SELECT m FROM Medication m WHERE m.weeksAfterBirthToStartMedication <= :weeks", Medication.class)
                .setParameter("weeks", (int) weeks)
                .getResultList();
    }

    @Override
    public void deleteMedicationById(MedicationId id){
        em.createNativeQuery("DELETE FROM prescriptions WHERE medication_id = :id")
                .setParameter("id", id.id())
                .executeUpdate();
        Medication medication = em.find(Medication.class, id);
        if (medication != null){
            em.remove(medication);
        }
    }
}

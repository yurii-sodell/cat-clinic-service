package be.kdg.pro3.catclinic.presistence;

import be.kdg.pro3.catclinic.domain.Cat;
import be.kdg.pro3.catclinic.domain.CatId;
import be.kdg.pro3.catclinic.domain.CatOwnerId;
import be.kdg.pro3.catclinic.domain.MedicationId;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
@Profile("em")
public class EmCatRepository implements CatRepository{
    @PersistenceContext
    private EntityManager em;

    @Override
    @Transactional
    public void save(Cat cat){
        em.merge(cat);
    }

    @Override
    @Transactional
    public void saveCats(List<Cat> cats){
        cats.forEach(em::merge);
    }

    @Override
    public List<Cat> getCats(){
        return em.createQuery("SELECT c FROM Cat c", Cat.class)
                .getResultList();
    }

    @Override  //console app
    public List<Cat> getCatsFilteredByAgeAndByWeight(int minAge, int maxAge, int minWeight, int maxWeight){
        return getCatsBySearchRequest(null, minAge, maxAge, minWeight, maxWeight);
    }

    @Override
    public List<Cat> getCatsBySearchRequest(String catName, Integer minAge, Integer maxAge, Integer minWeight, Integer maxWeight){
        LocalDate today = LocalDate.now();

        String name = catName == null ? "" : catName.trim();
        LocalDate bornFrom = maxAge == null
                ? LocalDate.of(1900, 1, 1)
                : today.minusYears(maxAge + 1).plusDays(1);
        LocalDate bornTo = minAge == null ? today : today.minusYears(minAge);
        double weightFrom = minWeight == null ? 0 : minWeight;
        double weightTo = maxWeight == null ? Double.MAX_VALUE : maxWeight;

        return em.createQuery("""
                        SELECT c FROM Cat c
                        WHERE LOWER(c.name) LIKE LOWER(:name)
                        AND c.dateOfBirth BETWEEN :bornFrom AND :bornTo
                        AND c.weightInKilos BETWEEN :weightFrom AND :weightTo
                        """, Cat.class)
                .setParameter("name", "%" + name + "%")
                .setParameter("bornFrom", bornFrom)
                .setParameter("bornTo", bornTo)
                .setParameter("weightFrom", weightFrom)
                .setParameter("weightTo", weightTo)
                .getResultList();
    }

    @Override
    public List<Cat> getCatsFilteredByMedicationId(MedicationId medicationId){
        return em.createQuery("""
                        SELECT c FROM Cat c
                        JOIN c.medicationsThatWasAssignedToCat m
                        WHERE KEY(m).medicationId = :medicationId
                        """, Cat.class)
                .setParameter("medicationId", medicationId)
                .getResultList();
    }

    @Override
    public Optional<Cat> getCatById(CatId id){
        return Optional.ofNullable(em.find(Cat.class, id));
    }

    @Override
    public List<Cat> getCatByName(String name){
        return em.createQuery("SELECT c FROM Cat c WHERE c.name = :name", Cat.class)
                .setParameter("name", name)
                .getResultList();
    }

    @Override
    public List<Cat> getCatByIdOfOwner(CatOwnerId id){
        return em.createQuery("SELECT c FROM Cat c WHERE c.ownerId = :ownerId", Cat.class)
                .setParameter("ownerId", id)
                .getResultList();
    }

    @Override
    @Transactional
    public void deleteCatWithAllPrescriptions(CatId catId){
        Cat cat = em.find(Cat.class, catId);
        if (cat != null){
            em.remove(cat);
        }
    }

    @Override
    public void deleteCatsByOwnerId(CatOwnerId ownerId){
        getCatByIdOfOwner(ownerId).forEach(em::remove);
    }
}

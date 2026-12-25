package be.kdg.pro3.catclinic.presistence;

import be.kdg.pro3.catclinic.domain.CatOwner;
import be.kdg.pro3.catclinic.domain.CatOwnerId;
import be.kdg.pro3.catclinic.domain.PreferredCommunicationLanguage;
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
public class EmCatOwnerRepository implements CatOwnerRepository{
    @PersistenceContext
    private EntityManager em;

    @Override
    @Transactional
    public void save(CatOwner catOwner){
        em.merge(catOwner);
    }

    @Override
    @Transactional
    public void saveOwners(List<CatOwner> owners){
        owners.forEach(em::merge);
    }

    @Override
    public List<CatOwner> getCatOwners(){
        return em.createQuery("SELECT o FROM CatOwner o", CatOwner.class)
                .getResultList();
    }

    @Override
    public List<CatOwner> getCatOwnerByItsName(String name){
        return em.createQuery("SELECT o FROM CatOwner o WHERE o.name = :name", CatOwner.class)
                .setParameter("name", name)
                .getResultList();
    }

    @Override
    public List<CatOwner> getCatOwnerByItsLanguage(PreferredCommunicationLanguage language){
        return em.createQuery("SELECT o FROM CatOwner o WHERE o.preferredCommunicationLanguage = :language", CatOwner.class)
                .setParameter("language", language)
                .getResultList();
    }

    @Override
    public List<CatOwner> getOwnersByRegistrationDate(LocalDate registrationDate){
        return em.createQuery("SELECT o FROM CatOwner o WHERE o.registrationDate = :registrationDate", CatOwner.class)
                .setParameter("registrationDate", registrationDate)
                .getResultList();
    }

    @Override
    public Optional<CatOwner> getCatOwnerById(CatOwnerId id){
        return Optional.ofNullable(em.find(CatOwner.class, id));
    }

    @Override
    public void deleteOwner(CatOwnerId catOwnerId){
        CatOwner owner = em.find(CatOwner.class, catOwnerId);
        if (owner != null){
            em.remove(owner);
        }
    }
}

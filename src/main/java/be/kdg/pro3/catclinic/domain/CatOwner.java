package be.kdg.pro3.catclinic.domain;

import jakarta.persistence.AttributeOverride;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

@Entity
@Getter
@Table(name = "cat_owners")
public class CatOwner{
    @EmbeddedId
    @AttributeOverride(name ="id", column = @Column(name = "owner_id", nullable = false, insertable = false, updatable = false))
    private CatOwnerId ownerId;
    @Column(name="name", nullable = false, length = 100)
    private String name;
    @Column(name = "family_name", nullable = false, length = 100)
    private String familyName;
    @Column(name = "living_space_square_meters", nullable = false)
    private double livingSpaceSquareMeters;
    @Column(name = "amount_of_kids", nullable = false)
    private int amountOfKids;
    @Column(name = "owner_persons_phone", nullable = false, length = 30)
    private String ownerPersonsPhone;
    @Column(name = "photo_of_owners_id_card", nullable = false, length = 500)
    private String photoOfOwnersIdCard;
    @Column(name = "registration_date", nullable = false)
    private LocalDate registrationDate;
    @Column(name = "smokes_at_home", nullable = false)
    private boolean smokesAtHome;
    @Column(name = "preferred_communication_language", nullable = false, length = 10)
    @Enumerated(EnumType.STRING)
    private PreferredCommunicationLanguage preferredCommunicationLanguage;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "belonging_owner_id", insertable = false, updatable = false)
    private Set<Cat> cats  = new HashSet<>();

    public CatOwner(int amountOfKids, String familyName, double livingSpaceSquareMeters, String name,
                    CatOwnerId ownerId, String ownerPersonsPhone, String photoOfOwnersIdCard,
                    PreferredCommunicationLanguage preferredCommunicationLanguage,
                    LocalDate registrationDate, boolean smokesAtHome){
        this.amountOfKids = amountOfKids;
        this.familyName = familyName;
        this.livingSpaceSquareMeters = livingSpaceSquareMeters;
        this.name = name;
        this.ownerId = ownerId;
        this.ownerPersonsPhone = ownerPersonsPhone;
        this.photoOfOwnersIdCard = photoOfOwnersIdCard;
        this.preferredCommunicationLanguage = preferredCommunicationLanguage;
        this.registrationDate = registrationDate;
        this.smokesAtHome = smokesAtHome;
    }
    protected CatOwner(){}

    public void addCat(Cat cat){
        cats.add(cat);
    }

    public void addCats(List<Cat> cat){
        cats.addAll(cat);
    }

    @Override
    public String toString(){
        DateTimeFormatter registrationFormat = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        return String.format(
                "%n%-20s | %-15s | %-8.2f | %-6d | %-15s | %-10s | %-20s | %-15s",
                this.name,
                this.familyName,
                this.livingSpaceSquareMeters,
                this.amountOfKids,
                this.ownerPersonsPhone,
                this.preferredCommunicationLanguage.toString(),
                registrationFormat.format(this.registrationDate),
                this.smokesAtHome ? "Smokes at home" : "No smoking"
        );
    }

    @Override
    public boolean equals(Object o){
        if(o == null || getClass() != o.getClass()) return false;
        CatOwner catOwner = (CatOwner) o;
        return Objects.equals(ownerId, catOwner.ownerId);
    }

    @Override
    public int hashCode(){
        return Objects.hashCode(ownerId);
    }
}
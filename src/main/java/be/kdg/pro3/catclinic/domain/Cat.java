package be.kdg.pro3.catclinic.domain;

import jakarta.persistence.AttributeOverride;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Embedded;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapKeyJoinColumn;
import jakarta.persistence.Table;
import lombok.Getter;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

@Entity
@Table(name = "cats")
public class Cat{
    @Getter
    @Embedded
    @AttributeOverride(name = "id", column = @Column(name = "belonging_owner_id", nullable = false))
    private CatOwnerId ownerId;

    @ElementCollection
    @CollectionTable(name = "prescriptions",
            joinColumns = @JoinColumn(name = "cat_id", nullable = false))
    @MapKeyJoinColumn(name = "medication_id", nullable = false)
    @Column(name = "quantity", nullable = false)
    private Map<Medication, Integer> medicationsThatWasAssignedToCat = new HashMap<>();

    @Getter
    @EmbeddedId
    @AttributeOverride(name="id", column = @Column(name = "cat_id", nullable = false))
    private CatId catId;

    @Getter
    @Column(name="name", nullable = false, length = 100)
    private String name;

    @Getter
    @Column(name="date_of_birth", nullable = false, length = 100)
    private LocalDate dateOfBirth;

    @Getter
    @Enumerated(EnumType.STRING)
    @Column(name="gender", nullable = false, length = 100)
    private Gender gender;

    @Getter
    @Column(name="weight_in_kilos", nullable = false)
    private double weightInKilos;

    @Getter
    @Column(name="visits", nullable = false)
    private int visits;

    @Getter
    @Column(name="is_hospitalized", nullable = false)
    private boolean isHospitalized;

    @Getter
    @Column(name="photo", nullable = false)
    private String photo;

    protected Cat(){

    }

    public Cat(String name, LocalDate dateOfBirth, Gender gender, CatId catId,
               double weightInKilos, int visits, boolean isHospitalized,
               String photo, CatOwnerId ownerId){
        if(catId == null) throw new IllegalArgumentException("Cat id cannot be null");
        if(ownerId == null) throw new IllegalArgumentException("Cat owners ids cannot be null");
        if(visits < 0) throw new IllegalArgumentException("Visits cannot be less then null");
        this.catId = catId;
        this.visits = visits;
        this.isHospitalized = isHospitalized;
        this.ownerId = ownerId;

        setName(name);
        setDateOfBirth(dateOfBirth);
        setGender(gender);
        setWeightInKilos(weightInKilos);
        setPhoto(photo);
        this.medicationsThatWasAssignedToCat = new HashMap<>();
    }

    public void setDateOfBirth(LocalDate dateOfBirth){
        if(dateOfBirth.isAfter(LocalDate.now()))
            throw new IllegalArgumentException("Date of birth must be in the past");
        this.dateOfBirth = dateOfBirth;
    }

    public void setGender(Gender gender){
        if(gender == null) throw new IllegalArgumentException("Gender is not provided");
        this.gender = gender;
    }


    public void setName(String name){
        if(name == null || name.isEmpty()) throw new IllegalArgumentException("name cannot be empty");
        this.name = name;
    }

    public void setPhoto(String photo){
        if(photo == null) photo = "";
        this.photo = photo;
    }

    public void setWeightInKilos(double weightInKilos) throws IllegalArgumentException{
        if(weightInKilos < 0) throw new IllegalArgumentException("Weight cannot be less then 0");
        this.weightInKilos = weightInKilos;
    }

    public void prescribe(Medication medication){
        this.medicationsThatWasAssignedToCat.merge(medication, 1, Integer::sum);
    }

    public long getAge(){
        return ChronoUnit.YEARS.between(this.dateOfBirth, LocalDate.now());
    }

    public long getAgeInWeeks(){
        return ChronoUnit.WEEKS.between(this.dateOfBirth, LocalDate.now());
    }

    public Map<Medication, Integer> getMedicationsThatWasAssignedToCat(){
        return Collections.unmodifiableMap(medicationsThatWasAssignedToCat);
    }

    @Override
    public boolean equals(Object o){
        if(o == null || getClass() != o.getClass()) return false;
        Cat cat = (Cat) o;
        return Objects.equals(catId, cat.catId);
    }

    @Override
    public int hashCode(){
        return Objects.hashCode(catId);
    }

    @Override
    public String toString(){
        DateTimeFormatter birthdayFormat = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        return String.format(
                "%n%-20s | %-7s | %-12s | %-8.2f | %-6d | %-13s | %-20s | %-15s",
                this.name,
                this.gender.toString(),
                birthdayFormat.format(this.dateOfBirth),
                this.weightInKilos,
                this.visits,
                this.isHospitalized ? "Hospitalized" : "Not hospitalized",
                this.photo,
                this.ownerId
        );

    }
}

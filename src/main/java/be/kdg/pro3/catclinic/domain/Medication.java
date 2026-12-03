package be.kdg.pro3.catclinic.domain;

import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Entity
@Table(name = "medications")
public class Medication{


    @Getter
    @EmbeddedId

    private MedicationId medicationId;

    @Getter
    private String title;
    @Getter
    private BigDecimal price;
    @Getter
    private int weeksAfterBirthToStartMedication;
    @Getter
    private LocalDate marketReleaseDate;
    @Getter
    private MedicationType medicationType;
    @Getter
    private boolean isPrescriptionNeeded;
    @Getter
    private boolean canBeGiftedOnCatsBirthday;
    @Getter
    private String photo;



    public Medication(String title, BigDecimal price, MedicationId productId,
                      int weeksAfterBirthToStartMedication, LocalDate marketReleaseDate,
                      MedicationType medicationType, boolean isPrescriptionNeeded,
                      boolean canBeGiftedOnCatsBirthday, String photo){
        this.title = title;
        this.price = price;
        this.medicationId = productId;
        this.weeksAfterBirthToStartMedication = weeksAfterBirthToStartMedication;
        this.marketReleaseDate = marketReleaseDate;
        this.medicationType = medicationType;
        this.isPrescriptionNeeded = isPrescriptionNeeded;
        this.canBeGiftedOnCatsBirthday = canBeGiftedOnCatsBirthday;
        this.photo = photo;
    }

    @Override
    public String toString(){
        DateTimeFormatter releaseFormat = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        return String.format(
                "%n%-20s | %-10s | %-8.2f | %-10s | %-6d | %-12s | %-13s | %-20s",
                this.title,
                this.medicationId,
                this.price,
                this.medicationType.toString(),
                this.weeksAfterBirthToStartMedication,
                releaseFormat.format(this.marketReleaseDate),
                this.isPrescriptionNeeded ? "Prescription" : "No prescription",
                this.canBeGiftedOnCatsBirthday ? "Giftable" : "Not giftable"
        );
    }

    @Override
    public boolean equals(Object o){
        if(o == null || getClass() != o.getClass()) return false;
        Medication that = (Medication) o;
        return Objects.equals(medicationId, that.medicationId);
    }

    @Override
    public int hashCode(){
        return Objects.hashCode(medicationId);
    }
}

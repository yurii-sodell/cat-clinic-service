package be.kdg.pro3.catclinic.domain;

import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Table;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

@Entity
@Table(name = "medications")
@Inheritance(strategy = InheritanceType.JOINED)
@Getter
public class Medication{

    @EmbeddedId
    @AttributeOverride(name = "id", column = @Column(name = "medication_id", nullable = false, insertable = false, updatable = false))
    private MedicationId medicationId;

    @Column(name = "title", nullable = false, length = 100)
    private String title;

    @Column(name = "price", nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Column(name = "weeks_after_birth_to_start_medication", nullable = false)
    private int weeksAfterBirthToStartMedication;

    @Column(name = "market_release_date", nullable = false)
    private LocalDate marketReleaseDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "medication_type", nullable = false, length = 30)
    private MedicationType medicationType;

    @Column(name = "is_prescription_needed", nullable = false)
    private boolean isPrescriptionNeeded;

    @Column(name = "can_be_gifted_on_cats_birthday", nullable = false)
    private boolean canBeGiftedOnCatsBirthday;

    @Column(name = "photo", nullable = false, length = 500)
    private String photo;

    protected Medication() {
    }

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

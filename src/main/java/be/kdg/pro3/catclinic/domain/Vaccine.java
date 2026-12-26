package be.kdg.pro3.catclinic.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;
import lombok.Getter;
import org.springframework.web.bind.annotation.GetMapping;

import java.math.BigDecimal;
import java.time.LocalDate;


@Entity
@Table(name = "vaccines")
@PrimaryKeyJoinColumn(referencedColumnName = "medication_id")
@Getter
public class Vaccine extends Medication{

    @Column(name = "activation_window", nullable = false)
    private int activationWindow;

    @Column(name = "description", nullable = true, length = 500)
    private String description;


    protected Vaccine(){}

    public Vaccine(String title, BigDecimal price, MedicationId productId, int weeksAfterBirthToStartMedication, LocalDate marketReleaseDate, MedicationType medicationType, boolean isPrescriptionNeeded, boolean canBeGiftedOnCatsBirthday, String photo, int activationWindow, String description){
        super(title, price, productId, weeksAfterBirthToStartMedication, marketReleaseDate, medicationType, isPrescriptionNeeded, canBeGiftedOnCatsBirthday, photo);
        this.activationWindow = activationWindow;
        this.description = description;
    }

}


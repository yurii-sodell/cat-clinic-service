package be.kdg.pro3.catclinic.presentation.web;

import be.kdg.pro3.catclinic.domain.Gender;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Setter
@Getter
public class CatRegistrationForm{

    @NotBlank(message = "Name cannot be empty")
    @Size(max = 100, message = "Name is too long")
    private String name;

    @NotNull(message = "Date of birth cannot be empty")
    @PastOrPresent(message = "Date of birth cannot be in the future")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dateOfBirth;

    @NotNull(message = "Choose gender")
    private Gender gender;

    @NotNull(message = "Weight cannot be empty")
    @DecimalMin(value = "0.0", inclusive = false, message = "Weight must be above 0")
    @DecimalMax(value = "30.0", inclusive = false, message = "Weight must be below 30")
    private Double weightInKilos;

    private String photo;

    public CatRegistrationForm(){

    }

    @Override
    public String toString(){
        return "CatRegistrationForm{" +
                "name='" + name + '\'' +
                ", dateOfBirth=" + dateOfBirth +
                ", gender=" + gender +
                ", weightInKilos=" + weightInKilos +
                ", photo='" + photo + '\'' +
                '}';
    }
}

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

    @NotBlank(message = "Name cannot contain only blanks")
    @NotNull(message = "Name cannot be empty")
    @Size(max = 100, message = "Cat name cannot be longer than 100 characters")
    private String name;

    @NotNull(message = "Date cannot be empty")
    @PastOrPresent(message = "Date must be in present or past")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dateOfBirth;

    @NotNull(message = "Gender cannot be empty")
    private Gender gender;

    @NotNull(message = "Weight cannot be empty")
    @DecimalMin(value = "0.0", inclusive = false, message = "Weight cannot be negative")
    @DecimalMax(value="30.0", inclusive = false, message = "Weight cannot be more than 30")
    private Double weightInKilos;

    private String photo;

    public CatRegistrationForm(){

    }
}

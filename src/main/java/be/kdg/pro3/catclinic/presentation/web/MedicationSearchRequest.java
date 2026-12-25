package be.kdg.pro3.catclinic.presentation.web;

import jakarta.annotation.Nullable;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class MedicationSearchRequest{

    @PositiveOrZero(message = "Min price cannot be negative")
    @Nullable
    private BigDecimal minPrice;

    @PositiveOrZero(message = "Max price cannot be negative")
    @Nullable
    private BigDecimal maxPrice;

    @Nullable
    private Boolean prescriptionNeeded;

    public MedicationSearchRequest(@Nullable BigDecimal minPrice,
                                   @Nullable BigDecimal maxPrice,
                                   @Nullable Boolean prescriptionNeeded) throws IllegalArgumentException{
        if(minPrice != null && maxPrice != null && minPrice.compareTo(maxPrice) > 0) throw new IllegalArgumentException("Min price must be lower than max price");

        this.minPrice = minPrice;
        this.maxPrice = maxPrice;
        this.prescriptionNeeded = prescriptionNeeded;
    }

    @Override
    public String toString(){
        return "MedicationSearchRequest{" +
                "minPrice=" + minPrice +
                ", maxPrice=" + maxPrice +
                ", prescriptionNeeded=" + prescriptionNeeded +
                '}';
    }
}

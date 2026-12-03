package be.kdg.pro3.catclinic.domain;

import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

@Embeddable
public record MedicationId(UUID id) implements Serializable{
    public MedicationId{
        Objects.requireNonNull(id, "UUID cannot be empty");
    }

    public static MedicationId random(){
        return new MedicationId(UUID.randomUUID());
    }

    public static MedicationId parse(String id){
        return new MedicationId(UUID.fromString(id));
    }

    @Override
    public String toString(){
        return id.toString();
    }
}

package be.kdg.pro3.catclinic.domain;

import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

@Embeddable
public record CatId(UUID id) implements Serializable{
    public CatId{
        Objects.requireNonNull(id, "Cat id cannot be null");
    }

    public static CatId random(){
        return new CatId(UUID.randomUUID());
    }

    public static CatId parse(String value){
        return new CatId(UUID.fromString(value));
    }

    @Override
    public String toString(){
        return id.toString();
    }
}

package be.kdg.pro3.catclinic.domain;

import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

@Embeddable
public record CatOwnerId(UUID id) implements Serializable{
    public CatOwnerId{
        Objects.requireNonNull(id);
    }

    public static CatOwnerId parse(String id){
        return new CatOwnerId(UUID.fromString(id));
    }

    public static CatOwnerId random(){
        return new CatOwnerId(UUID.randomUUID());
    }

    @Override
    public String toString(){
        return id.toString();
    }
}

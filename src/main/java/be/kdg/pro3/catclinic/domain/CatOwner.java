package be.kdg.pro3.catclinic.domain;

import lombok.Getter;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

public class CatOwner{
    @Getter private CatOwnerId ownerId;
    @Getter private String name;
    @Getter private String familyName;
    @Getter private double livingSpaceSquareMeters;
    @Getter private int amountOfKids;
    @Getter private String ownerPersonsPhone;
    @Getter private String photoOfOwnersIdCard;
    @Getter private LocalDate registrationDate;
    @Getter private boolean smokesAtHome;
    @Getter private PreferredCommunicationLanguage preferredCommunicationLanguage;

    public CatOwner(int amountOfKids, String familyName, double livingSpaceSquareMeters, String name,
                    CatOwnerId ownerId, String ownerPersonsPhone, String photoOfOwnersIdCard,
                                             PreferredCommunicationLanguage preferredCommunicationLanguage,
                                             LocalDate registrationDate, boolean smokesAtHome){

        this.amountOfKids = amountOfKids;
        this.familyName = familyName;
        this.livingSpaceSquareMeters = livingSpaceSquareMeters;
        this.name = name;
        this.ownerId = ownerId;
        this.ownerPersonsPhone = ownerPersonsPhone;
        this.photoOfOwnersIdCard = photoOfOwnersIdCard;
        this.preferredCommunicationLanguage = preferredCommunicationLanguage;
        this.registrationDate = registrationDate;
        this.smokesAtHome = smokesAtHome;
    }

    @Override
    public String toString(){
        DateTimeFormatter registrationFormat = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        return String.format(
                "%n%-20s | %-15s | %-8.2f | %-6d | %-15s | %-10s | %-20s | %-15s",
                this.name,
                this.familyName,
                this.livingSpaceSquareMeters,
                this.amountOfKids,
                this.ownerPersonsPhone,
                this.preferredCommunicationLanguage.toString(),
                registrationFormat.format(this.registrationDate),
                this.smokesAtHome ? "Smokes at home" : "No smoking"
        );
    }

    @Override
    public boolean equals(Object o){
        if(o == null || getClass() != o.getClass()) return false;
        CatOwner catOwner = (CatOwner) o;
        return Objects.equals(ownerId, catOwner.ownerId);
    }

    @Override
    public int hashCode(){
        return Objects.hashCode(ownerId);
    }
}
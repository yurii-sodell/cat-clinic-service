package be.kdg.pro3.catclinic.application.exceptions;

public class MedicationNotFoundException extends RuntimeException{
    public MedicationNotFoundException(){
        super("exceptions.medicationnotfound");
    }
}

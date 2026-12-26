package be.kdg.pro3.catclinic.application.exceptions;

public class OwnerNotFoundException extends RuntimeException{
    public OwnerNotFoundException(){
        super("exceptions.ownernotfound");
    }
}

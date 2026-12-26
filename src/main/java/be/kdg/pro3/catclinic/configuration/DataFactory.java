package be.kdg.pro3.catclinic.configuration;

import be.kdg.pro3.catclinic.domain.Cat;
import be.kdg.pro3.catclinic.domain.CatId;
import be.kdg.pro3.catclinic.domain.CatOwner;
import be.kdg.pro3.catclinic.domain.CatOwnerId;
import be.kdg.pro3.catclinic.domain.Gender;
import be.kdg.pro3.catclinic.domain.Medication;
import be.kdg.pro3.catclinic.domain.MedicationId;
import be.kdg.pro3.catclinic.domain.MedicationType;
import be.kdg.pro3.catclinic.domain.PreferredCommunicationLanguage;
import be.kdg.pro3.catclinic.domain.Vaccine;
import be.kdg.pro3.catclinic.presistence.CatOwnerRepository;
import be.kdg.pro3.catclinic.presistence.CatRepository;
import be.kdg.pro3.catclinic.presistence.MedicationRepository;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;


@Component
@ConditionalOnProperty(name = "db.autofill", havingValue = "true")
@Profile({"list", "jpa", "em"})
@Slf4j
public class DataFactory{
    private final CatOwnerRepository catOwnerRepository;
    private final MedicationRepository medicationRepository;
    private final CatRepository catRepository;

    public DataFactory(CatOwnerRepository catOwnerRepository, MedicationRepository medicationRepository, CatRepository catRepository){
        this.catRepository = catRepository;
        this.medicationRepository = medicationRepository;
        this.catOwnerRepository = catOwnerRepository;
        log.info("Data seeder is called");
    }

    private static void prescribe(Cat cat, Medication medication){
        cat.prescribe(medication);
    }

    private static void prescribe(Cat cat, Medication medication, int quantity){
        IntStream.range(0, quantity).forEach(i -> cat.prescribe(medication));
    }

    @PostConstruct
    public void seed() {

        CatOwnerId ownerId1 = CatOwnerId.random();
        CatOwnerId ownerId2 = CatOwnerId.random();
        CatOwnerId ownerId3 = CatOwnerId.random();
        CatOwnerId ownerId4 = CatOwnerId.random();

        CatOwner catOwner1 = new CatOwner(2, "Johnson", 85.5, "Emma", ownerId1,
                "+32 470 123 456", "id_johnson.jpg",
                PreferredCommunicationLanguage.EN, LocalDate.of(2019, 5, 12), false);

        CatOwner catOwner2 = new CatOwner(0, "Peeters", 62.0, "Lucas", ownerId2,
                "+32 486 234 567", "id_peeters.jpg",
                PreferredCommunicationLanguage.DE, LocalDate.of(2020, 8, 3), true);

        CatOwner catOwner3 = new CatOwner(1, "Martinez", 74.3, "Sofia", ownerId3,
                "+32 493 345 678", "id_martinez.jpg",
                PreferredCommunicationLanguage.NL, LocalDate.of(2021, 2, 27), false);

        CatOwner catOwner4 = new CatOwner(3, "De Smet", 110.8, "Noah", ownerId4,
                "+32 478 456 789", "id_desmet.jpg",
                PreferredCommunicationLanguage.FR, LocalDate.of(2018, 11, 9), false);

        // catOwner1
        Cat cat1 = new Cat("Whiskers", LocalDate.of(2020, 3, 14), Gender.FEMALE, CatId.random(),
                8.5, 3, false, "whiskers.jpg", ownerId1);
        Cat cat2 = new Cat("Simba", LocalDate.of(2019, 7, 22), Gender.MALE, CatId.random(),
                6.2, 7, true, "simba.jpg", ownerId1);
        Cat cat3 = new Cat("Tom", LocalDate.of(2021, 1, 5), Gender.FEMALE, CatId.random(),
                9.1, 1, false, "Tom.jpg", ownerId1);

        // catOwner2
        Cat cat4 = new Cat("AsteroidDestroyer", LocalDate.of(2018, 11, 30), Gender.MALE, CatId.random(),
                5.7, 12, false, "AsteroidDestroyer.jpg", ownerId2);
        Cat cat5 = new Cat("MrPaw", LocalDate.of(2022, 5, 18), Gender.MALE, CatId.random(),
                7.8, 2, true, "bella.jpg", ownerId2);

        // catOwner3
        Cat cat6 = new Cat("Luna", LocalDate.of(2025, 9, 2), Gender.FEMALE, CatId.random(),
                4.9, 4, false, "luna.jpg", ownerId3);
        Cat cat7 = new Cat("Oliver", LocalDate.of(2017, 2, 11), Gender.MALE, CatId.random(),
                7.3, 9, true, "oliver.jpg", ownerId3);
        Cat cat11 = new Cat("Shadow", LocalDate.of(2019, 4, 8), Gender.FEMALE, CatId.random(),
                8.9, 11, true, "shadow.jpg", ownerId3);

        // catOwner4
        Cat cat8 = new Cat("Milo", LocalDate.of(2023, 6, 27), Gender.MALE, CatId.random(),
                3.4, 0, false, "milo.jpg", ownerId4);
        Cat cat9 = new Cat("Nala", LocalDate.of(2020, 12, 19), Gender.FEMALE, CatId.random(),
                6.8, 5, false, "nala.jpg", ownerId4);
        Cat cat10 = new Cat("Shadow", LocalDate.of(2016, 4, 8), Gender.MALE, CatId.random(),
                8.9, 11, true, "shadow.jpg", ownerId4);

        Medication amoxicillin =
                new Medication("Amoxicillin", BigDecimal.valueOf(2.50), MedicationId.random(),
                        4, LocalDate.of(2015, 6, 1), MedicationType.PILLS,
                        true, false, "amoxicillin.jpg");

        Medication frontlinePlus = new Medication("Frontline Plus", BigDecimal.valueOf(24.99), MedicationId.random(),
                8, LocalDate.of(2010, 3, 15), MedicationType.OINTMENT,
                false, false, "frontline.jpg");

        Medication metacam = new Medication("Metacam", BigDecimal.valueOf(18.75), MedicationId.random(),
                6, LocalDate.of(2018, 9, 10), MedicationType.SYRUP,
                true, false, "metacam.jpg");

        Medication revolution = new Medication("Revolution", BigDecimal.valueOf(32.00), MedicationId.random(),
                6, LocalDate.of(2012, 1, 20), MedicationType.INJECTION,
                true, false, "revolution.jpg");

        Medication vitaminCatTreats = new Medication("Vitamin Cat Treats", BigDecimal.valueOf(9.99), MedicationId.random(),
                0, LocalDate.of(2019, 4, 5), MedicationType.POWDER,
                false, true, "vitamintreats.jpg");

        Medication panacur = new Medication("Panacur", BigDecimal.valueOf(15.30), MedicationId.random(),
                5, LocalDate.of(2016, 8, 12), MedicationType.PILLS,
                true, false, "panacur.jpg");

        Medication convenia = new Medication("Convenia", BigDecimal.valueOf(45.00), MedicationId.random(),
                3, LocalDate.of(2013, 11, 2), MedicationType.INJECTION,
                true, false, "convenia.jpg");

        Medication hillsZD = new Medication("Hill's z/d Diet", BigDecimal.valueOf(21.40), MedicationId.random(),
                0, LocalDate.of(2020, 2, 17), MedicationType.POWDER,
                false, true, "hillszd.jpg");


        List<Medication> medications = new ArrayList<>(List.of(
                amoxicillin, frontlinePlus, metacam, revolution, vitaminCatTreats,
                panacur, convenia, hillsZD));
        //adding a lot of extra meds to test pagination
        medications.addAll(extraMedications());
        medicationRepository.saveMedications(medications);

        prescribe(cat1, vitaminCatTreats);
        prescribe(cat2, vitaminCatTreats);
        prescribe(cat3, metacam);
        prescribe(cat4, panacur, 5);
        prescribe(cat5, frontlinePlus);
        prescribe(cat6, amoxicillin);
        prescribe(cat7, convenia);
        prescribe(cat7, revolution);
        prescribe(cat8, hillsZD);
        prescribe(cat9, vitaminCatTreats);
        prescribe(cat10, metacam);
        prescribe(cat10, panacur);


        catOwner1.addCats(List.of(cat1, cat2, cat3));
        catOwner2.addCats(List.of(cat4, cat5));
        catOwner3.addCats(List.of(cat6, cat7, cat11));
        catOwner4.addCats(List.of(cat8, cat9, cat10));


        catOwnerRepository.saveOwners(List.of(catOwner1, catOwner2, catOwner3, catOwner4));

        catRepository.saveCats(List.of(
                cat1, cat2, cat3, cat4, cat5, cat6, cat7, cat8, cat9, cat10, cat11));
    }

    private static Medication medication(String name, String price, int number, LocalDate date,
                                         MedicationType type, boolean flag1, boolean flag2, String image) {
        return new Medication(name, new BigDecimal(price), MedicationId.random(),
                number, date, type, flag1, flag2, image);
    }

    private static Vaccine vaccine(String name, String price, int number, LocalDate date,
                                         MedicationType type, boolean flag1, boolean flag2, String image, int activationWindow,String description) {
        return new Vaccine(name, new BigDecimal(price), MedicationId.random(),
                number, date, type, flag1, flag2, image, activationWindow, description);
    }

    private static List<Medication> extraMedications() {
        return List.of(
                // VACCINES
                vaccine("AV-Purevax RCP", "38.50", 8, LocalDate.of(2009, 5, 18),
                        MedicationType.INJECTION, true, false, "purevaxrcp.jpg",
                        21, "Against cat flu and panleukopenia"),
                vaccine("AV-Nobivac Rabies", "29.90", 12, LocalDate.of(2004, 9, 7),
                        MedicationType.INJECTION, true, false, "nobivacrabies.jpg",
                        14, "Against rabies"),
                // PILLS
                medication("Clavamox", "12.40", 8, LocalDate.of(2001, 3, 12),
                        MedicationType.PILLS, true, false, "clavamox.jpg"),
                medication("Marbocyl", "19.90", 16, LocalDate.of(2005, 6, 20),
                        MedicationType.PILLS, true, false, "marbocyl.jpg"),
                medication("Doxycycline", "11.20", 12, LocalDate.of(2008, 2, 4),
                        MedicationType.PILLS, true, false, "doxycycline.jpg"),
                medication("Metronidazole", "8.60", 8, LocalDate.of(2007, 10, 15),
                        MedicationType.PILLS, true, false, "metronidazole.jpg"),
                medication("Prednisolone", "7.90", 12, LocalDate.of(2003, 5, 27),
                        MedicationType.PILLS, true, false, "prednisolone.jpg"),
                medication("Cerenia", "27.50", 16, LocalDate.of(2011, 9, 8),
                        MedicationType.PILLS, true, false, "cerenia.jpg"),
                medication("Gabapentin", "14.30", 12, LocalDate.of(2014, 1, 22),
                        MedicationType.PILLS, true, false, "gabapentin.jpg"),
                medication("Amlodipine", "13.80", 24, LocalDate.of(2012, 7, 30),
                        MedicationType.PILLS, true, false, "amlodipine.jpg"),
                medication("Felimazole", "23.60", 24, LocalDate.of(2009, 4, 16),
                        MedicationType.PILLS, true, false, "felimazole.jpg"),
                medication("Fortekor", "29.10", 24, LocalDate.of(2006, 11, 3),
                        MedicationType.PILLS, true, false, "fortekor.jpg"),
                medication("Mirtazapine", "16.70", 12, LocalDate.of(2015, 3, 19),
                        MedicationType.PILLS, true, false, "mirtazapine.jpg"),
                medication("Milbemax", "10.50", 6, LocalDate.of(2004, 8, 11),
                        MedicationType.PILLS, true, false, "milbemax.jpg"),
                medication("Drontal", "9.40", 6, LocalDate.of(2002, 12, 5),
                        MedicationType.PILLS, true, false, "drontal.jpg"),
                medication("Onsior", "21.80", 16, LocalDate.of(2013, 6, 14),
                        MedicationType.PILLS, true, false, "onsior.jpg"),
                // SYRUP
                medication("Veraflox", "26.40", 6, LocalDate.of(2012, 4, 23),
                        MedicationType.SYRUP, true, false, "veraflox.jpg"),
                medication("Clindamycin Drops", "15.60", 8, LocalDate.of(2006, 1, 18),
                        MedicationType.SYRUP, true, false, "clindamycindrops.jpg"),
                medication("Semintra", "34.90", 24, LocalDate.of(2013, 2, 7),
                        MedicationType.SYRUP, true, false, "semintra.jpg"),
                medication("Lactulose", "8.20", 8, LocalDate.of(2005, 9, 29),
                        MedicationType.SYRUP, true, false, "lactulose.jpg"),
                medication("Elura", "48.00", 24, LocalDate.of(2021, 5, 10),
                        MedicationType.SYRUP, true, false, "elura.jpg"),
                medication("Thiafeline", "31.50", 24, LocalDate.of(2016, 10, 21),
                        MedicationType.SYRUP, true, false, "thiafeline.jpg"),
                medication("Itrafungol", "42.30", 10, LocalDate.of(2009, 3, 2),
                        MedicationType.SYRUP, true, false, "itrafungol.jpg"),
                medication("Azithromycin", "17.90", 12, LocalDate.of(2010, 6, 25),
                        MedicationType.SYRUP, true, false, "azithromycin.jpg"),
                // INJECTION
                medication("Solensia", "65.00", 52, LocalDate.of(2021, 2, 15),
                        MedicationType.INJECTION, true, false, "solensia.jpg"),
                medication("Depo-Medrol", "22.40", 16, LocalDate.of(2002, 7, 9),
                        MedicationType.INJECTION, true, false, "depomedrol.jpg"),
                medication("Buprenorphine", "28.70", 12, LocalDate.of(2007, 4, 3),
                        MedicationType.INJECTION, true, false, "buprenorphine.jpg"),
                medication("Insulin Glargine", "54.20", 24, LocalDate.of(2015, 8, 17),
                        MedicationType.INJECTION, true, false, "insulinglargine.jpg"),
                medication("ProZinc", "58.90", 24, LocalDate.of(2013, 9, 12),
                        MedicationType.INJECTION, true, false, "prozinc.jpg"),
                medication("Darbepoetin", "72.50", 24, LocalDate.of(2017, 1, 26),
                        MedicationType.INJECTION, true, false, "darbepoetin.jpg"),
                medication("Adequan", "39.60", 16, LocalDate.of(2011, 5, 5),
                        MedicationType.INJECTION, true, false, "adequan.jpg"),
                medication("Cobalamin", "12.10", 8, LocalDate.of(2004, 2, 13),
                        MedicationType.INJECTION, true, false, "cobalamin.jpg"),
                medication("Dexamethasone", "10.80", 12, LocalDate.of(2003, 10, 28),
                        MedicationType.INJECTION, true, false, "dexamethasone.jpg"),
                medication("Butorphanol", "24.30", 8, LocalDate.of(2008, 12, 1),
                        MedicationType.INJECTION, true, false, "butorphanol.jpg"),
                // OINTMENT
                medication("Advocate", "17.60", 9, LocalDate.of(2007, 3, 21),
                        MedicationType.OINTMENT, false, false, "advocate.jpg"),
                medication("Bravecto Spot-on", "36.80", 9, LocalDate.of(2016, 5, 30),
                        MedicationType.OINTMENT, true, false, "bravectospoton.jpg"),
                medication("Stronghold Plus", "29.40", 8, LocalDate.of(2017, 7, 14),
                        MedicationType.OINTMENT, true, false, "strongholdplus.jpg"),
                medication("Broadline", "27.90", 8, LocalDate.of(2014, 4, 8),
                        MedicationType.OINTMENT, true, false, "broadline.jpg"),
                medication("Profender", "19.20", 8, LocalDate.of(2006, 9, 19),
                        MedicationType.OINTMENT, true, false, "profender.jpg"),
                medication("Isathal", "18.30", 8, LocalDate.of(2012, 11, 27),
                        MedicationType.OINTMENT, true, false, "isathal.jpg"),
                medication("Tobradex", "14.90", 12, LocalDate.of(2010, 1, 11),
                        MedicationType.OINTMENT, true, false, "tobradex.jpg"),
                medication("Surolan", "16.20", 12, LocalDate.of(2005, 4, 6),
                        MedicationType.OINTMENT, true, false, "surolan.jpg"),
                medication("Mirataz", "44.70", 30, LocalDate.of(2019, 8, 22),
                        MedicationType.OINTMENT, true, false, "mirataz.jpg"),
                medication("Terramycin Eye Ointment", "11.70", 4, LocalDate.of(2001, 6, 18),
                        MedicationType.OINTMENT, true, false, "terramycineyeointment.jpg"),
                // POWDER
                medication("FortiFlora", "23.50", 0, LocalDate.of(2008, 3, 31),
                        MedicationType.POWDER, false, true, "fortiflora.jpg"),
                medication("L-Lysine", "13.20", 0, LocalDate.of(2009, 9, 7),
                        MedicationType.POWDER, false, true, "llysine.jpg"),
                medication("Ipakitine", "25.80", 0, LocalDate.of(2011, 12, 2),
                        MedicationType.POWDER, false, true, "ipakitine.jpg"),
                medication("Cosequin", "28.60", 0, LocalDate.of(2007, 5, 24),
                        MedicationType.POWDER, false, true, "cosequin.jpg"),
                medication("Psyllium Husk", "7.50", 0, LocalDate.of(2014, 10, 13),
                        MedicationType.POWDER, false, true, "psylliumhusk.jpg"),
                medication("Taurine", "9.80", 0, LocalDate.of(2010, 8, 9),
                        MedicationType.POWDER, false, true, "taurine.jpg"),
                medication("Miralax", "12.90", 0, LocalDate.of(2016, 2, 29),
                        MedicationType.POWDER, false, true, "miralax.jpg"),
                medication("Royal Canin Renal", "32.40", 0, LocalDate.of(2018, 6, 4),
                        MedicationType.POWDER, false, true, "royalcaninrenal.jpg")
        );

    }

}
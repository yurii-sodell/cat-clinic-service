package be.kdg.pro3.catclinic.presentation.controllers;

import be.kdg.pro3.catclinic.application.MedicationService;
import be.kdg.pro3.catclinic.domain.Medication;
import be.kdg.pro3.catclinic.domain.MedicationId;
import be.kdg.pro3.catclinic.domain.MedicationType;
import be.kdg.pro3.catclinic.presentation.web.MedicationRegistrationForm;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/medications")
@Slf4j
public class MedicationController{
    private final MedicationService medicationService;
    private final MedicationService service;

    public MedicationController(MedicationService service, MedicationService medicationService){
        this.service = service;
        this.medicationService = medicationService;
    }

    @GetMapping
    public String showMedication(Model model,
                                 @PageableDefault(size = 9) Pageable pageable) {
        int size = pageable.getPageSize();
        int page = pageable.getPageNumber();
        log.info("Received request for medications page {} with size {}", page, size);

        List<Medication> medications = service.getAllMedicationsPaged(size,  page);
        int medicationsAmount = service.getTotalAmountOfMedication();
        int totalPages = medicationsAmount / size;
        log.debug("Medications total: {}, pages: {}", medicationsAmount, totalPages);

        model.addAttribute("medications", medications);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", totalPages);
        return "medications";
    }

    @GetMapping("/new")
    public String showMedicationForm(Model model){
        log.info("Created new medication form");
        model.addAttribute("medicationForm", new MedicationRegistrationForm());
        return "medication-adding-form";
    }

    @ModelAttribute("medicationTypes")
    public MedicationType[] medicationTypes(){
        return MedicationType.values();
    }

    @PostMapping("/new")
    public String addMedication(
            @Valid @ModelAttribute("medicationForm") MedicationRegistrationForm medicationForm,
            BindingResult bindingResult
    ){
        log.info("New medication request entered");

        if(bindingResult.hasErrors()){
            log.error("The data in medication form where corrupted");
            return "medication-adding-form";
        }

        service.registerNewMedication(
                medicationForm.getTitle(),
                medicationForm.getPrice(),
                medicationForm.getWeeksAfterBirthToStartMedication(),
                medicationForm.getMarketReleaseDate(),
                medicationForm.getMedicationType(),
                medicationForm.isPrescriptionNeeded(),
                medicationForm.isCanBeGiftedOnCatsBirthday(),
                medicationForm.getPhoto()
        );

        log.info("New medication is successfully registered");
        return "redirect:/medications";
    }

    @DeleteMapping("/{medicationId}")
    public String deleteMedication(
            @PathVariable("medicationId")MedicationId medicationId
            ){
        log.info("Received request to delete medication {}", medicationId);
        medicationService.deleteMedication(medicationId);
        return "redirect:/medications";
    }
}
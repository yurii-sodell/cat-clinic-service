package be.kdg.pro3.catclinic.presentation.controllers;

import be.kdg.pro3.catclinic.application.PrescriptionService;
import be.kdg.pro3.catclinic.application.exceptions.CatNotFoundException;
import be.kdg.pro3.catclinic.application.exceptions.MedicationNotFoundException;
import be.kdg.pro3.catclinic.domain.CatId;
import be.kdg.pro3.catclinic.presentation.web.PrescriptionCreationRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@Slf4j
@RequestMapping("/prescriptions")
public class PrescriptionController{
    private PrescriptionService service;

    public PrescriptionController(PrescriptionService service){
        this.service = service;
    }

     @GetMapping("/{id}")
    public String showActivePrescriptions(
             @PathVariable("id") CatId catId,
            Model model){

        log.info("Cat page is requested for {}", catId);

         try{
             model.addAttribute("prescriptionRequest",new PrescriptionCreationRequest());
             model.addAttribute("currentCat", catId);
             model.addAttribute("prescriptionForCurrentCat", service.getAllPrescriptionsFor(catId));
             model.addAttribute("allowedToPrescribe", service.getMedicationThatCanBePrescribedFor(catId));
         }catch (CatNotFoundException | MedicationNotFoundException e){
             log.error(e.getMessage());
         }

         log.info("Prescription page is returned");
         return "main/prescriptions";
    }

    @PostMapping("/{id}")
    public String prescribe(
            @PathVariable("id") CatId catId,
            @ModelAttribute("prescriptionRequest") PrescriptionCreationRequest req
    ){
        log.info("Prescribing medication {} for cat {}", req.getMedicationId(), catId);

        try{
            service.assignMedicationFor(catId, req.getMedicationId());
        }catch (MedicationNotFoundException | CatNotFoundException e){
            log.error(e.getMessage());
        }
        log.info("Prescription page is returned");
        return "redirect:/prescriptions/"+catId;
    }

}

package be.kdg.pro3.catclinic.presentation.controllers;

import be.kdg.pro3.catclinic.application.CatOwnerService;
import be.kdg.pro3.catclinic.application.CatService;
import be.kdg.pro3.catclinic.application.exceptions.OwnerNotFoundException;
import be.kdg.pro3.catclinic.domain.CatOwnerId;
import be.kdg.pro3.catclinic.domain.PreferredCommunicationLanguage;
import be.kdg.pro3.catclinic.presentation.web.CatOwnerRegistrationForm;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/owners")
@Slf4j
public class CatOwnerController{
    private final CatOwnerService ownerService;
    private final CatService catService;

    public CatOwnerController(CatOwnerService ownerService, CatService catService){
        this.ownerService = ownerService;
        this.catService = catService;
    }

    @GetMapping
    public String showOwners(Model model){
        log.info("Received request for all owners!");
        model.addAttribute("owners", ownerService.getAllOwners());
        log.info("All owners are returned!");
        return "owners";
    }

    @GetMapping("/{ownerId}")
    public String getOwnerPage(
            @PathVariable CatOwnerId ownerId,
            Model model){
        log.info("Received request to show certain owner page, id:  {}", ownerId.toString());
        try{
            model.addAttribute("ownerOnPage", ownerService.getCatOwnerById(ownerId));
            model.addAttribute("catsOfOwnerOnPage", catService.getCatsForOwner(ownerId));
            model.addAttribute("cats", catService.getCatsForOwner(ownerId));
        }catch (OwnerNotFoundException e) {
            log.error(e.getMessage());
            model.addAttribute("errorMessage", e.getMessage());
            return "/error";
        }
        log.info("Owner was found, returning its page");
        return "owner-page";
    }

    @GetMapping("/new")
    public String getOwnerAdding(Model model){
        log.info("Received request for owner registration form!");
        model.addAttribute("ownerRegistrationForm", new CatOwnerRegistrationForm());
        log.info("Owner registration form is returned!");
        return "cat-owner-registration-form";
    }

    @ModelAttribute("preferredCommunicationLanguages")
    public PreferredCommunicationLanguage[] preferredCommunicationLanguage(){
        return PreferredCommunicationLanguage.values();
    }

    @PostMapping("/new")
    public String addOwner(
            @Valid @ModelAttribute("ownerRegistrationForm") CatOwnerRegistrationForm form,
            BindingResult bindingResult
    ){
        log.info("Received request for new owner with following values: {}", form);
        if(bindingResult.hasErrors()){
            log.error("The data in owner form where corrupted");
            return "cat-owner-registration-form";
        }

        ownerService.registerNewOwner(
                form.getName(),
                form.getFamilyName(),
                form.getLivingSpaceSquareMeters(),
                form.getAmountOfKids(),
                form.getOwnerPersonsPhone(),
                form.getPhotoOfOwnersIdCard(),
                form.getPreferredCommunicationLanguage(),
                form.isSmokesAtHome());
        log.info("New owner is registered!");
        return "redirect:/owners";
    }

    @DeleteMapping("/{ownerId}")
    public String deleteOwner(@PathVariable("ownerId") CatOwnerId catOwnerId){
        log.info("Received request to delete owner {}", catOwnerId);
        ownerService.deleteCatOwnerById(catOwnerId);
        return "redirect:/owners";
    }

}
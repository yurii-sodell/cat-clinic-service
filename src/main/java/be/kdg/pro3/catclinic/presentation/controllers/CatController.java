package be.kdg.pro3.catclinic.presentation.controllers;

import be.kdg.pro3.catclinic.application.CatService;
import be.kdg.pro3.catclinic.application.exceptions.CatNotFoundException;
import be.kdg.pro3.catclinic.application.exceptions.OwnerNotFoundException;
import be.kdg.pro3.catclinic.domain.Cat;
import be.kdg.pro3.catclinic.domain.CatId;
import be.kdg.pro3.catclinic.domain.CatOwnerId;
import be.kdg.pro3.catclinic.domain.Gender;
import be.kdg.pro3.catclinic.presentation.web.CatEditForm;
import be.kdg.pro3.catclinic.presentation.web.CatRegistrationForm;
import be.kdg.pro3.catclinic.presentation.web.CatSearchRequest;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/cats")
@Slf4j
public class CatController{
    private CatService catService;

    public CatController(CatService catService){
        this.catService = catService;
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public String handleException(IllegalArgumentException e, Model model){
        log.error(e.getMessage());
        model.addAttribute("cats", List.of());
        return "main/cats";
    }

    @ModelAttribute("genders")
    public Gender[] getGenders(){
        return Gender.values();
    }

    @GetMapping
    public String getCats(
            @Valid @ModelAttribute("catSearchRequest") CatSearchRequest request,
            BindingResult bindingResult,
            Model model
    ){
        log.info("Requested cats with searchParameters");
        if(bindingResult.hasErrors()){
            log.error("some request fields were corrupted");
            return "main/cats";
        }
        log.debug("Params: {}", request);

        List<Cat> cats = catService.getCatBySearchRequest(
                request.getCatName(),
                request.getMinAge(),
                request.getMaxAge(),
                request.getMinWeight(),
                request.getMaxWeight()
        );

        log.debug("Found {} cats", cats.size());
        cats.forEach(cat -> log.debug("{}", cat));

        model.addAttribute("cats", cats);

        return "main/cats";
    }

    @GetMapping("/{catId}")
    public String editCat(
            @PathVariable CatId catId,
            Model model
    ){
        log.info("Get editing form page for ID: {}", catId);
        Cat cat;
        try{
            cat = catService.getCatById(catId);
        }catch (CatNotFoundException e) {
            log.error("Editing page: {}", e.getMessage());
            return "redirect:/error";
        }

        model.addAttribute("catEditForm",
                new CatEditForm(cat.getName(),
                        cat.getDateOfBirth(),
                        cat.getGender(),
                        cat.getWeightInKilos(),
                        cat.getPhoto())
        );
        model.addAttribute("catBeingEdited", catId);
        log.info("Form to update cat was created");
        return "main/sub/page-cat-with-edit";
    }

    @PostMapping("/{catId}")
    public String editCat(@PathVariable CatId catId,
                          @Valid @ModelAttribute("catEditForm") CatEditForm catEditForm,
                          BindingResult bindingResult,
                          Model model,
                          RedirectAttributes redirectAttributes){
        log.info("The edit form was posted for id: {}", catId);
        model.addAttribute("catBeingEdited", catId);

        if(bindingResult.hasErrors()){
            log.error("Cat editing form was corrupted");
            return "main/sub/page-cat-with-edit";
        }

        try{
            catService.updateCat(catId,
                    catEditForm.getKeptName(),
                    catEditForm.getKeptDateOfBirth(),
                    catEditForm.getKeptGender(),
                    catEditForm.getKeptWeightInKilos(),
                    catEditForm.getKeptPhoto());
            redirectAttributes.addFlashAttribute("successMessage", "Cat updated.");
            log.info("Cat successfully updated");
            return "redirect:/cats/" + catId;
        }catch (CatNotFoundException | IllegalArgumentException e) {
            log.error("Error occurred while editing cat: {}", e.getMessage());
            return "redirect:/error";
        }
    }

    @GetMapping("/new/{ownerId}")
    public String getCatRegistration(@PathVariable CatOwnerId ownerId, Model model){
        log.info("Received request for cat registration form for owner {}", ownerId);
        model.addAttribute("catRegistrationForm", new CatRegistrationForm());
        model.addAttribute("ownerId", ownerId);
        return "forms/registration-cat-form";
    }

    @PostMapping("/new/{ownerId}")
    public String addCat(@PathVariable CatOwnerId ownerId,
                         @Valid @ModelAttribute("catRegistrationForm") CatRegistrationForm form,
                         BindingResult bindingResult,
                         Model model){
        log.info("Received request for new cat for owner {}", ownerId);
        model.addAttribute("ownerId", ownerId);

        if(bindingResult.hasErrors()){
            log.error("Cat registration form was corrupted");
            return "forms/registration-cat-form";
        }

        try{
            catService.registerNewCat(ownerId,
                    form.getName(),
                    form.getDateOfBirth(),
                    form.getGender(),
                    form.getWeightInKilos(),
                    form.getPhoto());
        }catch (OwnerNotFoundException | IllegalArgumentException e) {
            log.error("Error occurred while registering cat: {}", e.getMessage());
            return "redirect:/error";
        }

        log.info("New cat is registered");
        return "redirect:/owners/" + ownerId.id();
    }

    @DeleteMapping("/{catId}")
    public String deleteCat(@PathVariable("catId") CatId catId){
        log.info("Received request to delete cat {}", catId);
        catService.deleteCatById(catId);
        return "redirect:/cats";
    }

}
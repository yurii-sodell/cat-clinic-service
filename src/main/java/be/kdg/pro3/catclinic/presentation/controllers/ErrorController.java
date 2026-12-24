package be.kdg.pro3.catclinic.presentation.controllers;


import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/error")
@Slf4j
public class ErrorController{
    @GetMapping
    public String showError(){
        log.info("Error page is returned");
        return "error";
    }
}

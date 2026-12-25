package be.kdg.pro3.catclinic.presentation.controllers;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/history")
@Slf4j
public class SessionHistoryPageController{
    private SessionHistory history;

    public SessionHistoryPageController(SessionHistory history){
        this.history = history;
    }

    @GetMapping
    public String getHistoryForCurrentSession(Model model){
        log.info("Received request for session history page");
        model.addAttribute("sessionHistory", history.getHistory());
        return "main/session-history";
    }
}

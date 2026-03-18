package es.gob.sage.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ConfigTestController {

    @Value("${sage.entorno:VALOR_POR_DEFECTO}")
    private String entorno;

    @Value("${sage.saludo:Sin saludo}")
    private String saludo;

    @GetMapping("/config-test")
    public String configTest(Model model) {
        model.addAttribute("entorno", entorno);
        model.addAttribute("saludo", saludo);
        return "config-test";
    }
}

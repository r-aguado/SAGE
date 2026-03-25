package es.gob.sage.controller;

import es.gob.sage.service.ExcelService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/wizard")
public class WizardController {

    @Autowired
    private ExcelService excelService;

    @Value("${sage.uploads.path}")
    private String uploadsPath;

    // ─── PASO 1: Subir Excel ───────────────────────────────────────────────
    @GetMapping("/paso1")
    public String paso1(@RequestParam(value = "error", required = false) String error, Model model) {
        if (error != null) model.addAttribute("error", "Error al subir el fichero.");
        return "wizard/paso1-excel";
    }

    @PostMapping("/paso1")
    public String paso1Post(@RequestParam("file") MultipartFile file,
                            HttpSession session,
                            RedirectAttributes redirectAttributes) {
        if (file.isEmpty()) {
            redirectAttributes.addAttribute("error", "true");
            return "redirect:/wizard/paso1";
        }
        try {
            File dir = new File(uploadsPath);
            if (!dir.exists()) dir.mkdirs();
            Path destino = Paths.get(uploadsPath, file.getOriginalFilename());
            Files.write(destino, file.getBytes());
            session.setAttribute("excelPath", destino.toString());
            session.setAttribute("excelNombre", file.getOriginalFilename());
            session.removeAttribute("tablasSeleccionadas");
            session.removeAttribute("modelosOk");
            session.removeAttribute("permisosOk");
            session.removeAttribute("viasOk");
            session.removeAttribute("autorizacionesOk");
            return "redirect:/wizard/paso2";
        } catch (IOException e) {
            redirectAttributes.addAttribute("error", "true");
            return "redirect:/wizard/paso1";
        }
    }

    // ─── PASO 2: Seleccionar tablas ───────────────────────────────────────
    @GetMapping("/paso2")
    public String paso2(HttpSession session, Model model) {
        if (session.getAttribute("excelPath") == null) return "redirect:/wizard/paso1";
        model.addAttribute("excelNombre", session.getAttribute("excelNombre"));
        return "wizard/paso2-seleccion";
    }

    @PostMapping("/paso2")
    public String paso2Post(@RequestParam(value = "tablas", required = false) List<String> tablas,
                            HttpSession session,
                            RedirectAttributes redirectAttributes) {
        if (tablas == null || tablas.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Debes seleccionar al menos una tabla.");
            return "redirect:/wizard/paso2";
        }
        session.setAttribute("tablasSeleccionadas", tablas);
        return "redirect:/wizard/" + siguientePaso(tablas, null);
    }

    // ─── PASO 3: Cargar Modelos ────────────────────────────────────────────
    @GetMapping("/paso3")
    public String paso3(HttpSession session, Model model) {
        if (session.getAttribute("excelPath") == null) return "redirect:/wizard/paso1";
        if (!tablaSeleccionada(session, "modelos")) return "redirect:/wizard/paso4";
        model.addAttribute("excelNombre", session.getAttribute("excelNombre"));
        model.addAttribute("tablas", session.getAttribute("tablasSeleccionadas"));
        return "wizard/paso3-modelos";
    }

    @PostMapping("/paso3")	
    public String paso3Post(HttpSession session, RedirectAttributes redirectAttributes) {
        String excelPath = (String) session.getAttribute("excelPath");
        try {
            int registros = excelService.cargarModelos(excelPath);
            session.setAttribute("modelosOk", registros);
            List<String> tablas = getTablas(session);
            return "redirect:/wizard/" + siguientePaso(tablas, "modelos");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/wizard/paso3";
        }
    }

    // ─── PASO 4: Cargar Permisos ───────────────────────────────────────────
    @GetMapping("/paso4")
    public String paso4(HttpSession session, Model model) {
        if (session.getAttribute("excelPath") == null) return "redirect:/wizard/paso1";
        if (!tablaSeleccionada(session, "permisos")) return "redirect:/wizard/paso5";
        model.addAttribute("excelNombre", session.getAttribute("excelNombre"));
        model.addAttribute("tablas", session.getAttribute("tablasSeleccionadas"));
        model.addAttribute("modelosOk", session.getAttribute("modelosOk"));
        return "wizard/paso4-permisos";
    }

    @PostMapping("/paso4")
    public String paso4Post(HttpSession session, RedirectAttributes redirectAttributes) {
        String excelPath = (String) session.getAttribute("excelPath");
        try {
            int registros = excelService.cargarPermisos(excelPath);
            session.setAttribute("permisosOk", registros);
            List<String> tablas = getTablas(session);
            return "redirect:/wizard/" + siguientePaso(tablas, "permisos");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/wizard/paso4";
        }
    }

    // ─── PASO 5: Cargar Vías de Acceso ────────────────────────────────────
    @GetMapping("/paso5")
    public String paso5(HttpSession session, Model model) {
        if (session.getAttribute("excelPath") == null) return "redirect:/wizard/paso1";
        if (!tablaSeleccionada(session, "vias")) return "redirect:/wizard/paso6";
        model.addAttribute("excelNombre", session.getAttribute("excelNombre"));
        model.addAttribute("tablas", session.getAttribute("tablasSeleccionadas"));
        model.addAttribute("permisosOk", session.getAttribute("permisosOk"));
        return "wizard/paso5-vias";
    }

    @PostMapping("/paso5")
    public String paso5Post(HttpSession session, RedirectAttributes redirectAttributes) {
        String excelPath = (String) session.getAttribute("excelPath");
        try {
            int registros = excelService.cargarViasAcceso(excelPath);
            session.setAttribute("viasOk", registros);
            List<String> tablas = getTablas(session);
            return "redirect:/wizard/" + siguientePaso(tablas, "vias");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/wizard/paso5";
        }
    }
    
    // ─── PASO 6: Cargar Autorizaciones ────────────────────────────────────
    @GetMapping("/paso6")
    public String paso6(HttpSession session, Model model) {
        if (session.getAttribute("excelPath") == null) return "redirect:/wizard/paso1";
        if (!tablaSeleccionada(session, "autorizaciones")) return "redirect:/wizard/fin";
        model.addAttribute("excelNombre", session.getAttribute("excelNombre"));
        model.addAttribute("tablas", session.getAttribute("tablasSeleccionadas"));
        model.addAttribute("viasOk", session.getAttribute("viasOk"));
        return "wizard/paso6-autorizaciones";
    }

    @PostMapping("/paso6")
    public String paso6Post(HttpSession session, RedirectAttributes redirectAttributes) {
        String excelPath = (String) session.getAttribute("excelPath");
        try {
            int registros = excelService.cargarAutorizaciones(excelPath);
            session.setAttribute("autorizacionesOk", registros);
            session.removeAttribute("excelPath");
            session.removeAttribute("excelNombre");
            return "redirect:/wizard/fin";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/wizard/paso6";
        }
    }

    // ─── FIN ──────────────────────────────────────────────────────────────
    @GetMapping("/fin")
    public String fin(HttpSession session, Model model) {
        model.addAttribute("modelosOk", session.getAttribute("modelosOk"));
        model.addAttribute("permisosOk", session.getAttribute("permisosOk"));
        model.addAttribute("viasOk", session.getAttribute("viasOk"));
        model.addAttribute("autorizacionesOk", session.getAttribute("autorizacionesOk"));
        model.addAttribute("tablas", session.getAttribute("tablasSeleccionadas"));
        return "wizard/fin";
    }

    // ─── UTILIDADES ───────────────────────────────────────────────────────

    @SuppressWarnings("unchecked")
    private List<String> getTablas(HttpSession session) {
        return (List<String>) session.getAttribute("tablasSeleccionadas");
    }

    private boolean tablaSeleccionada(HttpSession session, String tabla) {
        List<String> tablas = getTablas(session);
        return tablas != null && tablas.contains(tabla);
    }

    private String siguientePaso(List<String> tablas, String actual) {
        // Orden fijo de las tablas
        List<String> orden = new ArrayList<>();
        orden.add("modelos");
        orden.add("permisos");
        orden.add("vias");
        orden.add("autorizaciones");

        // Mapa tabla → ruta
        List<String> rutas = new ArrayList<>();
        rutas.add("paso3");
        rutas.add("paso4");	
        rutas.add("paso5");
        rutas.add("paso6");

        boolean encontrado = (actual == null);
        for (int i = 0; i < orden.size(); i++) {
            String tabla = orden.get(i);
            if (!encontrado) {
                if (tabla.equals(actual)) encontrado = true;
                continue;
            }
            if (tablas.contains(tabla)) return rutas.get(i);
        }
        return "fin";
    }
}
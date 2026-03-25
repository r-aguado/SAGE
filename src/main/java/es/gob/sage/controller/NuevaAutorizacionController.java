package es.gob.sage.controller;

import es.gob.sage.model.*;
import es.gob.sage.repository.*;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/nueva-autorizacion")
public class NuevaAutorizacionController {

    @Autowired private ModeloRepository modeloRepository;
    @Autowired private PermisoRepository permisoRepository;
    @Autowired private ViaAccesoRepository viaAccesoRepository;
    @Autowired private AutorizacionRepository autorizacionRepository;

    // ─── PASO 1: Modelo ───────────────────────────────────────────────────
    @GetMapping("/paso1")
    public String paso1(HttpSession session, Model model) {
        List<Modelo> modelos = modeloRepository.findAll();
        model.addAttribute("modelos", modelos);
        model.addAttribute("modeloSeleccionado", session.getAttribute("na_idModelo"));
        return "nueva-autorizacion/paso1-modelo";
    }

    @PostMapping("/paso1")
    public String paso1Post(@RequestParam(value = "accion") String accion,
                            @RequestParam(value = "idModelo", required = false) String idModelo,
                            @RequestParam(value = "nuevoId", required = false) String nuevoId,
                            @RequestParam(value = "nuevoNombre", required = false) String nuevoNombre,
                            HttpSession session,
                            RedirectAttributes redirectAttributes) {
        if ("crear".equals(accion)) {
            if (nuevoId == null || nuevoId.isBlank() || nuevoNombre == null || nuevoNombre.isBlank()) {
                redirectAttributes.addFlashAttribute("error", "El ID y la descripción son obligatorios.");
                return "redirect:/nueva-autorizacion/paso1";
            }
            if (modeloRepository.existsById(nuevoId.toUpperCase())) {
                redirectAttributes.addFlashAttribute("error", "Ya existe un modelo con ese ID.");
                return "redirect:/nueva-autorizacion/paso1";
            }
            Modelo m = new Modelo();
            m.setId(nuevoId.toUpperCase());
            m.setDesModelo(nuevoNombre);
            modeloRepository.save(m);
            session.setAttribute("na_idModelo", m.getId());
        } else {
            if (idModelo == null || idModelo.isBlank()) {
                redirectAttributes.addFlashAttribute("error", "Debes seleccionar un modelo.");
                return "redirect:/nueva-autorizacion/paso1";
            }
            session.setAttribute("na_idModelo", idModelo);
        }
        return "redirect:/nueva-autorizacion/paso2";
    }

    // ─── PASO 2: Permiso ──────────────────────────────────────────────────
    @GetMapping("/paso2")
    public String paso2(HttpSession session, Model model) {
        if (session.getAttribute("na_idModelo") == null) return "redirect:/nueva-autorizacion/paso1";
        List<Permiso> permisos = permisoRepository.findAll();
        model.addAttribute("permisos", permisos);
        model.addAttribute("permisoSeleccionado", session.getAttribute("na_idPermiso"));
        model.addAttribute("idModelo", session.getAttribute("na_idModelo"));
        return "nueva-autorizacion/paso2-permiso";
    }

    @PostMapping("/paso2")
    public String paso2Post(@RequestParam(value = "accion") String accion,
                            @RequestParam(value = "idPermiso", required = false) String idPermiso,
                            @RequestParam(value = "nuevoId", required = false) String nuevoId,
                            @RequestParam(value = "nuevoNombre", required = false) String nuevoNombre,
                            @RequestParam(value = "lucrativo", required = false, defaultValue = "N") String lucrativo,
                            @RequestParam(value = "residencia", required = false, defaultValue = "N") String residencia,
                            @RequestParam(value = "viaDefecto", required = false) String viaDefecto,
                            @RequestParam(value = "reglamento", required = false) String reglamento,
                            HttpSession session,
                            RedirectAttributes redirectAttributes) {
        if (session.getAttribute("na_idModelo") == null) return "redirect:/nueva-autorizacion/paso1";

        if ("crear".equals(accion)) {
            if (nuevoId == null || nuevoId.isBlank() || nuevoNombre == null || nuevoNombre.isBlank()) {
                redirectAttributes.addFlashAttribute("error", "El ID y la descripción son obligatorios.");
                return "redirect:/nueva-autorizacion/paso2";
            }
            if (permisoRepository.existsById(nuevoId.toUpperCase())) {
                redirectAttributes.addFlashAttribute("error", "Ya existe un permiso con ese ID.");
                return "redirect:/nueva-autorizacion/paso2";
            }
            Permiso p = new Permiso();
            p.setId(nuevoId.toUpperCase());
            p.setDesPermiso(nuevoNombre);
            p.setLucrativo(lucrativo);
            p.setResidencia(residencia);
            p.setViaDefecto(viaDefecto);
            p.setReglamento(reglamento);
            permisoRepository.save(p);
            session.setAttribute("na_idPermiso", p.getId());
        } else {
            if (idPermiso == null || idPermiso.isBlank()) {
                redirectAttributes.addFlashAttribute("error", "Debes seleccionar un permiso.");
                return "redirect:/nueva-autorizacion/paso2";
            }
            session.setAttribute("na_idPermiso", idPermiso);
        }
        return "redirect:/nueva-autorizacion/paso3";
    }

    // ─── PASO 3: Vía de Acceso ────────────────────────────────────────────
    @GetMapping("/paso3")
    public String paso3(HttpSession session, Model model) {
        if (session.getAttribute("na_idModelo") == null) return "redirect:/nueva-autorizacion/paso1";
        if (session.getAttribute("na_idPermiso") == null) return "redirect:/nueva-autorizacion/paso2";
        List<ViaAcceso> vias = viaAccesoRepository.findAll();
        model.addAttribute("vias", vias);
        model.addAttribute("viaSeleccionada", session.getAttribute("na_idVia"));
        model.addAttribute("idModelo", session.getAttribute("na_idModelo"));
        model.addAttribute("idPermiso", session.getAttribute("na_idPermiso"));
        return "nueva-autorizacion/paso3-via";
    }

    @PostMapping("/paso3")
    public String paso3Post(@RequestParam(value = "accion") String accion,
                            @RequestParam(value = "idVia", required = false) String idVia,
                            @RequestParam(value = "nuevoId", required = false) String nuevoId,
                            @RequestParam(value = "nuevaDes", required = false) String nuevaDes,
                            HttpSession session,
                            RedirectAttributes redirectAttributes) {
        if (session.getAttribute("na_idModelo") == null) return "redirect:/nueva-autorizacion/paso1";
        if (session.getAttribute("na_idPermiso") == null) return "redirect:/nueva-autorizacion/paso2";

        if ("crear".equals(accion)) {
            if (nuevoId == null || nuevoId.isBlank()) {
                redirectAttributes.addFlashAttribute("error", "El ID es obligatorio.");
                return "redirect:/nueva-autorizacion/paso3";
            }
            if (viaAccesoRepository.existsById(nuevoId.toUpperCase())) {
                redirectAttributes.addFlashAttribute("error", "Ya existe una vía con ese ID.");
                return "redirect:/nueva-autorizacion/paso3";
            }
            ViaAcceso v = new ViaAcceso();
            v.setId(nuevoId.toUpperCase());
            v.setDesViaAcceso(nuevaDes);
            viaAccesoRepository.save(v);
            session.setAttribute("na_idVia", v.getId());
        } else {
            if (idVia == null || idVia.isBlank()) {
                redirectAttributes.addFlashAttribute("error", "Debes seleccionar una vía de acceso.");
                return "redirect:/nueva-autorizacion/paso3";
            }
            session.setAttribute("na_idVia", idVia);
        }
        return "redirect:/nueva-autorizacion/paso4";
    }

    // ─── PASO 4: Datos Autorización ───────────────────────────────────────
    @GetMapping("/paso4")
    public String paso4(HttpSession session, Model model) {
        if (session.getAttribute("na_idModelo") == null) return "redirect:/nueva-autorizacion/paso1";
        if (session.getAttribute("na_idPermiso") == null) return "redirect:/nueva-autorizacion/paso2";
        if (session.getAttribute("na_idVia") == null) return "redirect:/nueva-autorizacion/paso3";
        model.addAttribute("idModelo", session.getAttribute("na_idModelo"));
        model.addAttribute("idPermiso", session.getAttribute("na_idPermiso"));
        model.addAttribute("idVia", session.getAttribute("na_idVia"));
        // Recuperar datos previos si vuelve atrás
        model.addAttribute("na_codMeyss", session.getAttribute("na_codMeyss"));
        model.addAttribute("na_numPlazo", session.getAttribute("na_numPlazo"));
        model.addAttribute("na_tipoPlazo", session.getAttribute("na_tipoPlazo"));
        model.addAttribute("na_silencio", session.getAttribute("na_silencio"));
        model.addAttribute("na_tasa052", session.getAttribute("na_tasa052"));
        model.addAttribute("na_tasa062", session.getAttribute("na_tasa062"));
        model.addAttribute("na_dosVecesSmi", session.getAttribute("na_dosVecesSmi"));
        model.addAttribute("na_autorizaTrabajar", session.getAttribute("na_autorizaTrabajar"));
        model.addAttribute("na_duracion", session.getAttribute("na_duracion"));
        return "nueva-autorizacion/paso4-datos";
    }

    @PostMapping("/paso4")
    public String paso4Post(@RequestParam("codMeyss") String codMeyss,
                            @RequestParam(value = "numPlazo", required = false) Integer numPlazo,
                            @RequestParam(value = "tipoPlazo", required = false) String tipoPlazo,
                            @RequestParam(value = "silencio", required = false) String silencio,
                            @RequestParam(value = "tasa052", required = false) String tasa052,
                            @RequestParam(value = "tasa062", required = false) String tasa062,
                            @RequestParam(value = "dosVecesSmi", defaultValue = "N") String dosVecesSmi,
                            @RequestParam(value = "autorizaTrabajar", defaultValue = "N") String autorizaTrabajar,
                            @RequestParam(value = "duracion", required = false) String duracion,
                            HttpSession session,
                            RedirectAttributes redirectAttributes) {
        if (codMeyss == null || codMeyss.isBlank()) {
            redirectAttributes.addFlashAttribute("error", "El código MEYSS es obligatorio.");
            return "redirect:/nueva-autorizacion/paso4";
        }
        if (autorizacionRepository.existsById(codMeyss.toUpperCase())) {
            redirectAttributes.addFlashAttribute("error", "Ya existe una autorización con ese código MEYSS.");
            return "redirect:/nueva-autorizacion/paso4";
        }
        // Guardar en sesión para el resumen y para si vuelve atrás
        session.setAttribute("na_codMeyss", codMeyss.toUpperCase());
        session.setAttribute("na_numPlazo", numPlazo);
        session.setAttribute("na_tipoPlazo", tipoPlazo);
        session.setAttribute("na_silencio", silencio);
        session.setAttribute("na_tasa052", tasa052);
        session.setAttribute("na_tasa062", tasa062);
        session.setAttribute("na_dosVecesSmi", dosVecesSmi);
        session.setAttribute("na_autorizaTrabajar", autorizaTrabajar);
        session.setAttribute("na_duracion", duracion);
        return "redirect:/nueva-autorizacion/paso5";
    }

    // ─── PASO 5: Resumen y confirmación ───────────────────────────────────
    @GetMapping("/paso5")
    public String paso5(HttpSession session, Model model) {
        if (session.getAttribute("na_codMeyss") == null) return "redirect:/nueva-autorizacion/paso4";
        // Cargar descripciones para el resumen
        String idModelo = (String) session.getAttribute("na_idModelo");
        String idPermiso = (String) session.getAttribute("na_idPermiso");
        String idVia = (String) session.getAttribute("na_idVia");
        model.addAttribute("idModelo", idModelo);
        model.addAttribute("idPermiso", idPermiso);
        model.addAttribute("idVia", idVia);
        model.addAttribute("desModelo", modeloRepository.findById(idModelo).map(Modelo::getDesModelo).orElse(""));
        model.addAttribute("desPermiso", permisoRepository.findById(idPermiso).map(Permiso::getDesPermiso).orElse(""));
        model.addAttribute("desVia", viaAccesoRepository.findById(idVia).map(ViaAcceso::getDesViaAcceso).orElse(""));
        model.addAttribute("codMeyss", session.getAttribute("na_codMeyss"));
        model.addAttribute("numPlazo", session.getAttribute("na_numPlazo"));
        model.addAttribute("tipoPlazo", session.getAttribute("na_tipoPlazo"));
        model.addAttribute("silencio", session.getAttribute("na_silencio"));
        model.addAttribute("tasa052", session.getAttribute("na_tasa052"));
        model.addAttribute("tasa062", session.getAttribute("na_tasa062"));
        model.addAttribute("dosVecesSmi", session.getAttribute("na_dosVecesSmi"));
        model.addAttribute("autorizaTrabajar", session.getAttribute("na_autorizaTrabajar"));
        model.addAttribute("duracion", session.getAttribute("na_duracion"));
        return "nueva-autorizacion/paso5-resumen";
    }

    @PostMapping("/paso5")
    public String paso5Post(HttpSession session, RedirectAttributes redirectAttributes) {
        try {
            Autorizacion a = new Autorizacion();
            a.setCodMeyss((String) session.getAttribute("na_codMeyss"));
            a.setIdModelo((String) session.getAttribute("na_idModelo"));
            a.setIdPermiso((String) session.getAttribute("na_idPermiso"));
            a.setIdVia((String) session.getAttribute("na_idVia"));
            a.setNumPlazo((Integer) session.getAttribute("na_numPlazo"));
            a.setTipoPlazo((String) session.getAttribute("na_tipoPlazo"));
            a.setSilencio((String) session.getAttribute("na_silencio"));
            a.setEpigrafeTasa052((String) session.getAttribute("na_tasa052"));
            a.setEpigrafeTasa062((String) session.getAttribute("na_tasa062"));
            a.setDosVecesSmi((String) session.getAttribute("na_dosVecesSmi"));
            a.setAutorizaTrabajar((String) session.getAttribute("na_autorizaTrabajar"));
            a.setDuracion((String) session.getAttribute("na_duracion"));
            autorizacionRepository.save(a);
            // Limpiar sesión
            limpiarSesion(session);
            redirectAttributes.addFlashAttribute("exito", "Autorización creada correctamente.");
            return "redirect:/nueva-autorizacion/fin";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al guardar: " + e.getMessage());
            return "redirect:/nueva-autorizacion/paso5";
        }
    }

    // ─── FIN ──────────────────────────────────────────────────────────────
    @GetMapping("/fin")
    public String fin() {
        return "nueva-autorizacion/fin";
    }

    // ─── UTILIDADES ───────────────────────────────────────────────────────
    private void limpiarSesion(HttpSession session) {
        session.removeAttribute("na_idModelo");
        session.removeAttribute("na_idPermiso");
        session.removeAttribute("na_idVia");
        session.removeAttribute("na_codMeyss");
        session.removeAttribute("na_numPlazo");
        session.removeAttribute("na_tipoPlazo");
        session.removeAttribute("na_silencio");
        session.removeAttribute("na_tasa052");
        session.removeAttribute("na_tasa062");
        session.removeAttribute("na_dosVecesSmi");
        session.removeAttribute("na_autorizaTrabajar");
        session.removeAttribute("na_duracion");
    }
}
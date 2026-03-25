package es.gob.sage.controller;

import es.gob.sage.model.*;
import es.gob.sage.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/mantenimiento")
public class MantenimientoController {

    @Autowired private ModeloRepository modeloRepository;
    @Autowired private PermisoRepository permisoRepository;
    @Autowired private ViaAccesoRepository viaAccesoRepository;
    @Autowired private AutorizacionRepository autorizacionRepository;

    // ─── PÁGINA PRINCIPAL ─────────────────────────────────────────────────
    @GetMapping
    public String index(
            @RequestParam(value = "tab", defaultValue = "modelos") String tab,
            @RequestParam(value = "q", required = false) String q,
            Model model) {

        model.addAttribute("tab", tab);
        model.addAttribute("q", q);

        switch (tab) {
            case "permisos"        -> model.addAttribute("permisos", buscarPermisos(q));
            case "vias"            -> model.addAttribute("vias", buscarVias(q));
            case "autorizaciones"  -> model.addAttribute("autorizaciones", buscarAutorizaciones(q));
            default                -> model.addAttribute("modelos", buscarModelos(q));
        }

        return "mantenimiento/index";
    }

    // ─── MODELOS ──────────────────────────────────────────────────────────
    @PostMapping("/modelos/editar")
    public String editarModelo(@RequestParam String id,
                               @RequestParam String desModelo,
                               @RequestParam(value = "q", required = false) String q,
                               RedirectAttributes redirectAttributes) {
        try {
            Modelo m = modeloRepository.findById(id)
                    .orElseThrow(() -> new Exception("Modelo no encontrado"));
            m.setDesModelo(desModelo);
            modeloRepository.save(m);
            redirectAttributes.addFlashAttribute("exito", "Modelo actualizado correctamente.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al actualizar: " + e.getMessage());
        }
        return "redirect:/mantenimiento?tab=modelos" + (q != null ? "&q=" + q : "");
    }

    @PostMapping("/modelos/borrar")
    public String borrarModelo(@RequestParam String id,
                               @RequestParam(value = "q", required = false) String q,
                               RedirectAttributes redirectAttributes) {
        try {
            modeloRepository.deleteById(id);
            redirectAttributes.addFlashAttribute("exito", "Modelo eliminado correctamente.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al eliminar: " + e.getMessage());
        }
        return "redirect:/mantenimiento?tab=modelos" + (q != null ? "&q=" + q : "");
    }

    // ─── PERMISOS ─────────────────────────────────────────────────────────
    @PostMapping("/permisos/editar")
    public String editarPermiso(@RequestParam String id,
                                @RequestParam String desPermiso,
                                @RequestParam(value = "lucrativo", defaultValue = "N") String lucrativo,
                                @RequestParam(value = "residencia", defaultValue = "N") String residencia,
                                @RequestParam(value = "viaDefecto", required = false) String viaDefecto,
                                @RequestParam(value = "reglamento", required = false) String reglamento,
                                @RequestParam(value = "q", required = false) String q,
                                RedirectAttributes redirectAttributes) {
        try {
            Permiso p = permisoRepository.findById(id)
                    .orElseThrow(() -> new Exception("Permiso no encontrado"));
            p.setDesPermiso(desPermiso);
            p.setLucrativo(lucrativo);
            p.setResidencia(residencia);
            p.setViaDefecto(viaDefecto);
            p.setReglamento(reglamento);
            permisoRepository.save(p);
            redirectAttributes.addFlashAttribute("exito", "Permiso actualizado correctamente.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al actualizar: " + e.getMessage());
        }
        return "redirect:/mantenimiento?tab=permisos" + (q != null ? "&q=" + q : "");
    }

    @PostMapping("/permisos/borrar")
    public String borrarPermiso(@RequestParam String id,
                                @RequestParam(value = "q", required = false) String q,
                                RedirectAttributes redirectAttributes) {
        try {
            permisoRepository.deleteById(id);
            redirectAttributes.addFlashAttribute("exito", "Permiso eliminado correctamente.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al eliminar: " + e.getMessage());
        }
        return "redirect:/mantenimiento?tab=permisos" + (q != null ? "&q=" + q : "");
    }

    // ─── VÍAS DE ACCESO ───────────────────────────────────────────────────
    @PostMapping("/vias/editar")
    public String editarVia(@RequestParam String id,
                            @RequestParam(value = "desViaAcceso", required = false) String desViaAcceso,
                            @RequestParam(value = "q", required = false) String q,
                            RedirectAttributes redirectAttributes) {
        try {
            ViaAcceso v = viaAccesoRepository.findById(id)
                    .orElseThrow(() -> new Exception("Vía no encontrada"));
            v.setDesViaAcceso(desViaAcceso);
            viaAccesoRepository.save(v);
            redirectAttributes.addFlashAttribute("exito", "Vía de acceso actualizada correctamente.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al actualizar: " + e.getMessage());
        }
        return "redirect:/mantenimiento?tab=vias" + (q != null ? "&q=" + q : "");
    }

    @PostMapping("/vias/borrar")
    public String borrarVia(@RequestParam String id,
                            @RequestParam(value = "q", required = false) String q,
                            RedirectAttributes redirectAttributes) {
        try {
            viaAccesoRepository.deleteById(id);
            redirectAttributes.addFlashAttribute("exito", "Vía de acceso eliminada correctamente.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al eliminar: " + e.getMessage());
        }
        return "redirect:/mantenimiento?tab=vias" + (q != null ? "&q=" + q : "");
    }

    // ─── AUTORIZACIONES ───────────────────────────────────────────────────
    @PostMapping("/autorizaciones/editar")
    public String editarAutorizacion(@RequestParam String codMeyss,
                                     @RequestParam(value = "idPermiso", required = false) String idPermiso,
                                     @RequestParam(value = "idVia", required = false) String idVia,
                                     @RequestParam(value = "idModelo", required = false) String idModelo,
                                     @RequestParam(value = "numPlazo", required = false) Integer numPlazo,
                                     @RequestParam(value = "tipoPlazo", required = false) String tipoPlazo,
                                     @RequestParam(value = "silencio", required = false) String silencio,
                                     @RequestParam(value = "epigrafeTasa052", required = false) String epigrafeTasa052,
                                     @RequestParam(value = "epigrafeTasa062", required = false) String epigrafeTasa062,
                                     @RequestParam(value = "dosVecesSmi", defaultValue = "N") String dosVecesSmi,
                                     @RequestParam(value = "autorizaTrabajar", defaultValue = "N") String autorizaTrabajar,
                                     @RequestParam(value = "duracion", required = false) String duracion,
                                     @RequestParam(value = "q", required = false) String q,
                                     RedirectAttributes redirectAttributes) {
        try {
            Autorizacion a = autorizacionRepository.findById(codMeyss)
                    .orElseThrow(() -> new Exception("Autorización no encontrada"));
            a.setIdPermiso(idPermiso);
            a.setIdVia(idVia);
            a.setIdModelo(idModelo);
            a.setNumPlazo(numPlazo);
            a.setTipoPlazo(tipoPlazo);
            a.setSilencio(silencio);
            a.setEpigrafeTasa052(epigrafeTasa052);
            a.setEpigrafeTasa062(epigrafeTasa062);
            a.setDosVecesSmi(dosVecesSmi);
            a.setAutorizaTrabajar(autorizaTrabajar);
            a.setDuracion(duracion);
            autorizacionRepository.save(a);
            redirectAttributes.addFlashAttribute("exito", "Autorización actualizada correctamente.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al actualizar: " + e.getMessage());
        }
        return "redirect:/mantenimiento?tab=autorizaciones" + (q != null ? "&q=" + q : "");
    }

    @PostMapping("/autorizaciones/borrar")
    public String borrarAutorizacion(@RequestParam String codMeyss,
                                     @RequestParam(value = "q", required = false) String q,
                                     RedirectAttributes redirectAttributes) {
        try {
            autorizacionRepository.deleteById(codMeyss);
            redirectAttributes.addFlashAttribute("exito", "Autorización eliminada correctamente.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al eliminar: " + e.getMessage());
        }
        return "redirect:/mantenimiento?tab=autorizaciones" + (q != null ? "&q=" + q : "");
    }

    // ─── BÚSQUEDAS ────────────────────────────────────────────────────────
    private List<Modelo> buscarModelos(String q) {
        if (q == null || q.isBlank()) return modeloRepository.findAll();
        String lower = q.toLowerCase();
        return modeloRepository.findAll().stream()
                .filter(m -> m.getId().toLowerCase().contains(lower)
                        || (m.getDesModelo() != null && m.getDesModelo().toLowerCase().contains(lower)))
                .toList();
    }

    private List<Permiso> buscarPermisos(String q) {
        if (q == null || q.isBlank()) return permisoRepository.findAll();
        String lower = q.toLowerCase();
        return permisoRepository.findAll().stream()
                .filter(p -> p.getId().toLowerCase().contains(lower)
                        || (p.getDesPermiso() != null && p.getDesPermiso().toLowerCase().contains(lower))
                        || (p.getReglamento() != null && p.getReglamento().toLowerCase().contains(lower)))
                .toList();
    }

    private List<ViaAcceso> buscarVias(String q) {
        if (q == null || q.isBlank()) return viaAccesoRepository.findAll();
        String lower = q.toLowerCase();
        return viaAccesoRepository.findAll().stream()
                .filter(v -> v.getId().toLowerCase().contains(lower)
                        || (v.getDesViaAcceso() != null && v.getDesViaAcceso().toLowerCase().contains(lower)))
                .toList();
    }

    private List<Autorizacion> buscarAutorizaciones(String q) {
        if (q == null || q.isBlank()) return autorizacionRepository.findAll();
        String lower = q.toLowerCase();
        return autorizacionRepository.findAll().stream()
                .filter(a -> a.getCodMeyss().toLowerCase().contains(lower)
                        || (a.getIdPermiso() != null && a.getIdPermiso().toLowerCase().contains(lower))
                        || (a.getIdModelo() != null && a.getIdModelo().toLowerCase().contains(lower))
                        || (a.getIdVia() != null && a.getIdVia().toLowerCase().contains(lower)))
                .toList();
    }
}
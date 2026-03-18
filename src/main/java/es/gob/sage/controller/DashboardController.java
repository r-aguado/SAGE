package es.gob.sage.controller;

import es.gob.sage.service.ExcelService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.File;

@Controller
public class DashboardController {

    @Value("${sage.entorno:VALOR_POR_DEFECTO}")
    private String entorno;

    @Value("${sage.saludo:Sin saludo}")
    private String saludo;

    @Value("${sage.uploads.path:C:/uploads/sage}")
    private String uploadsPath;

    private final ExcelService excelService;

    public DashboardController(ExcelService excelService) {
        this.excelService = excelService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model, Authentication authentication) {
        model.addAttribute("username", authentication.getName());
        model.addAttribute("entorno", entorno);
        model.addAttribute("saludo", saludo);
        return "dashboard";
    }

    @PostMapping("/carga-excel")
    public String cargaExcel(@RequestParam("archivo") MultipartFile archivo,
                             RedirectAttributes redirectAttributes,
                             HttpSession session) {

        System.out.println("🚀 POST /carga-excel LLAMADO!");

        try {
            if (archivo.isEmpty()) {
                redirectAttributes.addFlashAttribute("mensaje", "❌ Archivo vacío");
                return "redirect:/dashboard";
            }

            String nombre = archivo.getOriginalFilename();
            String ruta = uploadsPath + "/" + nombre;

            File carpeta = new File(uploadsPath);
            if (!carpeta.exists()) carpeta.mkdirs();  // mkdirs crea subdirectorios si hacen falta

            archivo.transferTo(new File(ruta));
            session.setAttribute("excelPath", ruta);

            long sizeKB = archivo.getSize() / 1024;
            System.out.println("📂 Guardado en: " + ruta);
            redirectAttributes.addFlashAttribute("mensaje",
                    "✅ EXCEL CARGADO: " + nombre + " (" + sizeKB + " KB)");

        } catch (Exception e) {
            System.out.println("❌ Error: " + e.getMessage());
            redirectAttributes.addFlashAttribute("mensaje", "❌ Error: " + e.getMessage());
        }

        return "redirect:/dashboard";
    }

    @PostMapping("/excel/modelos")
    public String cargarModelos(HttpSession session,
                                RedirectAttributes redirectAttributes) {
        try {
            String rutaExcel = (String) session.getAttribute("excelPath");

            if (rutaExcel == null) {
                redirectAttributes.addFlashAttribute("mensaje",
                        "❌ No hay Excel en sesión. Súbelo primero.");
                return "redirect:/dashboard";
            }

            excelService.cargarModelos(rutaExcel);
            redirectAttributes.addFlashAttribute("mensaje",
                    "✅ Modelos cargados correctamente desde: " + rutaExcel);

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("mensaje",
                    "❌ Error cargando modelos: " + e.getMessage());
        }

        return "redirect:/dashboard";
    }
    @PostMapping("/excel/permisos")
    public String cargarPermisos(HttpSession session, RedirectAttributes redirectAttributes) {
        try {
            String rutaExcel = (String) session.getAttribute("excelPath");
            if (rutaExcel == null) {
                redirectAttributes.addFlashAttribute("mensaje", "❌ No hay Excel en sesión. Súbelo primero.");
                return "redirect:/dashboard";
            }
            excelService.cargarPermisos(rutaExcel);
            redirectAttributes.addFlashAttribute("mensaje", "✅ Permisos cargados correctamente");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("mensaje", "❌ Error cargando permisos: " + e.getMessage());
        }
        return "redirect:/dashboard";
    }

    @PostMapping("/excel/vias")
    public String cargarViasAcceso(HttpSession session, RedirectAttributes redirectAttributes) {
        try {
            String rutaExcel = (String) session.getAttribute("excelPath");
            if (rutaExcel == null) {
                redirectAttributes.addFlashAttribute("mensaje", "❌ No hay Excel en sesión. Súbelo primero.");
                return "redirect:/dashboard";
            }
            excelService.cargarViasAcceso(rutaExcel);
            redirectAttributes.addFlashAttribute("mensaje", "✅ Vías de acceso cargadas correctamente");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("mensaje", "❌ Error cargando vías: " + e.getMessage());
        }
        return "redirect:/dashboard";
    }

    @PostMapping("/excel/autorizaciones")
    public String cargarAutorizaciones(HttpSession session, RedirectAttributes redirectAttributes) {
        try {
            String rutaExcel = (String) session.getAttribute("excelPath");
            if (rutaExcel == null) {
                redirectAttributes.addFlashAttribute("mensaje", "❌ No hay Excel en sesión. Súbelo primero.");
                return "redirect:/dashboard";
            }
            excelService.cargarAutorizaciones(rutaExcel);
            redirectAttributes.addFlashAttribute("mensaje", "✅ Autorizaciones cargadas correctamente");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("mensaje", "❌ Error cargando autorizaciones: " + e.getMessage());
        }
        return "redirect:/dashboard";
    }
}
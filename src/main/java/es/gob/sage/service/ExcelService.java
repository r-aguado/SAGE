package es.gob.sage.service;

import es.gob.sage.model.*;
import es.gob.sage.repository.*;
import jakarta.transaction.Transactional;
import org.apache.poi.ss.usermodel.*;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileInputStream;
import java.util.*;
import java.text.Normalizer;
import java.util.regex.*;

@Service
public class ExcelService {

    private final ModeloRepository modeloRepository;
    private final PermisoRepository permisoRepository;
    private final ViaAccesoRepository viaAccesoRepository;
    private final AutorizacionRepository autorizacionRepository;

    public ExcelService(ModeloRepository modeloRepository,
                        PermisoRepository permisoRepository,
                        ViaAccesoRepository viaAccesoRepository,
                        AutorizacionRepository autorizacionRepository) {
        this.modeloRepository = modeloRepository;
        this.permisoRepository = permisoRepository;
        this.viaAccesoRepository = viaAccesoRepository;
        this.autorizacionRepository = autorizacionRepository;
    }

    // ─── UTILIDADES ────────────────────────────────────────────────────────────

    private String getCellString(Row row, int col) {
        if (row == null) return null;
        Cell cell = row.getCell(col, Row.MissingCellPolicy.RETURN_BLANK_AS_NULL);
        if (cell == null) return null;
        cell.setCellType(CellType.STRING);
        String val = cell.getStringCellValue().trim();
        return val.isEmpty() ? null : val;
    }

    private String normalizarSN(String valor) {
        if (valor == null) return "N";
        String v = valor.strip().toLowerCase();
        return "n/a".equals(v) ? "N" : "S";
    }

    private String[] normalizarValidez(String valor) {
        if (valor == null) return new String[]{null, null};
        String v = valor.strip().toLowerCase();
        List<String> nums = new ArrayList<>();
        Matcher m = Pattern.compile("\\d+").matcher(v);
        while (m.find()) nums.add(m.group());
        if (nums.isEmpty()) return new String[]{null, null};
        String num = nums.get(0);
        if (v.contains("mes") || v.endsWith("m")) return new String[]{num, "M"};
        if (v.contains("dia") || v.contains("días") || v.matches("\\d+")) return new String[]{num, "D"};
        return new String[]{null, null};
    }

    private String calcularDosVecesSmi(String valor) {
        if (valor == null || valor.strip().isEmpty()) return "N";
        return Pattern.compile("\\d+(?:\\.\\d+)+").matcher(valor.strip()).find() ? "S" : "N";
    }

    private String normalizarAutorizaTrabajar(String valor) {
        if (valor == null) return "N";
        String v = Normalizer.normalize(valor.strip().toLowerCase(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        if (v.equals("no") || v.equals("/")) return "N";
        if (v.startsWith("si")) return "S";
        if (v.contains("cuenta ajena") || v.contains("c/a") || v.contains("c/p")) return "S";
        return "N";
    }

    private String normalizarDuracion(String valor) {
        if (valor == null) return "DE";
        String v = Normalizer.normalize(valor.strip().toLowerCase(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        if (v.matches("[?\\-=]") || v.equals("= titular")) return "DE";

        List<String> palabrasIN = List.of("max", "maximo", "hasta", "menos", "plurianual",
                "<", ">", "indefin", "minimo", "limite");
        if (palabrasIN.stream().anyMatch(v::contains)) return "IN";
        if (v.contains("360") && v.contains("dia")) return "IN";

        List<String> palabrasDE = List.of("igual", "reagrupante", "autorizacion",
                "titular", "tratamiento medico", "no definida");
        if (palabrasDE.stream().anyMatch(v::contains)) return "DE";

        Matcher m = Pattern.compile("\\d+").matcher(v);
        if (!m.find()) return "DE";
        int num = Integer.parseInt(m.group());

        if (v.contains("ano") || v.contains("año")) {
            int meses = num * 12;
            return String.format("%02d", meses);
        }
        if (v.contains("mes")) {
            return (num >= 1 && num <= 12) ? String.format("%02d", num) : "IN";
        }
        if (v.contains("dia")) {
            int meses = (int) Math.ceil(num / 30.0);
            return (meses >= 1 && meses <= 12) ? String.format("%02d", meses) : "IN";
        }
        return "DE";
    }

    // ─── CARGAR MODELOS ────────────────────────────────────────────────────────

    @Transactional
    public int cargarModelos(String rutaExcel) throws Exception {
        Workbook workbook = WorkbookFactory.create(new FileInputStream(new File(rutaExcel)));
        List<Modelo> modelos = new ArrayList<>();

        for (int i = 0; i < workbook.getNumberOfSheets(); i++) {
            String nombreHoja = workbook.getSheetAt(i).getSheetName();
            Modelo modelo = new Modelo();
            modelo.setId(nombreHoja);
            modelo.setDesModelo("");
            modelos.add(modelo);
        }

        modeloRepository.deleteAll();
        modeloRepository.saveAll(modelos);
        workbook.close();
        System.out.println("✅ Modelos cargados: " + modelos.size());
        return modelos.size();
    }

    // ─── CARGAR PERMISOS ───────────────────────────────────────────────────────

    @Transactional
    public int cargarPermisos(String rutaExcel) throws Exception {
        Workbook workbook = WorkbookFactory.create(new FileInputStream(new File(rutaExcel)));
        Map<String, Permiso> permisos = new LinkedHashMap<>();

        for (int i = 0; i < workbook.getNumberOfSheets(); i++) {
            Sheet sheet = workbook.getSheetAt(i);
            for (int r = 1; r <= sheet.getLastRowNum(); r++) {
                Row fila = sheet.getRow(r);
                String id = getCellString(fila, 10);
                String des = getCellString(fila, 3);
                if (id == null || des == null) continue;

                Permiso p = new Permiso();
                p.setId(id);
                p.setDesPermiso(des);
                p.setLucrativo(normalizarSN(getCellString(fila, 19)));
                p.setResidencia(normalizarSN(getCellString(fila, 18)));
                p.setViaDefecto(getCellString(fila, 11));
                p.setReglamento(getCellString(fila, 12));
                permisos.put(id, p);
            }
        }

        permisoRepository.deleteAll();
        permisoRepository.saveAll(permisos.values());
        workbook.close();
        System.out.println("✅ Permisos cargados: " + permisos.size());
        return permisos.size();
    }

    // ─── CARGAR VÍAS DE ACCESO ─────────────────────────────────────────────────

    @Transactional
    public int cargarViasAcceso(String rutaExcel) throws Exception {
        Workbook workbook = WorkbookFactory.create(new FileInputStream(new File(rutaExcel)));
        Map<String, ViaAcceso> vias = new LinkedHashMap<>();

        for (int i = 0; i < workbook.getNumberOfSheets(); i++) {
            Sheet sheet = workbook.getSheetAt(i);
            for (int r = 1; r <= sheet.getLastRowNum(); r++) {
                Row fila = sheet.getRow(r);
                String id = getCellString(fila, 11);
                if (id == null) continue;

                ViaAcceso v = new ViaAcceso();
                v.setId(id);
                v.setDesViaAcceso(getCellString(fila, 5));
                vias.put(id, v);
            }
        }

        viaAccesoRepository.deleteAll();
        viaAccesoRepository.saveAll(vias.values());
        workbook.close();
        System.out.println("✅ Vías de acceso cargadas: " + vias.size());
        return vias.size();
    }

    // ─── CARGAR AUTORIZACIONES ─────────────────────────────────────────────────

    @Transactional
    public int cargarAutorizaciones(String rutaExcel) throws Exception {
        Workbook workbook = WorkbookFactory.create(new FileInputStream(new File(rutaExcel)));
        List<Autorizacion> autorizaciones = new ArrayList<>();

        for (int i = 0; i < workbook.getNumberOfSheets(); i++) {
            Sheet sheet = workbook.getSheetAt(i);
            String idModelo = sheet.getSheetName();

            for (int r = 1; r <= sheet.getLastRowNum(); r++) {
                Row fila = sheet.getRow(r);
                String codMeyss = getCellString(fila, 9);
                String idPermiso = getCellString(fila, 10);
                String idVia = getCellString(fila, 11);
                if (codMeyss == null || idPermiso == null || idVia == null) continue;

                String[] validez = normalizarValidez(getCellString(fila, 7));

                Autorizacion a = new Autorizacion();
                a.setCodMeyss(codMeyss);
                a.setIdPermiso(idPermiso);
                a.setIdVia(idVia);
                a.setIdModelo(idModelo);
                a.setNumPlazo(validez[0] != null ? Integer.parseInt(validez[0]) : null);
                a.setTipoPlazo(validez[1]);
                a.setSilencio(getCellString(fila, 8));
                a.setEpigrafeTasa052(getCellString(fila, 18));
                a.setEpigrafeTasa062(getCellString(fila, 19));
                a.setDosVecesSmi(calcularDosVecesSmi(getCellString(fila, 20)));
                a.setAutorizaTrabajar(normalizarAutorizaTrabajar(getCellString(fila, 21)));
                a.setDuracion(normalizarDuracion(getCellString(fila, 22)));

                autorizaciones.add(a);
            }
        }

        autorizacionRepository.deleteAll();
        autorizacionRepository.saveAll(autorizaciones);
        workbook.close();
        System.out.println("✅ Autorizaciones cargadas: " + autorizaciones.size());
        return autorizaciones.size();
    }
}
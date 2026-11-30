package com.universidad.motorlog_backend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.universidad.motorlog_backend.model.CatalogGeneration;
import com.universidad.motorlog_backend.model.CatalogMake;
import com.universidad.motorlog_backend.model.CatalogModel;
import com.universidad.motorlog_backend.model.CatalogType;
import com.universidad.motorlog_backend.repository.CatalogGenerationRepository;
import com.universidad.motorlog_backend.repository.CatalogMakeRepository;
import com.universidad.motorlog_backend.repository.CatalogModelRepository;

import java.time.Year;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CatalogService {

    public record GenerationDto(String name, int yearFrom, Integer yearTo) {}

    public record MakeModelDto(String make, String model) {}

    /** Nombres canónicos tal como están en el catálogo. */
    public record Resolved(String make, String model, String generation) {}

    private final CatalogMakeRepository makes;
    private final CatalogModelRepository models;
    private final CatalogGenerationRepository generations;

    // ------------------------------------------------------------ consultas

    public List<String> listMakes(CatalogType type, String q) {
        return makes.search(type, clean(q));
    }

    public List<String> listModels(CatalogType type, String make, String q) {
        return models.search(findMake(type, make), clean(q));
    }

    public List<GenerationDto> listGenerations(CatalogType type, String make, String model) {
        requireCar(type);
        CatalogModel md = findModel(type, make, model);
        return generations.findByModelOrderByYearFromAsc(md).stream()
                .map(g -> new GenerationDto(g.getName(), g.getYearFrom(), g.getYearTo()))
                .toList();
    }

    /** Años del más nuevo al más viejo; si se pasa generación, solo los de ella. */
    public List<Integer> listYears(CatalogType type, String make, String model, String generation) {
        CatalogModel md = findModel(type, make, model);
        int from = md.getYearFrom();
        Integer to = md.getYearTo();
        if (generation != null && !generation.isBlank()) {
            requireCar(type);
            CatalogGeneration g = findGeneration(md, generation);
            from = g.getYearFrom();
            to = g.getYearTo();
        }
        int last = to != null ? to : maxYear();
        List<Integer> years = new ArrayList<>();
        for (int y = last; y >= from; y--) {
            years.add(y);
        }
        return years;
    }

    public List<MakeModelDto> search(CatalogType type, String q, int limit) {
        String text = clean(q);
        if (text.isEmpty()) {
            return List.of();
        }
        int size = Math.max(1, Math.min(limit, 100));
        return models.searchAll(type, text, PageRequest.of(0, size)).stream()
                .map(m -> new MakeModelDto(m.getMake().getName(), m.getName()))
                .toList();
    }

    // ------------------------------------------------------------ validación

    /**
     * Para llamar desde tu servicio de vehículos antes de guardar.
     * Lanza ResponseStatusException (404/400) si marca, modelo, generación o año no son válidos.
     */
    public Resolved validate(CatalogType type, String make, String model, String generation, int year) {
        CatalogMake mk = findMake(type, make);
        CatalogModel md = findModel(mk, model);

        if (!inRange(year, md.getYearFrom(), md.getYearTo())) {
            String hasta = md.getYearTo() != null ? md.getYearTo().toString() : "actualidad";
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El año " + year + " está fuera del rango del modelo (" + md.getYearFrom() + "–" + hasta + ")");
        }

        String genName = null;
        if (generation != null && !generation.isBlank()) {
            if (type == CatalogType.MOTORCYCLE) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Las motos no llevan generación");
            }
            CatalogGeneration g = findGeneration(md, generation);
            if (!inRange(year, g.getYearFrom(), g.getYearTo())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "El año " + year + " no corresponde a la generación " + g.getName());
            }
            genName = g.getName();
        }
        return new Resolved(mk.getName(), md.getName(), genName);
    }

    // ------------------------------------------------------------ helpers

    private CatalogMake findMake(CatalogType type, String make) {
        return makes.findByTypeAndNameIgnoreCase(type, make == null ? "" : make.trim())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "La marca '" + make + "' no existe en " + type));
    }

    private CatalogModel findModel(CatalogType type, String make, String model) {
        return findModel(findMake(type, make), model);
    }

    private CatalogModel findModel(CatalogMake make, String model) {
        return models.findByMakeAndNameIgnoreCase(make, model == null ? "" : model.trim())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "El modelo '" + model + "' no existe para " + make.getName()));
    }

    private CatalogGeneration findGeneration(CatalogModel model, String generation) {
        return generations.findByModelAndNameIgnoreCase(model, generation.trim())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "La generación '" + generation + "' no existe para ese modelo"));
    }

    private static void requireCar(CatalogType type) {
        if (type == CatalogType.MOTORCYCLE) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Las motos no tienen generaciones");
        }
    }

    private static boolean inRange(int year, int from, Integer to) {
        return year >= from && year <= (to != null ? to : maxYear());
    }

    /** Año modelo del siguiente año. */
    private static int maxYear() {
        return Year.now().getValue() + 1;
    }

    private static String clean(String q) {
        return q == null ? "" : q.trim().replace("%", "").replace("_", "");
    }
}

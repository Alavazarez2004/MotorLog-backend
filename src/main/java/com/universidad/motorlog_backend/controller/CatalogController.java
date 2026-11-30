package com.universidad.motorlog_backend.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import com.universidad.motorlog_backend.service.CatalogService;
import com.universidad.motorlog_backend.model.CatalogType;

import java.util.List;

@RestController
@RequestMapping("/catalog/{type}")
@RequiredArgsConstructor
public class CatalogController {

    private final CatalogService service;

    @GetMapping("/makes")
    public List<String> makes(@PathVariable String type,
                              @RequestParam(defaultValue = "") String q) {
        return service.listMakes(CatalogType.parse(type), q);
    }

    @GetMapping("/makes/{make}/models")
    public List<String> models(@PathVariable String type, @PathVariable String make,
                               @RequestParam(defaultValue = "") String q) {
        return service.listModels(CatalogType.parse(type), make, q);
    }

    @GetMapping("/makes/{make}/models/{model}/generations")
    public List<CatalogService.GenerationDto> generations(@PathVariable String type,
                                                          @PathVariable String make,
                                                          @PathVariable String model) {
        return service.listGenerations(CatalogType.parse(type), make, model);
    }

    @GetMapping("/makes/{make}/models/{model}/years")
    public List<Integer> years(@PathVariable String type, @PathVariable String make,
                               @PathVariable String model,
                               @RequestParam(required = false) String generation) {
        return service.listYears(CatalogType.parse(type), make, model, generation);
    }

    @GetMapping("/search")
    public List<CatalogService.MakeModelDto> search(@PathVariable String type,
                                                    @RequestParam String q,
                                                    @RequestParam(defaultValue = "30") int limit) {
        return service.search(CatalogType.parse(type), q, limit);
    }
}

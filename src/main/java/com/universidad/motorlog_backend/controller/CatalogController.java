package com.universidad.motorlog_backend.controller;

import com.universidad.motorlog_backend.model.CatalogType;
import com.universidad.motorlog_backend.service.CatalogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/catalog/{type}")
@RequiredArgsConstructor
@Tag(name = "Catálogo Vehicular", description = "Consulta de marcas, modelos, generaciones, años y búsqueda para autos y motocicletas")
public class CatalogController {

    private final CatalogService service;

    @Operation(summary = "Listar marcas", description = "Obtiene las marcas disponibles según el tipo de vehículo y filtro opcional")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Marcas obtenidas correctamente"),
        @ApiResponse(responseCode = "400", description = "Tipo de catálogo inválido")
    })
    @GetMapping("/makes")
    public List<String> makes(@Parameter(description = "Tipo de vehículo (moto o carro)", example = "moto") @PathVariable String type,
                              @Parameter(description = "Filtro de búsqueda") @RequestParam(defaultValue = "") String q) {
        return service.listMakes(CatalogType.parse(type), q);
    }

    @Operation(summary = "Listar modelos por marca", description = "Devuelve los modelos registrados para una marca y tipo de vehículo")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Modelos obtenidos correctamente"),
        @ApiResponse(responseCode = "400", description = "Parámetros inválidos")
    })
    @GetMapping("/makes/{make}/models")
    public List<String> models(@PathVariable String type, @PathVariable String make,
                               @RequestParam(defaultValue = "") String q) {
        return service.listModels(CatalogType.parse(type), make, q);
    }

    @Operation(summary = "Listar generaciones", description = "Obtiene las generaciones disponibles para un modelo específico")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Generaciones obtenidas correctamente"),
        @ApiResponse(responseCode = "400", description = "Parámetros inválidos")
    })
    @GetMapping("/makes/{make}/models/{model}/generations")
    public List<CatalogService.GenerationDto> generations(@PathVariable String type,
                                                          @PathVariable String make,
                                                          @PathVariable String model) {
        return service.listGenerations(CatalogType.parse(type), make, model);
    }

    @Operation(summary = "Listar años disponibles", description = "Devuelve los años modelo asociados a una marca, modelo y generación opcional")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Años obtenidos correctamente"),
        @ApiResponse(responseCode = "400", description = "Parámetros inválidos")
    })
    @GetMapping("/makes/{make}/models/{model}/years")
    public List<Integer> years(@PathVariable String type, @PathVariable String make,
                               @PathVariable String model,
                               @RequestParam(required = false) String generation) {
        return service.listYears(CatalogType.parse(type), make, model, generation);
    }

    @Operation(summary = "Buscar en catálogo", description = "Busca coincidencias de marca y modelo dentro del catálogo")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Resultados de búsqueda obtenidos"),
        @ApiResponse(responseCode = "400", description = "Consulta inválida")
    })
    @GetMapping("/search")
    public List<CatalogService.MakeModelDto> search(@PathVariable String type,
                                                    @RequestParam String q,
                                                    @RequestParam(defaultValue = "30") int limit) {
        return service.search(CatalogType.parse(type), q, limit);
    }
}
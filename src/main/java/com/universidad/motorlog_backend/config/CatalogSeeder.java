package com.universidad.motorlog_backend.config;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.universidad.motorlog_backend.model.CatalogGeneration;
import com.universidad.motorlog_backend.model.CatalogMake;
import com.universidad.motorlog_backend.model.CatalogModel;
import com.universidad.motorlog_backend.model.CatalogType;
import com.universidad.motorlog_backend.repository.CatalogMakeRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.InputStream;
import java.util.List;
import java.util.Map;

/** Carga catalog-seed.json la primera vez (tablas vacías). */
@Slf4j
@Component
@RequiredArgsConstructor
public class CatalogSeeder implements ApplicationRunner {

    record GenSeed(String name, int from, Integer to) {}

    record ModelSeed(String name, int from, Integer to, List<GenSeed> generations) {}

    private final CatalogMakeRepository makes;
    private final ObjectMapper mapper;

    @Override
    @Transactional
    public void run(ApplicationArguments args) throws Exception {
        if (makes.count() > 0) {
            return;
        }
        Map<String, Map<String, List<ModelSeed>>> data;
        try (InputStream in = new ClassPathResource("catalog-seed.json").getInputStream()) {
            data = mapper.readValue(in, new TypeReference<>() {});
        }

        int nMakes = 0, nModels = 0;
        for (var typeEntry : data.entrySet()) {
            CatalogType type = CatalogType.valueOf(typeEntry.getKey());
            for (var makeEntry : typeEntry.getValue().entrySet()) {
                CatalogMake make = new CatalogMake();
                make.setName(makeEntry.getKey());
                make.setType(type);
                for (ModelSeed ms : makeEntry.getValue()) {
                    CatalogModel model = new CatalogModel();
                    model.setMake(make);
                    model.setName(ms.name());
                    model.setYearFrom(ms.from());
                    model.setYearTo(ms.to());
                    if (ms.generations() != null) {
                        for (GenSeed gs : ms.generations()) {
                            CatalogGeneration gen = new CatalogGeneration();
                            gen.setModel(model);
                            gen.setName(gs.name());
                            gen.setYearFrom(gs.from());
                            gen.setYearTo(gs.to());
                            model.getGenerations().add(gen);
                        }
                    }
                    make.getModels().add(model);
                    nModels++;
                }
                makes.save(make);
                nMakes++;
            }
        }
        log.info("Catálogo cargado: {} marcas, {} modelos", nMakes, nModels);
    }
}

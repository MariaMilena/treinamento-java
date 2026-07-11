package com.aws.class3.dynamo.controller;

import com.aws.class3.dynamo.model.CepEntity;
import com.aws.class3.dynamo.repository.CepRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/cep")
public class CepController {

    private final CepRepository cepRepository;

    public CepController(CepRepository cepRepository) {
        this.cepRepository = cepRepository;
    }

    @GetMapping("/{cep}")
    public ResponseEntity<CepEntity> buscar(@PathVariable String cep) {
        CepEntity entity = cepRepository.buscarPorCep(cep);
        if (entity == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(entity);
    }
}
package br.edu.uea.unibiblioteca.controller;

import br.edu.uea.unibiblioteca.dto.ExemplarRequestDTO;
import br.edu.uea.unibiblioteca.dto.ExemplarResponseDTO;
import br.edu.uea.unibiblioteca.dto.PaginaResponseDTO;
import br.edu.uea.unibiblioteca.model.Exemplar;
import br.edu.uea.unibiblioteca.model.StatusExemplar;
import br.edu.uea.unibiblioteca.repository.ExemplarSpecification;
import br.edu.uea.unibiblioteca.service.ExemplarService;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/exemplares")
public class ExemplarController {

    private final ExemplarService exemplarService;

    public ExemplarController(ExemplarService exemplarService) {
        this.exemplarService = exemplarService;
    }

    @GetMapping
    public PaginaResponseDTO<ExemplarResponseDTO> consultarExemplaresCatalogados(
            @RequestParam(required = false) Long idObra,
            @RequestParam(required = false) String codigoEtiqueta,
            @RequestParam(required = false) StatusExemplar status,
            @ParameterObject @PageableDefault(size = 20) Pageable paginacao
    ) {
        Page<ExemplarResponseDTO> pagina = exemplarService
                .listarExemplares(
                        ExemplarSpecification.comFiltros(idObra, codigoEtiqueta, status),
                        PaginacaoSwaggerUtils.limpar(paginacao)
                )
                .map(ExemplarResponseDTO::de);
        return PaginaResponseDTO.de(pagina);
    }

    @GetMapping("/{idExemplar}")
    public ExemplarResponseDTO detalharExemplar(@PathVariable Long idExemplar) {
        return ExemplarResponseDTO.de(exemplarService.buscarPorId(idExemplar));
    }

    @PostMapping
    public ResponseEntity<ExemplarResponseDTO> registrarExemplarFisico(
            @Valid @RequestBody ExemplarRequestDTO payload
    ) {
        Exemplar salvo = exemplarService.cadastrarExemplar(payload.idObra(), payload.codigoEtiqueta());
        return ResponseEntity.status(HttpStatus.CREATED).body(ExemplarResponseDTO.de(salvo));
    }

    @PutMapping("/{idExemplar}")
    public ExemplarResponseDTO editarExemplar(
            @PathVariable Long idExemplar,
            @Valid @RequestBody ExemplarRequestDTO payload
    ) {
        Exemplar atualizado = exemplarService.atualizarExemplar(
                idExemplar,
                payload.codigoEtiqueta(),
                null,
                payload.idObra()
        );
        return ExemplarResponseDTO.de(atualizado);
    }

    @DeleteMapping("/{idExemplar}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluirExemplar(@PathVariable Long idExemplar) {
        exemplarService.excluirExemplar(idExemplar);
    }
}

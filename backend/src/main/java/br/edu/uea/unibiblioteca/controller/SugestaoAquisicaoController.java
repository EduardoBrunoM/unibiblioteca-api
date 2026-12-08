package br.edu.uea.unibiblioteca.controller;

import br.edu.uea.unibiblioteca.dto.PaginaResponseDTO;
import br.edu.uea.unibiblioteca.dto.SugestaoAquisicaoRequestDTO;
import br.edu.uea.unibiblioteca.dto.SugestaoAquisicaoResponseDTO;
import br.edu.uea.unibiblioteca.model.StatusSugestao;
import br.edu.uea.unibiblioteca.model.SugestaoAquisicao;
import br.edu.uea.unibiblioteca.repository.SugestaoAquisicaoSpecification;
import br.edu.uea.unibiblioteca.service.SugestaoAquisicaoService;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/sugestoes-aquisicao")
public class SugestaoAquisicaoController {

    private final SugestaoAquisicaoService sugestaoService;

    public SugestaoAquisicaoController(SugestaoAquisicaoService sugestaoService) {
        this.sugestaoService = sugestaoService;
    }

    @GetMapping
    public PaginaResponseDTO<SugestaoAquisicaoResponseDTO> consultarSugestoesDocentes(
            @RequestParam(required = false) Long idProfessor,
            @RequestParam(required = false) String disciplina,
            @RequestParam(required = false) StatusSugestao status,
            @ParameterObject @PageableDefault(size = 20) Pageable paginacao
    ) {
        Page<SugestaoAquisicaoResponseDTO> pagina = sugestaoService
                .listarSugestoes(
                        SugestaoAquisicaoSpecification.comFiltros(idProfessor, disciplina, status),
                        PaginacaoSwaggerUtils.limpar(paginacao)
                )
                .map(SugestaoAquisicaoResponseDTO::de);
        return PaginaResponseDTO.de(pagina);
    }

    @PostMapping
    public ResponseEntity<SugestaoAquisicaoResponseDTO> registrarSugestaoDeLivro(
            @Valid @RequestBody SugestaoAquisicaoRequestDTO payload
    ) {
        SugestaoAquisicao criada = sugestaoService.sugerirAquisicao(
                payload.idProfessor(),
                payload.titulo(),
                payload.autor(),
                payload.editora(),
                payload.edicao(),
                payload.disciplina()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(SugestaoAquisicaoResponseDTO.de(criada));
    }
}

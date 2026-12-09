package br.edu.uea.unibiblioteca.controller;

import br.edu.uea.unibiblioteca.dto.ObraRequestDTO;
import br.edu.uea.unibiblioteca.dto.ObraResponseDTO;
import br.edu.uea.unibiblioteca.dto.PaginaResponseDTO;
import br.edu.uea.unibiblioteca.model.Obra;
import br.edu.uea.unibiblioteca.repository.ObraSpecification;
import br.edu.uea.unibiblioteca.service.ObraService;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/obras")
public class ObraController {

    private final ObraService obraService;

    public ObraController(ObraService obraService) {
        this.obraService = obraService;
    }

    @GetMapping
    public PaginaResponseDTO<ObraResponseDTO> consultarAcervoObras(
            @RequestParam(required = false) String titulo,
            @RequestParam(required = false) String autor,
            @RequestParam(required = false) String isbn,
            @RequestParam(required = false) String categoria,
            @ParameterObject @PageableDefault(size = 20) Pageable paginacao
    ) {
        Page<ObraResponseDTO> resultado = obraService
                .pesquisarObras(
                        ObraSpecification.comFiltros(titulo, autor, isbn, categoria),
                        PaginacaoSwaggerUtils.limpar(paginacao)
                )
                .map(this::converterObraComContadores);
        return PaginaResponseDTO.de(resultado);
    }

    @GetMapping("/{idObra}")
    public ObraResponseDTO detalharObraPorId(@PathVariable Long idObra) {
        return converterObraComContadores(obraService.buscarPorId(idObra));
    }

    @PostMapping
    public ResponseEntity<ObraResponseDTO> incluirNovaObra(@Valid @RequestBody ObraRequestDTO payload) {
        Obra criada = obraService.cadastrarObra(
                payload.titulo(),
                payload.autor(),
                payload.isbn(),
                payload.editora(),
                payload.categoria()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(ObraResponseDTO.de(criada, 0, 0));
    }

    @PutMapping("/{idObra}")
    public ObraResponseDTO editarObra(@PathVariable Long idObra, @Valid @RequestBody ObraRequestDTO payload) {
        Obra atualizada = obraService.atualizarObra(
                idObra,
                payload.titulo(),
                payload.autor(),
                payload.isbn(),
                payload.editora(),
                payload.categoria()
        );
        return converterObraComContadores(atualizada);
    }

    @DeleteMapping("/{idObra}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluirObra(@PathVariable Long idObra) {
        obraService.excluirObra(idObra);
    }

    private ObraResponseDTO converterObraComContadores(Obra obra) {
        long qtdTotal = obraService.contarTotalExemplares(obra.getIdObra());
        long qtdLivre = obraService.contarExemplaresDisponiveis(obra.getIdObra());
        return ObraResponseDTO.de(obra, qtdTotal, qtdLivre);
    }
}

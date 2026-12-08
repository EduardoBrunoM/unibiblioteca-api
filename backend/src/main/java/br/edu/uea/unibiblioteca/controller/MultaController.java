package br.edu.uea.unibiblioteca.controller;

import br.edu.uea.unibiblioteca.dto.MultaResponseDTO;
import br.edu.uea.unibiblioteca.dto.PaginaResponseDTO;
import br.edu.uea.unibiblioteca.model.StatusPagamento;
import br.edu.uea.unibiblioteca.repository.MultaSpecification;
import br.edu.uea.unibiblioteca.service.MultaService;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/multas")
public class MultaController {

    private final MultaService multaService;

    public MultaController(MultaService multaService) {
        this.multaService = multaService;
    }

    @GetMapping
    public PaginaResponseDTO<MultaResponseDTO> consultarMultas(
            @RequestParam(required = false) Long idUsuario,
            @RequestParam(required = false) String matricula,
            @RequestParam(required = false) StatusPagamento statusPagamento,
            @ParameterObject @PageableDefault(size = 20) Pageable paginacao
    ) {
        Page<MultaResponseDTO> pagina = multaService
                .listarMultas(
                        MultaSpecification.comFiltros(idUsuario, matricula, statusPagamento),
                        PaginacaoSwaggerUtils.limpar(paginacao)
                )
                .map(MultaResponseDTO::de);
        return PaginaResponseDTO.de(pagina);
    }

    @GetMapping("/{idMulta}")
    public MultaResponseDTO detalharMulta(@PathVariable Long idMulta) {
        return MultaResponseDTO.de(multaService.buscarPorId(idMulta));
    }

    @PatchMapping("/{idMulta}/baixar")
    public MultaResponseDTO quitarMultaNoBalcao(@PathVariable Long idMulta) {
        return MultaResponseDTO.de(multaService.baixarMulta(idMulta));
    }
}

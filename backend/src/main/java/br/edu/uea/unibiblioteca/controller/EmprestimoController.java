package br.edu.uea.unibiblioteca.controller;

import br.edu.uea.unibiblioteca.dto.DevolucaoBalcaoRequestDTO;
import br.edu.uea.unibiblioteca.dto.EmprestimoRequestDTO;
import br.edu.uea.unibiblioteca.dto.EmprestimoResponseDTO;
import br.edu.uea.unibiblioteca.dto.NotificacaoAtrasoResponseDTO;
import br.edu.uea.unibiblioteca.dto.PaginaResponseDTO;
import br.edu.uea.unibiblioteca.model.Emprestimo;
import br.edu.uea.unibiblioteca.model.StatusEmprestimo;
import br.edu.uea.unibiblioteca.repository.EmprestimoSpecification;
import br.edu.uea.unibiblioteca.service.EmprestimoService;
import br.edu.uea.unibiblioteca.service.NotificacaoAtrasoService;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/emprestimos")
public class EmprestimoController {

    private final EmprestimoService emprestimoService;
    private final NotificacaoAtrasoService notificacaoAtrasoService;

    public EmprestimoController(
            EmprestimoService emprestimoService,
            NotificacaoAtrasoService notificacaoAtrasoService
    ) {
        this.emprestimoService = emprestimoService;
        this.notificacaoAtrasoService = notificacaoAtrasoService;
    }

    @GetMapping
    public PaginaResponseDTO<EmprestimoResponseDTO> consultarEmprestimos(
            @RequestParam(required = false) String matricula,
            @RequestParam(required = false) String codigoEtiqueta,
            @RequestParam(required = false) String categoria,
            @RequestParam(required = false) StatusEmprestimo status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFim,
            @ParameterObject @PageableDefault(size = 20) Pageable paginacao
    ) {
        Page<EmprestimoResponseDTO> pagina = emprestimoService
                .listarEmprestimos(
                        EmprestimoSpecification.comFiltros(matricula, codigoEtiqueta, categoria, status, dataInicio, dataFim),
                        PaginacaoSwaggerUtils.limpar(paginacao)
                )
                .map(EmprestimoResponseDTO::de);
        return PaginaResponseDTO.de(pagina);
    }

    @GetMapping("/{idEmprestimo}")
    public EmprestimoResponseDTO detalharEmprestimo(@PathVariable Long idEmprestimo) {
        return EmprestimoResponseDTO.de(emprestimoService.buscarDetalhadoPorId(idEmprestimo));
    }

    @PostMapping({"", "/balcao"})
    public ResponseEntity<EmprestimoResponseDTO> abrirEmprestimoFisico(
            @Valid @RequestBody EmprestimoRequestDTO payload
    ) {
        Emprestimo aberto = emprestimoService.registrarEmprestimoBalcao(
                payload.matriculaUsuario(),
                payload.codigoEtiqueta()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(EmprestimoResponseDTO.de(aberto));
    }

    @PatchMapping("/{idEmprestimo}/renovar")
    public EmprestimoResponseDTO renovarOnline(
            @PathVariable Long idEmprestimo,
            @RequestParam(required = false) Long idUsuario,
            @AuthenticationPrincipal Jwt jwt
    ) {
        Long solicitante = idUsuario;
        if (solicitante == null && jwt != null && jwt.getClaim("idUsuario") instanceof Number num) {
            solicitante = num.longValue();
        }
        return EmprestimoResponseDTO.de(emprestimoService.renovarEmprestimo(idEmprestimo, solicitante));
    }

    @PatchMapping("/{idEmprestimo}/devolver")
    public EmprestimoResponseDTO devolverExemplarPorId(@PathVariable Long idEmprestimo) {
        return EmprestimoResponseDTO.de(emprestimoService.registrarDevolucao(idEmprestimo));
    }

    @PostMapping("/devolucao-balcao")
    public EmprestimoResponseDTO devolverExemplarPorEtiqueta(
            @Valid @RequestBody DevolucaoBalcaoRequestDTO payload
    ) {
        return EmprestimoResponseDTO.de(
                emprestimoService.registrarDevolucaoPorEtiqueta(payload.codigoEtiqueta())
        );
    }

    @PostMapping("/notificar-atrasos")
    public NotificacaoAtrasoResponseDTO dispararAvisosDeAtraso() {
        int totalDisparado = notificacaoAtrasoService.notificarEmprestimosAtrasados();
        return new NotificacaoAtrasoResponseDTO(totalDisparado, LocalDateTime.now());
    }
}

package br.edu.uea.unibiblioteca.controller;

import br.edu.uea.unibiblioteca.dto.PaginaResponseDTO;
import br.edu.uea.unibiblioteca.dto.ReservaRequestDTO;
import br.edu.uea.unibiblioteca.dto.ReservaResponseDTO;
import br.edu.uea.unibiblioteca.model.Reserva;
import br.edu.uea.unibiblioteca.model.StatusReserva;
import br.edu.uea.unibiblioteca.repository.ReservaSpecification;
import br.edu.uea.unibiblioteca.service.ReservaService;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reservas")
public class ReservaController {

    private final ReservaService reservaService;

    public ReservaController(ReservaService reservaService) {
        this.reservaService = reservaService;
    }

    @GetMapping
    public PaginaResponseDTO<ReservaResponseDTO> consultarFilaDeReservas(
            @RequestParam(required = false) Long idUsuario,
            @RequestParam(required = false) Long idObra,
            @RequestParam(required = false) StatusReserva status,
            @ParameterObject @PageableDefault(size = 20) Pageable paginacao
    ) {
        Page<ReservaResponseDTO> pagina = reservaService
                .listarReservas(
                        ReservaSpecification.comFiltros(idUsuario, idObra, status),
                        PaginacaoSwaggerUtils.limpar(paginacao)
                )
                .map(ReservaResponseDTO::de);
        return PaginaResponseDTO.de(pagina);
    }

    @PostMapping
    public ResponseEntity<ReservaResponseDTO> entrarNaFilaDeReserva(
            @Valid @RequestBody ReservaRequestDTO payload
    ) {
        Reserva criada = reservaService.solicitarReserva(payload.idUsuario(), payload.idObra());
        return ResponseEntity.status(HttpStatus.CREATED).body(ReservaResponseDTO.de(criada));
    }

    @PatchMapping("/{idReserva}/cancelar")
    public ReservaResponseDTO cancelarSolicitacaoReserva(
            @PathVariable Long idReserva,
            @RequestParam(required = false) Long idUsuario
    ) {
        boolean atendimentoBalcao = (idUsuario == null);
        return ReservaResponseDTO.de(
                reservaService.cancelarReserva(idReserva, idUsuario, atendimentoBalcao)
        );
    }
}

package br.edu.uea.unibiblioteca.controller;

import br.edu.uea.unibiblioteca.dto.EmprestimoResponseDTO;
import br.edu.uea.unibiblioteca.dto.HistoricoDebitosResponseDTO;
import br.edu.uea.unibiblioteca.dto.MultaResponseDTO;
import br.edu.uea.unibiblioteca.dto.PaginaResponseDTO;
import br.edu.uea.unibiblioteca.dto.UsuarioRequestDTO;
import br.edu.uea.unibiblioteca.dto.UsuarioResponseDTO;
import br.edu.uea.unibiblioteca.model.StatusConta;
import br.edu.uea.unibiblioteca.model.StatusEmprestimo;
import br.edu.uea.unibiblioteca.model.TipoUsuario;
import br.edu.uea.unibiblioteca.model.Usuario;
import br.edu.uea.unibiblioteca.repository.UsuarioSpecification;
import br.edu.uea.unibiblioteca.service.EmprestimoService;
import br.edu.uea.unibiblioteca.service.MultaService;
import br.edu.uea.unibiblioteca.service.UsuarioService;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;
    private final EmprestimoService emprestimoService;
    private final MultaService multaService;
    private final BCryptPasswordEncoder encoder;

    public UsuarioController(
            UsuarioService usuarioService,
            EmprestimoService emprestimoService,
            MultaService multaService,
            BCryptPasswordEncoder encoder
    ) {
        this.usuarioService = usuarioService;
        this.emprestimoService = emprestimoService;
        this.multaService = multaService;
        this.encoder = encoder;
    }

    @GetMapping
    public PaginaResponseDTO<UsuarioResponseDTO> consultarUsuarios(
            @RequestParam(required = false) String nome,
            @RequestParam(required = false) String matricula,
            @RequestParam(required = false) TipoUsuario tipoUsuario,
            @RequestParam(required = false) StatusConta statusConta,
            @ParameterObject @PageableDefault(size = 20) Pageable paginacao
    ) {
        Page<UsuarioResponseDTO> pagina = usuarioService
                .listarUsuarios(
                        UsuarioSpecification.comFiltros(nome, matricula, tipoUsuario, statusConta),
                        PaginacaoSwaggerUtils.limpar(paginacao)
                )
                .map(UsuarioResponseDTO::de);
        return PaginaResponseDTO.de(pagina);
    }

    @GetMapping("/{idUsuario}")
    public UsuarioResponseDTO detalharUsuario(@PathVariable Long idUsuario) {
        return UsuarioResponseDTO.de(usuarioService.buscarPorId(idUsuario));
    }

    @GetMapping("/{idUsuario}/historico-debitos")
    public HistoricoDebitosResponseDTO consultarPainelHistoricoEDebitos(@PathVariable Long idUsuario) {
        Usuario leitor = usuarioService.buscarPorId(idUsuario);
        List<EmprestimoResponseDTO> todos = emprestimoService.listarHistoricoDoUsuario(idUsuario).stream()
                .map(EmprestimoResponseDTO::de)
                .toList();
        List<EmprestimoResponseDTO> ativos = todos.stream()
                .filter(e -> e.status() != StatusEmprestimo.CONCLUIDO)
                .toList();
        List<MultaResponseDTO> multas = multaService.listarMultasDoUsuario(idUsuario).stream()
                .map(MultaResponseDTO::de)
                .toList();
        BigDecimal saldoPendente = usuarioService.calcularTotalMultasPendentes(idUsuario);

        return new HistoricoDebitosResponseDTO(
                UsuarioResponseDTO.de(leitor),
                ativos,
                todos,
                multas,
                saldoPendente
        );
    }

    @PostMapping
    public ResponseEntity<UsuarioResponseDTO> cadastrarNovoUsuario(
            @Valid @RequestBody UsuarioRequestDTO payload
    ) {
        String senhaHash = payload.senha() != null && !payload.senha().isBlank()
                ? encoder.encode(payload.senha())
                : null;
        Usuario salvo = usuarioService.cadastrarUsuario(
                payload.nome(),
                payload.email(),
                payload.matricula(),
                senhaHash,
                payload.tipoUsuario(),
                payload.statusConta()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(UsuarioResponseDTO.de(salvo));
    }

    @PutMapping("/{idUsuario}")
    public UsuarioResponseDTO editarUsuario(
            @PathVariable Long idUsuario,
            @Valid @RequestBody UsuarioRequestDTO payload
    ) {
        String senhaHash = payload.senha() != null && !payload.senha().isBlank()
                ? encoder.encode(payload.senha())
                : null;
        Usuario atualizado = usuarioService.atualizarUsuario(
                idUsuario,
                payload.nome(),
                payload.email(),
                payload.matricula(),
                senhaHash,
                payload.tipoUsuario(),
                payload.statusConta()
        );
        return UsuarioResponseDTO.de(atualizado);
    }

    @DeleteMapping("/{idUsuario}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluirUsuario(@PathVariable Long idUsuario) {
        usuarioService.excluirUsuario(idUsuario);
    }
}

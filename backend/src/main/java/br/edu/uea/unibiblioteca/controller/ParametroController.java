package br.edu.uea.unibiblioteca.controller;

import br.edu.uea.unibiblioteca.dto.ParametroCirculacaoRequestDTO;
import br.edu.uea.unibiblioteca.dto.ParametroCirculacaoResponseDTO;
import br.edu.uea.unibiblioteca.model.ParametroCirculacao;
import br.edu.uea.unibiblioteca.service.ParametroCirculacaoService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/parametros")
public class ParametroController {

    private final ParametroCirculacaoService parametroService;

    public ParametroController(ParametroCirculacaoService parametroService) {
        this.parametroService = parametroService;
    }

    @GetMapping
    public ParametroCirculacaoResponseDTO obterParametrosGlobais() {
        return ParametroCirculacaoResponseDTO.de(parametroService.obterParametrosVigentes());
    }

    @PutMapping
    public ParametroCirculacaoResponseDTO redefinirParametrosGlobais(
            @Valid @RequestBody ParametroCirculacaoRequestDTO payload
    ) {
        ParametroCirculacao salvo = parametroService.atualizarParametros(
                payload.taxaMultaDiaria(),
                payload.prazoDiasAluno(),
                payload.limiteObrasAluno(),
                payload.prazoDiasProfessor(),
                payload.limiteObrasProfessor(),
                payload.prazoRenovacaoDias(),
                payload.limiteMaxRenovacoes()
        );
        return ParametroCirculacaoResponseDTO.de(salvo);
    }
}

package br.edu.uea.unibiblioteca.controller;

import br.edu.uea.unibiblioteca.exception.ParametroInvalidoException;
import br.edu.uea.unibiblioteca.service.RelatorioCirculacaoService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/relatorios")
public class RelatorioController {

    private final RelatorioCirculacaoService relatorioService;

    public RelatorioController(RelatorioCirculacaoService relatorioService) {
        this.relatorioService = relatorioService;
    }

    @GetMapping("/circulacao")
    public ResponseEntity<byte[]> exportarRelatorioCirculacao(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFim,
            @RequestParam(required = false) String categoria,
            @RequestParam(defaultValue = "PDF") String formato
    ) {
        String tipo = formato.trim().toUpperCase();
        if ("CSV".equals(tipo)) {
            byte[] bytesCsv = relatorioService.gerarRelatorioCsv(dataInicio, dataFim, categoria);
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"relatorio-circulacao.csv\"")
                    .contentType(MediaType.parseMediaType("text/csv;charset=UTF-8"))
                    .body(bytesCsv);
        }
        if ("PDF".equals(tipo)) {
            byte[] bytesPdf = relatorioService.gerarRelatorioPdf(dataInicio, dataFim, categoria);
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"relatorio-circulacao.pdf\"")
                    .contentType(MediaType.APPLICATION_PDF)
                    .body(bytesPdf);
        }
        throw new ParametroInvalidoException("Formato inválido: utilize PDF ou CSV.");
    }
}

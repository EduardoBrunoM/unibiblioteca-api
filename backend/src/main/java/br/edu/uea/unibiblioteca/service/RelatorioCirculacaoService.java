package br.edu.uea.unibiblioteca.service;

import br.edu.uea.unibiblioteca.exception.ParametroInvalidoException;
import br.edu.uea.unibiblioteca.model.Emprestimo;
import br.edu.uea.unibiblioteca.repository.EmprestimoRepository;
import com.lowagie.text.Document;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class RelatorioCirculacaoService {

    private static final DateTimeFormatter FORMATO_DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final EmprestimoRepository emprestimoRepository;

    public RelatorioCirculacaoService(EmprestimoRepository emprestimoRepository) {
        this.emprestimoRepository = emprestimoRepository;
    }

    @Transactional(readOnly = true)
    public byte[] gerarRelatorioCsv(LocalDate dataInicio, LocalDate dataFim, String categoria) {
        List<Emprestimo> registros = consultarMovimentacoesFiltradas(dataInicio, dataFim, categoria);

        StringBuilder csv = new StringBuilder();
        csv.append("ID_EMPRESTIMO,MATRICULA,USUARIO,PERFIL,TITULO_OBRA,CATEGORIA,ETIQUETA,DATA_EMPRESTIMO,DATA_PREVISTA,DATA_DEVOLUCAO,STATUS,VALOR_MULTA\n");

        for (Emprestimo emp : registros) {
            BigDecimal valorMulta = emp.getMulta() != null ? emp.getMulta().getValor() : BigDecimal.ZERO;
            csv.append(emp.getIdEmprestimo()).append(',')
                    .append(escaparCsv(emp.getUsuario().getMatricula())).append(',')
                    .append(escaparCsv(emp.getUsuario().getNome())).append(',')
                    .append(emp.getUsuario().getTipoUsuario()).append(',')
                    .append(escaparCsv(emp.getExemplar().getObra().getTitulo())).append(',')
                    .append(escaparCsv(emp.getExemplar().getObra().getCategoria())).append(',')
                    .append(escaparCsv(emp.getExemplar().getCodigoEtiqueta())).append(',')
                    .append(emp.getDataEmprestimo().format(FORMATO_DATA_HORA)).append(',')
                    .append(emp.getDataDevolucaoPrevista().format(FORMATO_DATA_HORA)).append(',')
                    .append(emp.getDataDevolucaoEfetiva() != null ? emp.getDataDevolucaoEfetiva().format(FORMATO_DATA_HORA) : "").append(',')
                    .append(emp.getStatus()).append(',')
                    .append(valorMulta)
                    .append('\n');
        }
        return csv.toString().getBytes(StandardCharsets.UTF_8);
    }

    @Transactional(readOnly = true)
    public byte[] gerarRelatorioPdf(LocalDate dataInicio, LocalDate dataFim, String categoria) {
        List<Emprestimo> registros = consultarMovimentacoesFiltradas(dataInicio, dataFim, categoria);

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document documento = new Document(PageSize.A4.rotate());
        PdfWriter.getInstance(documento, out);
        documento.open();

        Font fonteTitulo = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14);
        Font fonteCabecalho = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9);
        Font fonteCorpo = FontFactory.getFont(FontFactory.HELVETICA, 8);

        documento.add(new Paragraph("UniBiblioteca - Relatório de Circulação do Acervo", fonteTitulo));
        String filtroCategoria = (categoria == null || categoria.isBlank()) ? "Todas" : categoria.trim();
        documento.add(new Paragraph(
                "Período: " + dataInicio + " a " + dataFim
                        + " | Categoria: " + filtroCategoria
                        + " | Total de movimentações: " + registros.size(),
                fonteCorpo
        ));
        documento.add(new Paragraph(" "));

        PdfPTable tabela = new PdfPTable(8);
        tabela.setWidthPercentage(100);
        String[] colunas = {"ID", "Matrícula", "Obra", "Categoria", "Etiqueta", "Empréstimo", "Prevista", "Status"};
        for (String coluna : colunas) {
            tabela.addCell(new PdfPCell(new Phrase(coluna, fonteCabecalho)));
        }

        for (Emprestimo emp : registros) {
            tabela.addCell(new Phrase(String.valueOf(emp.getIdEmprestimo()), fonteCorpo));
            tabela.addCell(new Phrase(emp.getUsuario().getMatricula(), fonteCorpo));
            tabela.addCell(new Phrase(emp.getExemplar().getObra().getTitulo(), fonteCorpo));
            tabela.addCell(new Phrase(emp.getExemplar().getObra().getCategoria(), fonteCorpo));
            tabela.addCell(new Phrase(emp.getExemplar().getCodigoEtiqueta(), fonteCorpo));
            tabela.addCell(new Phrase(emp.getDataEmprestimo().format(FORMATO_DATA_HORA), fonteCorpo));
            tabela.addCell(new Phrase(emp.getDataDevolucaoPrevista().format(FORMATO_DATA_HORA), fonteCorpo));
            tabela.addCell(new Phrase(emp.getStatus().name(), fonteCorpo));
        }

        documento.add(tabela);
        documento.close();
        return out.toByteArray();
    }

    private List<Emprestimo> consultarMovimentacoesFiltradas(
            LocalDate dataInicio,
            LocalDate dataFim,
            String categoria
    ) {
        if (dataInicio == null || dataFim == null) {
            throw new ParametroInvalidoException("As datas inicial e final são obrigatórias para o relatório.");
        }
        if (dataFim.isBefore(dataInicio)) {
            throw new ParametroInvalidoException("A data final não pode ser anterior à data inicial.");
        }

        LocalDateTime inicio = dataInicio.atStartOfDay();
        LocalDateTime fim = dataFim.atTime(LocalTime.MAX);
        List<Emprestimo> movimentacoes = emprestimoRepository.findByDataEmprestimoBetweenOrderByDataEmprestimoAsc(inicio, fim);

        if (categoria == null || categoria.isBlank()) {
            return movimentacoes;
        }
        String filtro = categoria.trim().toLowerCase();
        return movimentacoes.stream()
                .filter(emp -> emp.getExemplar().getObra().getCategoria().toLowerCase().contains(filtro))
                .toList();
    }

    private String escaparCsv(String valor) {
        if (valor == null) {
            return "";
        }
        if (valor.contains(",") || valor.contains("\"") || valor.contains("\n")) {
            return "\"" + valor.replace("\"", "\"\"") + "\"";
        }
        return valor;
    }
}

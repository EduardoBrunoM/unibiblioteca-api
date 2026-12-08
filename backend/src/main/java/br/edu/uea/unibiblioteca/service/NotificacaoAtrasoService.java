package br.edu.uea.unibiblioteca.service;

import br.edu.uea.unibiblioteca.model.Emprestimo;
import br.edu.uea.unibiblioteca.model.StatusEmprestimo;
import br.edu.uea.unibiblioteca.repository.EmprestimoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Service
public class NotificacaoAtrasoService {

    private static final Logger log = LoggerFactory.getLogger(NotificacaoAtrasoService.class);
    private static final Set<StatusEmprestimo> STATUS_ELEGIVEIS =
            Set.of(StatusEmprestimo.ATIVO, StatusEmprestimo.ATRASADO);

    private final EmprestimoRepository emprestimoRepository;
    private final JavaMailSender mailSender;
    private final boolean envioEmailHabilitado;

    public NotificacaoAtrasoService(
            EmprestimoRepository emprestimoRepository,
            JavaMailSender mailSender,
            @Value("${unibiblioteca.mail.enabled:false}") boolean envioEmailHabilitado
    ) {
        this.emprestimoRepository = emprestimoRepository;
        this.mailSender = mailSender;
        this.envioEmailHabilitado = envioEmailHabilitado;
    }

    @Scheduled(cron = "${unibiblioteca.notificacao.cron:0 0 8 * * *}")
    @Transactional
    public void executarRotinaDiariaAgendada() {
        notificarEmprestimosAtrasados(LocalDateTime.now());
    }

    @Transactional
    public int notificarEmprestimosAtrasados() {
        return notificarEmprestimosAtrasados(LocalDateTime.now());
    }

    @Transactional
    public int notificarEmprestimosAtrasados(LocalDateTime instanteReferencia) {
        LocalDateTime referencia = instanteReferencia != null ? instanteReferencia : LocalDateTime.now();
        LocalDateTime limiteMaisDe24Horas = referencia.minusHours(24);
        LocalDate hoje = referencia.toLocalDate();

        List<Emprestimo> vencidosHaMaisDe24h = emprestimoRepository
                .findByStatusInAndDataDevolucaoPrevistaBefore(STATUS_ELEGIVEIS, limiteMaisDe24Horas);

        int enviados = 0;
        for (Emprestimo emprestimo : vencidosHaMaisDe24h) {
            if (hoje.equals(emprestimo.getDataUltimaNotificacaoAtraso())) {
                continue;
            }
            emprestimo.setStatus(StatusEmprestimo.ATRASADO);
            emprestimo.setDataUltimaNotificacaoAtraso(hoje);
            emprestimoRepository.save(emprestimo);

            dispararNotificacaoEmail(emprestimo);
            enviados++;
        }
        return enviados;
    }

    private void dispararNotificacaoEmail(Emprestimo emprestimo) {
        String destinatario = emprestimo.getUsuario().getEmail();
        String assunto = "[UniBiblioteca] Aviso de Empréstimo em Atraso";
        String corpo = "Olá, " + emprestimo.getUsuario().getNome()
                + ". O exemplar '" + emprestimo.getExemplar().getCodigoEtiqueta()
                + "' da obra '" + emprestimo.getExemplar().getObra().getTitulo()
                + "' encontra-se em atraso desde " + emprestimo.getDataDevolucaoPrevista()
                + ". Por favor, realize a devolução no balcão da biblioteca.";

        if (!envioEmailHabilitado) {
            log.info("Notificação de atraso registrada (modo simulação) para {}: {}", destinatario, assunto);
            return;
        }

        SimpleMailMessage mensagem = new SimpleMailMessage();
        mensagem.setTo(destinatario);
        mensagem.setSubject(assunto);
        mensagem.setText(corpo);
        mailSender.send(mensagem);
    }
}

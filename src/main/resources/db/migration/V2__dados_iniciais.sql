-- ============================================================================
-- UniBiblioteca API (UEA) - V2: Carga inicial de parametros, perfis e acervo
-- Senha padrao dos usuarios iniciais: 123456 (hash BCrypt custo 10)
-- ============================================================================

INSERT INTO parametros_circulacao (
    id_parametro,
    taxa_multa_diaria,
    prazo_dias_aluno,
    limite_obras_aluno,
    prazo_dias_professor,
    limite_obras_professor,
    prazo_renovacao_dias,
    limite_max_renovacoes,
    atualizado_em
) VALUES (
    1,
    2.00,
    14,
    3,
    30,
    5,
    7,
    3,
    CURRENT_TIMESTAMP
);

INSERT INTO usuarios (nome, email, matricula, senha_hash, tipo_usuario, status_conta) VALUES
    ('Aluno Exemplo UEA', 'aluno@uea.edu.br', '20261001', '$2a$10$r7fEX4bN2bZpsXmPcBfvkOVkztBkwdYP5I9UlGz8ccPD5.FjBloQ.', 'ALUNO', 'ATIVA'),
    ('Professor Exemplo UEA', 'professor@uea.edu.br', '20262001', '$2a$10$r7fEX4bN2bZpsXmPcBfvkOVkztBkwdYP5I9UlGz8ccPD5.FjBloQ.', 'PROFESSOR', 'ATIVA'),
    ('Funcionario Balcao UEA', 'funcionario@uea.edu.br', '20263001', '$2a$10$r7fEX4bN2bZpsXmPcBfvkOVkztBkwdYP5I9UlGz8ccPD5.FjBloQ.', 'FUNCIONARIO', 'ATIVA'),
    ('Administrador UEA', 'admin@uea.edu.br', '20264001', '$2a$10$r7fEX4bN2bZpsXmPcBfvkOVkztBkwdYP5I9UlGz8ccPD5.FjBloQ.', 'ADMIN', 'ATIVA');

INSERT INTO obras (titulo, autor, isbn, editora, categoria) VALUES
    ('Engenharia de Software Moderna', 'Marco Tulio Valente', '978-6500019506', 'Independente', 'Engenharia de Software'),
    ('Sistemas Operacionais Modernos', 'Andrew S. Tanenbaum', '978-8543005676', 'Pearson', 'Sistemas de Computacao'),
    ('Projeto de Banco de Dados', 'Carlos Alberto Heuser', '978-8577803828', 'Bookman', 'Banco de Dados');

INSERT INTO exemplares (codigo_etiqueta, status, id_obra) VALUES
    ('UEA-ESM-001', 'DISPONIVEL', (SELECT id_obra FROM obras WHERE isbn = '978-6500019506')),
    ('UEA-ESM-002', 'DISPONIVEL', (SELECT id_obra FROM obras WHERE isbn = '978-6500019506')),
    ('UEA-SOM-001', 'INDISPONIVEL', (SELECT id_obra FROM obras WHERE isbn = '978-8543005676')),
    ('UEA-PBD-001', 'DISPONIVEL', (SELECT id_obra FROM obras WHERE isbn = '978-8577803828'));

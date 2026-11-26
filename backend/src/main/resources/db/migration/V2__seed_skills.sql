-- =====================================================================
-- V2 — Reference data, equivalent to the legacy HabilidadesSeeder:
-- 3 skills, 6 questions (2 per skill) and 30 options (5..1 points).
-- =====================================================================

CREATE TEMPORARY TABLE seed_questions (
    skill_name  VARCHAR(100),
    text        VARCHAR(255),
    category    VARCHAR(20),
    position    SMALLINT
);

INSERT INTO seed_questions VALUES
    ('Comunicação', 'Você consegue expressar suas ideias claramente?', 'SOCIO_EMOTIONAL', 1),
    ('Comunicação', 'Como você lida com feedback construtivo?', 'DAILY', 2),
    ('Resolução de Problemas', 'Você consegue identificar a raiz de um problema?', 'DAILY', 1),
    ('Resolução de Problemas', 'Como você aborda desafios complexos?', 'SOCIO_EMOTIONAL', 2),
    ('Trabalho em Equipe', 'Você colabora bem com seus colegas?', 'SOCIO_EMOTIONAL', 1),
    ('Trabalho em Equipe', 'Como você contribui para um ambiente de trabalho positivo?', 'DAILY', 2);

CREATE TEMPORARY TABLE seed_options (
    question_text  VARCHAR(255),
    text           VARCHAR(255),
    points         SMALLINT,
    position       SMALLINT
);

INSERT INTO seed_options VALUES
    ('Você consegue expressar suas ideias claramente?', 'Sempre', 5, 1),
    ('Você consegue expressar suas ideias claramente?', 'Frequentemente', 4, 2),
    ('Você consegue expressar suas ideias claramente?', 'Às vezes', 3, 3),
    ('Você consegue expressar suas ideias claramente?', 'Raramente', 2, 4),
    ('Você consegue expressar suas ideias claramente?', 'Nunca', 1, 5),
    ('Como você lida com feedback construtivo?', 'Sempre acolho bem', 5, 1),
    ('Como você lida com feedback construtivo?', 'Geralmente acolho', 4, 2),
    ('Como você lida com feedback construtivo?', 'Sou indiferente', 3, 3),
    ('Como você lida com feedback construtivo?', 'Tenho dificuldade', 2, 4),
    ('Como você lida com feedback construtivo?', 'Rejeito feedback', 1, 5),
    ('Você consegue identificar a raiz de um problema?', 'Excelente', 5, 1),
    ('Você consegue identificar a raiz de um problema?', 'Boa', 4, 2),
    ('Você consegue identificar a raiz de um problema?', 'Média', 3, 3),
    ('Você consegue identificar a raiz de um problema?', 'Fraca', 2, 4),
    ('Você consegue identificar a raiz de um problema?', 'Muito fraca', 1, 5),
    ('Como você aborda desafios complexos?', 'De forma sistemática', 5, 1),
    ('Como você aborda desafios complexos?', 'Com planejamento', 4, 2),
    ('Como você aborda desafios complexos?', 'Intuitivamente', 3, 3),
    ('Como você aborda desafios complexos?', 'De forma caótica', 2, 4),
    ('Como você aborda desafios complexos?', 'Evito desafios', 1, 5),
    ('Você colabora bem com seus colegas?', 'Muito bem', 5, 1),
    ('Você colabora bem com seus colegas?', 'Bem', 4, 2),
    ('Você colabora bem com seus colegas?', 'Razoavelmente', 3, 3),
    ('Você colabora bem com seus colegas?', 'Mal', 2, 4),
    ('Você colabora bem com seus colegas?', 'Muito mal', 1, 5),
    ('Como você contribui para um ambiente de trabalho positivo?', 'Sempre', 5, 1),
    ('Como você contribui para um ambiente de trabalho positivo?', 'Frequentemente', 4, 2),
    ('Como você contribui para um ambiente de trabalho positivo?', 'Ocasionalmente', 3, 3),
    ('Como você contribui para um ambiente de trabalho positivo?', 'Raramente', 2, 4),
    ('Como você contribui para um ambiente de trabalho positivo?', 'Nunca', 1, 5);

INSERT INTO skills (id, name, created_at, updated_at)
SELECT UUID_TO_BIN(UUID()), s.skill_name, NOW(6), NOW(6)
FROM (SELECT DISTINCT skill_name FROM seed_questions) s;

INSERT INTO questions (id, skill_id, text, category, position, created_at, updated_at)
SELECT UUID_TO_BIN(UUID()), sk.id, q.text, q.category, q.position, NOW(6), NOW(6)
FROM seed_questions q
JOIN skills sk ON sk.name = q.skill_name;

INSERT INTO question_options (id, question_id, text, points, position, created_at, updated_at)
SELECT UUID_TO_BIN(UUID()), q.id, o.text, o.points, o.position, NOW(6), NOW(6)
FROM seed_options o
JOIN questions q ON q.text = o.question_text;

DROP TEMPORARY TABLE seed_options;
DROP TEMPORARY TABLE seed_questions;

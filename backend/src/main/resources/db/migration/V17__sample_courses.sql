-- Os três cursos da V6 são só exemplos. Todos usam vídeos do Curso em Vídeo, mas dois tinham outro professor, e cada um
-- repetia o mesmo vídeo em todas as aulas. Fica uma aula em cada, com o crédito certo.
-- Cursos já editados ou com alunos inscritos não mudam.
CREATE TEMPORARY TABLE curso_exemplo ON COMMIT DROP AS
SELECT c.id, e.nome_novo
FROM curso c
JOIN (VALUES
    ('Python Completo - Do Básico ao Avançado', 'Python: aula de exemplo', 'https://www.youtube.com/watch?v=S9uPNppGsGo', 10),
    ('JavaScript Completo - Fundamentos e Aplicações', 'JavaScript: aula de exemplo', 'https://www.youtube.com/watch?v=1-w1RfGIov4', 12),
    ('MySQL - Banco de Dados Completo', 'MySQL: aula de exemplo', 'https://www.youtube.com/watch?v=Ofktsne-utM', 12)
) AS e(nome, nome_novo, url_video, aulas) ON e.nome = c.nome
WHERE NOT EXISTS (SELECT 1 FROM inscricao i WHERE i.curso_id = c.id)
  AND (SELECT count(*) FROM aula a WHERE a.curso_id = c.id) = e.aulas
  AND (SELECT count(*) FROM aula a WHERE a.curso_id = c.id AND a.url_video = e.url_video) = e.aulas;

DELETE FROM aula WHERE curso_id IN (SELECT id FROM curso_exemplo) AND ordem_aula > 1;

UPDATE aula
SET descricao = 'Aula do canal Curso em Vídeo, no YouTube.'
WHERE curso_id IN (SELECT id FROM curso_exemplo);

UPDATE curso c
SET nome = e.nome_novo,
    descricao = 'Exemplo para conhecer a plataforma, com uma aula do canal Curso em Vídeo, no YouTube. O canal não tem vínculo com este site.',
    nome_professor = 'Prof. Gustavo Guanabara',
    carga_horaria = 1
FROM curso_exemplo e
WHERE c.id = e.id;

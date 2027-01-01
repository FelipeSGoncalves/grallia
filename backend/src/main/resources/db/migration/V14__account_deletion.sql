-- Excluir uma conta apaga junto tudo o que é da pessoa: inscrições, progresso, solicitações e certificados.
-- A recuperação de senha e o pedido de professor já eram apagados assim.
ALTER TABLE inscricao
DROP CONSTRAINT inscricao_usuario_id_fkey,
ADD CONSTRAINT inscricao_usuario_id_fkey FOREIGN KEY (usuario_id) REFERENCES usuario(id) ON DELETE CASCADE;

ALTER TABLE progresso_aula
DROP CONSTRAINT progresso_aula_inscricao_id_fkey,
ADD CONSTRAINT progresso_aula_inscricao_id_fkey FOREIGN KEY (inscricao_id) REFERENCES inscricao(id) ON DELETE CASCADE;

ALTER TABLE solicitacao_certificado
DROP CONSTRAINT solicitacao_certificado_inscricao_id_fkey,
ADD CONSTRAINT solicitacao_certificado_inscricao_id_fkey FOREIGN KEY (inscricao_id) REFERENCES inscricao(id) ON DELETE CASCADE;

ALTER TABLE certificado
DROP CONSTRAINT certificado_inscricao_id_fkey,
ADD CONSTRAINT certificado_inscricao_id_fkey FOREIGN KEY (inscricao_id) REFERENCES inscricao(id) ON DELETE CASCADE;

-- Os cursos do professor ficam com a administração, porque há outras pessoas estudando neles.
ALTER TABLE curso
DROP CONSTRAINT curso_responsavel_id_fkey,
ADD CONSTRAINT curso_responsavel_id_fkey FOREIGN KEY (responsavel_id) REFERENCES usuario(id) ON DELETE SET NULL;

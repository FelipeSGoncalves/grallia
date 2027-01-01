-- A plataforma deixa de guardar o CPF, que não é necessário para estudar nem para verificar um certificado.
-- Os índices e a restrição de CPF único saem junto com as colunas.
ALTER TABLE usuario DROP COLUMN cpf;

-- Os PDFs já emitidos continuam válidos: a verificação por arquivo usa os dados que estão neles.
ALTER TABLE certificado DROP COLUMN cpf_aluno;

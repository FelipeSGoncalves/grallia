-- Prova de qual versão dos termos de uso a pessoa aceitou, e quando.
-- Fica nulo nas contas criadas antes dos termos e no administrador inicial.
ALTER TABLE usuario
ADD COLUMN termos_versao VARCHAR(10) NULL,
ADD COLUMN termos_aceitos_em TIMESTAMPTZ NULL,
ADD CONSTRAINT ck_usuario_aceite_completo CHECK ((termos_versao IS NULL) = (termos_aceitos_em IS NULL));

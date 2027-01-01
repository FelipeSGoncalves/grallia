-- Contas de aluno e professor sem uso são apagadas, depois de um aviso por e-mail. Nas contas que já existem, o prazo
-- começa a contar agora.
ALTER TABLE usuario ADD COLUMN ultimo_acesso_em TIMESTAMPTZ NOT NULL DEFAULT now();
ALTER TABLE usuario ADD COLUMN aviso_inatividade_em TIMESTAMPTZ;

COMMENT ON COLUMN usuario.ultimo_acesso_em IS 'Último login. A sessão dura até 12 horas';
COMMENT ON COLUMN usuario.aviso_inatividade_em IS 'Quando a pessoa foi avisada da exclusão. Entrar na conta limpa o aviso';

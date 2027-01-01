-- Cadastro que espera a confirmação do e-mail. A conta só é criada depois dela.
-- O mesmo e-mail pode ter mais de um: assim, quem usar o endereço de outra pessoa não cancela o cadastro dela.
CREATE TABLE cadastro_pendente (
    token_hash VARCHAR(64) PRIMARY KEY,
    nome_completo VARCHAR(100) NOT NULL,
    data_nascimento DATE NOT NULL,
    email VARCHAR(70) NOT NULL,
    senha VARCHAR(255) NOT NULL,
    termos_versao VARCHAR(10) NOT NULL,
    criado_em TIMESTAMPTZ NOT NULL,
    expira_em TIMESTAMPTZ NOT NULL
);

CREATE INDEX idx_cadastro_pendente_expira_em ON cadastro_pendente(expira_em);

COMMENT ON COLUMN cadastro_pendente.token_hash IS 'SHA-256 do código enviado no link. O código em si não é guardado';

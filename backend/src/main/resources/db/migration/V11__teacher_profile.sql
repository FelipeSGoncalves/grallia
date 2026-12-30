-- Perfil de professor: pedido do aluno, dono do curso e aprovação antes de publicar

-- ============================================
-- 1. Perfil
-- ============================================
ALTER TABLE usuario DROP CONSTRAINT usuario_tipo_usuario_check;
ALTER TABLE usuario ADD CONSTRAINT usuario_tipo_usuario_check
    CHECK (tipo_usuario IN ('STUDENT', 'TEACHER', 'ADMIN'));

-- Um pedido por usuário: depois de uma recusa, o novo substitui o anterior
CREATE TABLE pedido_professor (
    usuario_id BIGINT PRIMARY KEY REFERENCES usuario(id) ON DELETE CASCADE,
    formacao_nivel VARCHAR(20) NOT NULL
        CHECK (formacao_nivel IN ('medio', 'tecnico', 'graduacao', 'especializacao', 'mestrado', 'doutorado')),
    formacao_curso VARCHAR(100) NOT NULL,
    formacao_instituicao VARCHAR(100) NOT NULL,
    area VARCHAR(100) NOT NULL,
    experiencia VARCHAR(1000) NOT NULL,
    link_perfil VARCHAR(255) NULL,
    curso_titulo VARCHAR(100) NOT NULL,
    curso_resumo VARCHAR(500) NOT NULL,
    status VARCHAR(20) NOT NULL CHECK (status IN ('analise', 'aprovado', 'reprovado')),
    motivo_recusa VARCHAR(500) NULL,
    criado_em TIMESTAMP NOT NULL,
    decidido_em TIMESTAMP NULL
);

CREATE INDEX idx_pedido_professor_status ON pedido_professor(status);

COMMENT ON COLUMN pedido_professor.area IS 'Nome da área no momento do pedido';
COMMENT ON COLUMN pedido_professor.link_perfil IS 'Lattes, LinkedIn ou outra página da pessoa';

-- ============================================
-- 2. Dono e situação do curso
-- ============================================
-- Os cursos que já existem são da administração e não passam por aprovação
ALTER TABLE curso
ADD COLUMN responsavel_id BIGINT NULL REFERENCES usuario(id),
ADD COLUMN situacao VARCHAR(20) NOT NULL DEFAULT 'aprovado'
    CHECK (situacao IN ('rascunho', 'analise', 'aprovado', 'reprovado')),
ADD COLUMN motivo_devolucao VARCHAR(500) NULL,
ADD CONSTRAINT ck_curso_visivel_aprovado CHECK (NOT visivel OR situacao = 'aprovado');

CREATE INDEX idx_curso_responsavel ON curso(responsavel_id);

COMMENT ON COLUMN curso.responsavel_id IS 'Professor que cuida do curso. Nulo nos cursos criados pela administração';
COMMENT ON COLUMN curso.motivo_devolucao IS 'O que o professor precisa corrigir. Só existe com a situação reprovado';

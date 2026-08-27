-- V1: Criação inicial das tabelas usuarios, projetos e tarefas,
-- conforme o diagrama de classes DiagramaClassesProjetoFullStack.

CREATE TABLE usuarios (
    id                BIGINT AUTO_INCREMENT PRIMARY KEY,
    nome              VARCHAR(150)  NOT NULL,
    cpf               VARCHAR(14)   NOT NULL,
    email             VARCHAR(150)  NOT NULL,
    senha             VARCHAR(255)  NOT NULL,
    data_nascimento   DATE          NOT NULL,
    status            VARCHAR(20)   NOT NULL DEFAULT 'ATIVO',
    criado_em         DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    atualizado_em     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uk_usuarios_cpf UNIQUE (cpf),
    CONSTRAINT uk_usuarios_email UNIQUE (email),
    CONSTRAINT chk_usuarios_status CHECK (status IN ('ATIVO', 'INATIVO', 'BLOQUEADO'))
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE projetos (
    id                BIGINT AUTO_INCREMENT PRIMARY KEY,
    nome              VARCHAR(150)  NOT NULL,
    descricao         VARCHAR(500),
    data_inicio       DATE          NOT NULL,
    data_conclusao    DATE,
    status            VARCHAR(20)   NOT NULL DEFAULT 'ATIVO',
    responsavel_id    BIGINT        NOT NULL,
    criado_em         DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    atualizado_em     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_projetos_responsavel FOREIGN KEY (responsavel_id) REFERENCES usuarios (id),
    CONSTRAINT chk_projetos_status CHECK (status IN ('ATIVO', 'CONCLUIDO', 'CANCELADO'))
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE INDEX idx_projetos_responsavel_id ON projetos (responsavel_id);
CREATE INDEX idx_projetos_status ON projetos (status);

CREATE TABLE tarefas (
    id                BIGINT AUTO_INCREMENT PRIMARY KEY,
    titulo            VARCHAR(150)  NOT NULL,
    descricao         VARCHAR(500),
    data_criacao      DATE          NOT NULL,
    data_conclusao    DATE,
    prioridade        VARCHAR(20)   NOT NULL DEFAULT 'MEDIA',
    status            VARCHAR(20)   NOT NULL DEFAULT 'PENDENTE',
    projeto_id        BIGINT        NOT NULL,
    criado_em         DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    atualizado_em     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_tarefas_projeto FOREIGN KEY (projeto_id) REFERENCES projetos (id) ON DELETE CASCADE,
    CONSTRAINT chk_tarefas_prioridade CHECK (prioridade IN ('BAIXA', 'MEDIA', 'ALTA')),
    CONSTRAINT chk_tarefas_status CHECK (status IN ('PENDENTE', 'FAZENDO', 'CONCLUIDA'))
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE INDEX idx_tarefas_projeto_id ON tarefas (projeto_id);
CREATE INDEX idx_tarefas_status ON tarefas (status);
CREATE INDEX idx_tarefas_prioridade ON tarefas (prioridade);

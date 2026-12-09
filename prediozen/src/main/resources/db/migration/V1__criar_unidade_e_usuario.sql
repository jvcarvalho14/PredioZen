CREATE TABLE tb_unidade(
    id bigint GENERATED ALWAYS AS IDENTITY,
    bloco varchar(10) NOT NULL,
    numero varchar(10) NOT NULL,
    UNIQUE(bloco, numero),
    PRIMARY KEY (id)
);

CREATE TABLE tb_usuario(
    id bigint GENERATED ALWAYS AS IDENTITY,
    nome varchar(120) NOT NULL,
    email varchar(254) NOT NULL,
    senha_hash varchar(120) NOT NULL,
    perfil varchar(10) NOT NULL check (perfil in ('MORADOR', 'SINDICO')),
    ativo boolean NOT NULL DEFAULT TRUE,
    criado_em timestamptz NOT NULL DEFAULT now(),
    PRIMARY KEY (id)
);

CREATE TABLE tb_usuario_unidade(
    unidade_id bigint NOT NULL,
    usuario_id bigint NOT NULL,
    PRIMARY KEY (usuario_id, unidade_id),
    FOREIGN KEY (unidade_id) REFERENCES tb_unidade (id),
    FOREIGN KEY (usuario_id) REFERENCES tb_usuario (id)
);

CREATE UNIQUE INDEX uk_usuario_email
ON tb_usuario (lower(email));
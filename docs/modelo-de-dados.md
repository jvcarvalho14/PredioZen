# Modelo de dados — v1

Consulta rápida das tabelas do PredioZen. A fonte da verdade do schema são as migrations em `prediozen/src/main/resources/db/migration`; se este documento divergir delas, atualize-o.

## Convenções

- Nome das tabelas no banco com prefixo `tb_` (ex.: `tb_usuario`); abaixo e no diagrama os nomes aparecem sem o prefixo.
- Chave primária: `id bigint GENERATED ALWAYS AS IDENTITY`.
- Datas e horas: `timestamptz`.
- Listas de valores: `varchar` com `CHECK`.
- **Obrig.** significa `NOT NULL`.
- O Postgres não indexa chaves estrangeiras sozinho: crie índice nas que forem usadas em consulta.
- Há chaves estrangeiras entre módulos, para manter a integridade (o banco é um só). No Java continua valendo a [ADR 0001](adr/0001-monolito-modular.md): referência por ID, sem `JOIN` entre módulos. O custo é que extrair um módulo exigirá remover essas chaves.

## Diagrama

```mermaid
erDiagram
    usuario ||--o{ usuario_unidade : possui
    unidade ||--o{ usuario_unidade : abriga
    area_comum ||--o{ reserva : recebe
    usuario ||--o{ reserva : faz
    unidade ||--o{ reserva : para
    usuario ||--o{ aviso : publica
    usuario ||--o{ chamado : abre
    unidade |o--o{ chamado : refere
    chamado ||--o{ chamado_historico : registra
    usuario ||--o{ chamado_historico : altera
```

## identidade — migration V1 (M1)

### unidade
| Coluna | Tipo | Obrig. | Regras |
|---|---|---|---|
| id | bigint | sim | PK |
| bloco | varchar(10) | sim | |
| numero | varchar(10) | sim | único junto com `bloco` |

### usuario
| Coluna | Tipo | Obrig. | Regras |
|---|---|---|---|
| id | bigint | sim | PK |
| nome | varchar(120) | sim | |
| email | varchar(254) | sim | índice único em `lower(email)` |
| senha_hash | varchar(100) | sim | nunca a senha em texto |
| perfil | varchar(10) | sim | `MORADOR`, `SINDICO` |
| ativo | boolean | sim | padrão `true` |
| criado_em | timestamptz | sim | padrão `now()` |

### usuario_unidade
Um morador pode estar ligado a várias unidades, e uma unidade pode ter vários moradores.

| Coluna | Tipo | Obrig. | Regras |
|---|---|---|---|
| usuario_id | bigint | sim | FK `usuario` |
| unidade_id | bigint | sim | FK `unidade` |

PK composta (`usuario_id`, `unidade_id`). A regra "morador tem ao menos uma unidade" não cabe em `CHECK`: é validada no serviço.

## reservas — migration V2 (M2)

A reserva é confirmada automaticamente quando respeita as regras.

### area_comum
| Coluna | Tipo | Obrig. | Regras |
|---|---|---|---|
| id | bigint | sim | PK |
| nome | varchar(80) | sim | único |
| descricao | text | não | |
| capacidade | int | sim | maior que 0 |
| hora_abertura | time | sim | menor que `hora_fechamento` |
| hora_fechamento | time | sim | |
| duracao_max_min | int | sim | maior que 0 |
| antecedencia_max_dias | int | sim | maior que 0 |
| ativa | boolean | sim | padrão `true` |
| criado_em | timestamptz | sim | padrão `now()` |

### reserva
| Coluna | Tipo | Obrig. | Regras |
|---|---|---|---|
| id | bigint | sim | PK |
| area_comum_id | bigint | sim | FK `area_comum` |
| usuario_id | bigint | sim | FK `usuario` |
| unidade_id | bigint | sim | FK `unidade`; o serviço valida que é do usuário |
| inicio | timestamptz | sim | menor que `fim` |
| fim | timestamptz | sim | |
| status | varchar(12) | sim | `CONFIRMADA`, `CANCELADA` |
| criado_em | timestamptz | sim | padrão `now()` |
| cancelado_em | timestamptz | não | |
| cancelado_por | bigint | não | FK `usuario` |

Conflito de horário (requer a extensão `btree_gist`):

```sql
EXCLUDE USING gist (area_comum_id WITH =, tstzrange(inicio, fim) WITH &&)
WHERE (status = 'CONFIRMADA')
```

## avisos — migration V3 (M3)

### aviso
| Coluna | Tipo | Obrig. | Regras |
|---|---|---|---|
| id | bigint | sim | PK |
| titulo | varchar(150) | sim | |
| corpo | text | sim | |
| autor_id | bigint | sim | FK `usuario` |
| publicado_em | timestamptz | sim | padrão `now()` |
| fixado | boolean | sim | padrão `false` |
| expira_em | timestamptz | não | maior que `publicado_em` |

## chamados — migration V4 (M4)

### chamado
| Coluna | Tipo | Obrig. | Regras |
|---|---|---|---|
| id | bigint | sim | PK |
| titulo | varchar(150) | sim | |
| descricao | text | sim | |
| categoria | varchar(12) | sim | `ELETRICA`, `HIDRAULICA`, `LIMPEZA`, `SEGURANCA`, `OUTROS` |
| prioridade | varchar(8) | sim | `BAIXA`, `MEDIA`, `ALTA` |
| status | varchar(12) | sim | `ABERTO` (padrão), `EM_ANDAMENTO`, `RESOLVIDO`, `CANCELADO` |
| solicitante_id | bigint | sim | FK `usuario` |
| unidade_id | bigint | não | FK `unidade`; vazio = área comum |
| responsavel_id | bigint | não | FK `usuario` |
| criado_em | timestamptz | sim | padrão `now()` |
| atualizado_em | timestamptz | sim | padrão `now()` |

### chamado_historico
| Coluna | Tipo | Obrig. | Regras |
|---|---|---|---|
| id | bigint | sim | PK |
| chamado_id | bigint | sim | FK `chamado` |
| autor_id | bigint | sim | FK `usuario` |
| status_anterior | varchar(12) | não | vazio na abertura |
| status_novo | varchar(12) | sim | |
| comentario | text | não | |
| criado_em | timestamptz | sim | padrão `now()` |

## Ideias futuras (fora da v1)

Taxa de reserva, comentários avulsos no chamado, confirmação de leitura de aviso e fotos no chamado.

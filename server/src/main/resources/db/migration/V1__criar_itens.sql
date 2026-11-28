-- Tabela de itens (convenções em modelos/convencoes-postgresql.md do arquitetura-openbot).
CREATE TABLE itens (
    id         uuid        PRIMARY KEY DEFAULT gen_random_uuid(),
    nome       text        NOT NULL CHECK (length(nome) BETWEEN 1 AND 120),
    quantidade integer     NOT NULL CHECK (quantidade >= 0),
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now()
);

CREATE INDEX idx_itens_nome ON itens (lower(nome));

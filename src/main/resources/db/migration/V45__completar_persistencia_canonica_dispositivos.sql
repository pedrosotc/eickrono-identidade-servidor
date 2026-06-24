ALTER TABLE dispositivos.registros_dispositivo
    ADD COLUMN IF NOT EXISTS email_normalizado VARCHAR(255);

ALTER TABLE dispositivos.registros_dispositivo
    ADD COLUMN IF NOT EXISTS telefone_normalizado VARCHAR(32);

ALTER TABLE dispositivos.codigos_verificacao_dispositivo
    ADD COLUMN IF NOT EXISTS destino VARCHAR(255);

CREATE TABLE IF NOT EXISTS dispositivos.eventos_offline_dispositivo (
    id UUID PRIMARY KEY,
    dispositivo_id UUID NOT NULL REFERENCES dispositivos.dispositivos_confiaveis (id),
    token_dispositivo_id UUID REFERENCES dispositivos.tokens_dispositivo (id),
    usuario_id UUID NOT NULL REFERENCES autenticacao.usuarios (id),
    cliente_ecossistema_id BIGINT NOT NULL REFERENCES catalogo.clientes_ecossistema (id),
    tipo_evento VARCHAR(80) NOT NULL,
    detalhes TEXT,
    ocorrido_em TIMESTAMP WITH TIME ZONE NOT NULL,
    registrado_em TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_eventos_offline_dispositivo_usuario
    ON dispositivos.eventos_offline_dispositivo (usuario_id, registrado_em DESC);

CREATE INDEX IF NOT EXISTS idx_eventos_offline_dispositivo_dispositivo
    ON dispositivos.eventos_offline_dispositivo (dispositivo_id, ocorrido_em DESC);

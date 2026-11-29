-- Ajuste necesario para la Gestion de Textos (B-10).
-- El codigo de TextoE usa TEXTOS.ESTADO para la eliminacion logica
-- (0 = dado de baja, 1 = activo) que exigen B-10.3 y B-10.4.
-- Ejecutar una sola vez sobre la base bibliotecalourdes.

ALTER TABLE textos
    ADD COLUMN IF NOT EXISTS estado INTEGER NOT NULL DEFAULT 1;

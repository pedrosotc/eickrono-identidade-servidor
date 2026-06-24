CREATE SEQUENCE IF NOT EXISTS identidade.pessoas_id_central_seq;

ALTER TABLE identidade.pessoas
    ADD COLUMN IF NOT EXISTS pessoa_id_central BIGINT;

UPDATE identidade.pessoas
SET pessoa_id_central = nextval('identidade.pessoas_id_central_seq')
WHERE pessoa_id_central IS NULL;

SELECT setval(
        'identidade.pessoas_id_central_seq',
        GREATEST((SELECT COALESCE(MAX(pessoa_id_central), 0) FROM identidade.pessoas), 1),
        TRUE
);

ALTER TABLE identidade.pessoas
    ALTER COLUMN pessoa_id_central SET DEFAULT nextval('identidade.pessoas_id_central_seq'),
    ALTER COLUMN pessoa_id_central SET NOT NULL;

CREATE UNIQUE INDEX IF NOT EXISTS uk_identidade_pessoas_id_central
    ON identidade.pessoas (pessoa_id_central);

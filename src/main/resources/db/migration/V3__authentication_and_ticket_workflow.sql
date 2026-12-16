ALTER TABLE users
    ADD COLUMN password VARCHAR(60),
    ADD COLUMN active BOOLEAN NOT NULL DEFAULT TRUE,
    ADD COLUMN credential_version BIGINT NOT NULL DEFAULT 0;

-- Account login uses the same normalized email for old and new rows.
-- If two old accounts normalize to the same address, abort the migration.
UPDATE users SET email = LOWER(BTRIM(email)) WHERE email <> LOWER(BTRIM(email));
CREATE UNIQUE INDEX uq_users_email_normalized ON users (LOWER(BTRIM(email)));

UPDATE ticket SET status = 'EM_ATENDIMENTO' WHERE status = 'EM_ANDAMENTO';
UPDATE ticket SET priority = 'ALTA' WHERE priority = 'URGENTE';

-- An old assignment may predate the v2 sector invariant.
UPDATE ticket AS t
SET status = 'ABERTO', technician_id = NULL
FROM category AS c
WHERE c.id = t.category_id
  AND t.status = 'EM_ATENDIMENTO'
  AND NOT EXISTS (
      SELECT 1 FROM users AS u
      WHERE u.id = t.technician_id AND u.user_type = 'TECNICO'
        AND u.department_id = c.department_id
  );

-- Hibernate maps JPA Long primary keys to BIGINT; SERIAL is INTEGER.
ALTER TABLE accounts
    ALTER COLUMN id TYPE BIGINT;

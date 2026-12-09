-- Align the user email column with the JPA entity definition.
ALTER TABLE jhi_user
    ALTER COLUMN email TYPE VARCHAR(254);

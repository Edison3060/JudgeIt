CREATE TABLE failed_migration_probe (
    id INTEGER PRIMARY KEY
);

INSERT INTO failed_migration_probe (id) VALUES (1);

INSERT INTO judgeit_bootstrap (marker_id, schema_revision) VALUES (1, 1);

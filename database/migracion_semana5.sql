-- Ejecutar UNA SOLA VEZ sobre recetas_db YA EXISTENTE (local y luego AWS).
-- No ejecutar schema.sql ni data.sql de nuevo sobre bases con datos.
USE recetas_db;

ALTER TABLE recetas
    ADD COLUMN video_url VARCHAR(500) NULL,
    ADD COLUMN usuario_id BIGINT NULL,
    ADD CONSTRAINT fk_recetas_autor FOREIGN KEY (usuario_id) REFERENCES usuarios(id) ON DELETE SET NULL;

CREATE TABLE IF NOT EXISTS comentarios (
    id BIGINT NOT NULL AUTO_INCREMENT,
    receta_id BIGINT NOT NULL,
    usuario_id BIGINT NOT NULL,
    texto VARCHAR(500) NOT NULL,
    valoracion TINYINT NOT NULL,
    fecha_creacion TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_comentarios_receta (receta_id),
    CONSTRAINT fk_comentarios_receta FOREIGN KEY (receta_id) REFERENCES recetas(id) ON DELETE CASCADE,
    CONSTRAINT fk_comentarios_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios(id) ON DELETE CASCADE,
    CONSTRAINT chk_valoracion CHECK (valoracion BETWEEN 1 AND 5)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Documental (el seed real se aplica via Flyway V2__seed_usuarios.sql al arrancar la app).
-- Credenciales de prueba:
--   admin / admin123  (ROLE_ADMIN)
--   juan  / user123   (ROLE_USER)
INSERT INTO usuarios (username, password, rol) VALUES
    ('admin', '$2b$10$sbQp46C5bOpKphmQwdPxMOHe4D/u2GPdvgsGUS1Vr9rzaZe1VDSc6', 'ADMIN'),
    ('pablito',  '$2b$10$JvN3AQtBXhTrvyJSy16pO.kZ/sDT07l9dqnUX06TwTzyrdpA5/FH.', 'USER');

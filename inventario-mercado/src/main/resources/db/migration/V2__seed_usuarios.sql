-- Password en texto plano (solo para el README, no se usa aqui):
-- admin -> admin123
-- juan  -> user123
INSERT INTO usuarios (username, password, rol) VALUES
    ('admin', '$2b$10$sbQp46C5bOpKphmQwdPxMOHe4D/u2GPdvgsGUS1Vr9rzaZe1VDSc6', 'ADMIN'),
    ('juan',  '$2b$10$JvN3AQtBXhTrvyJSy16pO.kZ/sDT07l9dqnUX06TwTzyrdpA5/FH.', 'USER');

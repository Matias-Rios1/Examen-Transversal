-- Primero tenemos que crear a un usuario con permisos CRUD para poder usar la ventana
CREATE USER IF NOT EXISTS 'alumno_java'@'localhost' IDENTIFIED BY 'duoc2026';

-- Una vez creado el usuario le otorgamos permisos CRUD
GRANT SELECT, INSERT, UPDATE, DELETE ON verde_urbano.* TO 'alumno_java'@'localhost';
-- Este script debe de ejecutarse con un perfil de administrador al igual que el script de verde_urbano

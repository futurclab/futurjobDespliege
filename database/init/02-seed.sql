USE futurclab;

-- Roles usados por el registro y las funciones de la aplicación.
INSERT INTO rol (idRol, Nombre) VALUES
  (1, 'ADMIN'), (2, 'USER'), (3, 'STUDENT'), (4, 'COMPANY');

-- Datos iniciales que ya estaban incluidos en el proyecto original.
INSERT INTO rama (nombre) VALUES
  ('Servicios Socioculturales y a la Comunidad'),
  ('Informatica y Comunicaciones'),
  ('Sanidad');

INSERT INTO ciclo (nombre, Rama_idRama) VALUES
  ('Integracion Social', 1),
  ('Desarrollo de Aplicaciones Multiplataforma', 2),
  ('Cuidados Auxiliares de Enfermeria', 3);

USE futurclab;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS solicitudes, estudiante_habilidad, oferta, perfil_administradores,
  perfil_empresa, perfil_estudiantes, usuario, rol, ciclo, rama, habilidad, centro;
SET FOREIGN_KEY_CHECKS = 1;

-- ---------------------------------------------------------------------
-- TABLAS
-- ---------------------------------------------------------------------
CREATE TABLE centro (
  idCentro INT NOT NULL AUTO_INCREMENT,
  nombre VARCHAR(100) NOT NULL,
  ciudad VARCHAR(100) NOT NULL,
  email_contacto VARCHAR(150) NOT NULL,
  PRIMARY KEY (idCentro),
  UNIQUE KEY nombre_UNIQUE (nombre)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE rama (
  idRama INT NOT NULL AUTO_INCREMENT,
  nombre VARCHAR(100) NOT NULL,
  PRIMARY KEY (idRama),
  UNIQUE KEY nombre_UNIQUE (nombre)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE ciclo (
  idCiclo INT NOT NULL AUTO_INCREMENT,
  nombre VARCHAR(100) NOT NULL,
  Rama_idRama INT NOT NULL,
  PRIMARY KEY (idCiclo),
  UNIQUE KEY nombre_UNIQUE (nombre),
  KEY fk_Ciclo_Rama1_idx (Rama_idRama),
  CONSTRAINT fk_Ciclo_Rama1 FOREIGN KEY (Rama_idRama) REFERENCES rama (idRama)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE habilidad (
  idHabilidad INT NOT NULL AUTO_INCREMENT,
  nombre VARCHAR(100) NOT NULL,
  PRIMARY KEY (idHabilidad),
  UNIQUE KEY nombre_UNIQUE (nombre)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE rol (
  idRol INT NOT NULL AUTO_INCREMENT,
  Nombre VARCHAR(45) NOT NULL,
  PRIMARY KEY (idRol),
  UNIQUE KEY Nombre_UNIQUE (Nombre)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE usuario (
  idUsuario INT NOT NULL AUTO_INCREMENT,
  gmail VARCHAR(90) NOT NULL,
  contrasena VARCHAR(100) NOT NULL,
  activo TINYINT(1) NOT NULL,
  fecha_inscrito DATE NOT NULL,
  Rol_idRol INT NOT NULL,
  bloqueado TINYINT(1) NOT NULL,
  fecha_expiracion_cuenta DATE NOT NULL,
  fecha_expiracion_credenciales DATE NOT NULL,
  nombre_usuario VARCHAR(45) NOT NULL,
  PRIMARY KEY (idUsuario),
  UNIQUE KEY gmail_UNIQUE (gmail),
  UNIQUE KEY nombre_usuario_UNIQUE (nombre_usuario),
  KEY fk_Usuario_Rol1_idx (Rol_idRol),
  CONSTRAINT fk_Usuario_Rol1 FOREIGN KEY (Rol_idRol) REFERENCES rol (idRol)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE perfil_estudiantes (
  idPerfil_Estudiantes INT NOT NULL AUTO_INCREMENT,
  nombre VARCHAR(45) NOT NULL,
  apellido VARCHAR(45) NOT NULL,
  cv_archivo VARCHAR(200) NOT NULL,
  ciudad VARCHAR(45) NOT NULL,
  disponibilidad_horaria VARCHAR(100) NOT NULL,
  presentacion TEXT NOT NULL,
  Usuario_idUsuario INT NOT NULL,
  Ciclo_idCiclo INT NOT NULL,
  Centro_idCentro INT NOT NULL,
  PRIMARY KEY (idPerfil_Estudiantes),
  UNIQUE KEY Usuario_idUsuario_UNIQUE (Usuario_idUsuario),
  KEY fk_Perfil_Estudiantes_Ciclo1_idx (Ciclo_idCiclo),
  KEY fk_Perfil_Estudiantes_Centro1_idx (Centro_idCentro),
  CONSTRAINT fk_Perfil_Estudiantes_Usuario1 FOREIGN KEY (Usuario_idUsuario) REFERENCES usuario (idUsuario),
  CONSTRAINT fk_Perfil_Estudiantes_Ciclo1 FOREIGN KEY (Ciclo_idCiclo) REFERENCES ciclo (idCiclo),
  CONSTRAINT fk_Perfil_Estudiantes_Centro1 FOREIGN KEY (Centro_idCentro) REFERENCES centro (idCentro)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE estudiante_habilidad (
  Habilidad_idHabilidad INT NOT NULL,
  Perfil_Estudiantes_idPerfil_Estudiantes INT NOT NULL,
  PRIMARY KEY (Habilidad_idHabilidad, Perfil_Estudiantes_idPerfil_Estudiantes),
  KEY fk_Estudiante_Habilidad_Perfil_idx (Perfil_Estudiantes_idPerfil_Estudiantes),
  CONSTRAINT fk_Estudiante_Habilidad_Habilidad1 FOREIGN KEY (Habilidad_idHabilidad) REFERENCES habilidad (idHabilidad),
  CONSTRAINT fk_Estudiante_Habilidad_Perfil1 FOREIGN KEY (Perfil_Estudiantes_idPerfil_Estudiantes) REFERENCES perfil_estudiantes (idPerfil_Estudiantes)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE perfil_empresa (
  idPerfil_Empresa INT NOT NULL AUTO_INCREMENT,
  Nombre VARCHAR(45) NOT NULL,
  sector VARCHAR(45) NOT NULL,
  sitio_web VARCHAR(45) NOT NULL,
  ciudad VARCHAR(45) NOT NULL,
  descripcion TEXT NOT NULL,
  cif VARCHAR(15) NOT NULL,
  telefono VARCHAR(45) NOT NULL,
  direccion VARCHAR(45) NOT NULL,
  Usuario_idUsuario INT NOT NULL,
  PRIMARY KEY (idPerfil_Empresa),
  UNIQUE KEY Nombre_UNIQUE (Nombre),
  UNIQUE KEY sitio_web_UNIQUE (sitio_web),
  UNIQUE KEY cif_UNIQUE (cif),
  UNIQUE KEY telefono_UNIQUE (telefono),
  UNIQUE KEY Usuario_idUsuario_UNIQUE (Usuario_idUsuario),
  CONSTRAINT fk_Perfil_Empresa_Usuario FOREIGN KEY (Usuario_idUsuario) REFERENCES usuario (idUsuario)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE oferta (
  idOferta INT NOT NULL AUTO_INCREMENT,
  titulo VARCHAR(100) NOT NULL,
  descripcion TEXT NOT NULL,
  tarea TEXT NOT NULL,
  requisito TEXT NOT NULL,
  ciudad VARCHAR(45) NOT NULL,
  remuneracion TINYINT(1) NOT NULL,
  fecha_publicacion DATE NOT NULL,
  horario VARCHAR(50) NOT NULL,
  estado VARCHAR(45) NOT NULL,
  estado_moredacion VARCHAR(45) NOT NULL,
  Rama_idRama INT NOT NULL,
  Perfil_Empresa_idPerfil_Empresa INT NOT NULL,
  salario DECIMAL(8,2) NULL,
  PRIMARY KEY (idOferta),
  KEY fk_Oferta_Rama1_idx (Rama_idRama),
  KEY fk_Oferta_Perfil_Empresa1_idx (Perfil_Empresa_idPerfil_Empresa),
  CONSTRAINT fk_Oferta_Rama1 FOREIGN KEY (Rama_idRama) REFERENCES rama (idRama),
  CONSTRAINT fk_Oferta_Perfil_Empresa1 FOREIGN KEY (Perfil_Empresa_idPerfil_Empresa) REFERENCES perfil_empresa (idPerfil_Empresa)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE perfil_administradores (
  idPerfil_Administradores INT NOT NULL AUTO_INCREMENT,
  nombre VARCHAR(45) NOT NULL,
  apellido VARCHAR(45) NOT NULL,
  Usuario_idUsuario INT NOT NULL,
  PRIMARY KEY (idPerfil_Administradores),
  UNIQUE KEY Usuario_idUsuario_UNIQUE (Usuario_idUsuario),
  CONSTRAINT fk_Perfil_Administradores_Usuario1 FOREIGN KEY (Usuario_idUsuario) REFERENCES usuario (idUsuario)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE solicitudes (
  idSolicitud INT NOT NULL AUTO_INCREMENT,
  fecha_solicitud DATE NOT NULL,
  estado VARCHAR(45) NOT NULL,
  mensaje TEXT NOT NULL,
  Oferta_idOferta INT NOT NULL,
  Perfil_Estudiantes_idPerfil_Estudiantes INT NOT NULL,
  PRIMARY KEY (idSolicitud),
  KEY fk_Solicitudes_Oferta1_idx (Oferta_idOferta),
  KEY fk_Solicitudes_Perfil_Estudiantes1_idx (Perfil_Estudiantes_idPerfil_Estudiantes),
  CONSTRAINT fk_Solicitudes_Oferta1 FOREIGN KEY (Oferta_idOferta) REFERENCES oferta (idOferta),
  CONSTRAINT fk_Solicitudes_Perfil_Estudiantes1 FOREIGN KEY (Perfil_Estudiantes_idPerfil_Estudiantes) REFERENCES perfil_estudiantes (idPerfil_Estudiantes)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

package org.vedruna.futurjob.persistance.exception;

/**
 * Excepción lanzada cuando se intenta crear un recurso que ya existe y cuyo campo debe ser único
 * (por ejemplo, un username o un email repetido). Se traduce en una respuesta 409.
 */
public class DuplicateResourceException extends RuntimeException {

  /**
   * Crea la excepción indicando qué campo está duplicado.
   *
   * @param resource nombre del recurso (por ejemplo "Usuario").
   * @param field campo único que se repite (por ejemplo "username").
   * @param value valor duplicado.
   */
  public DuplicateResourceException(String resource, String field, String value) {
    super(resource + " con " + field + " '" + value + "' ya existe");
  }
}

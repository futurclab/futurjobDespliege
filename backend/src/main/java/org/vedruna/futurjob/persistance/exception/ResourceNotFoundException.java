package org.vedruna.futurjob.persistance.exception;

import java.util.NoSuchElementException;

/**
 * Excepción lanzada cuando un recurso (entidad) solicitado no existe en la base de datos.
 *
 * <p>Extiende {@link NoSuchElementException}, la excepción estándar de Java para "elemento no
 * encontrado". El {@code HandlerExceptionController} la convierte en una respuesta 404.
 */
public class ResourceNotFoundException extends NoSuchElementException {

  /**
   * Crea la excepción con un mensaje libre.
   *
   * @param message descripción del problema.
   */
  public ResourceNotFoundException(String message) {
    super(message);
  }

  /**
   * Crea la excepción indicando qué recurso y qué id no se han encontrado.
   *
   * @param resource nombre del recurso (por ejemplo "Centro").
   * @param id identificador buscado.
   */
  public ResourceNotFoundException(String resource, Object id) {
    super(resource + " con id " + id + " no encontrado");
  }
}

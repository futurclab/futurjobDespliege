package org.vedruna.futurjob.persistance.exception;

/**
 * Excepción lanzada cuando el refresh token recibido no es válido, ha expirado o no pertenece al
 * usuario. Se traduce en una respuesta 401.
 */
public class InvalidRefreshTokenException extends RuntimeException {

  /**
   * Crea la excepción con el motivo del fallo.
   *
   * @param message motivo por el que el token no es válido.
   */
  public InvalidRefreshTokenException(String message) {
    super(message);
  }

  /**
   * Crea la excepción conservando la causa original.
   *
   * @param message motivo por el que el token no es válido.
   * @param cause excepción original (por ejemplo, un {@code JwtException}).
   */
  public InvalidRefreshTokenException(String message, Throwable cause) {
    super(message, cause);
  }
}

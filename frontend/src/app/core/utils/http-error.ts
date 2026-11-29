export function mensajeHttp(error: unknown, porDefecto: string): string {
  if (!error || typeof error !== 'object') return porDefecto;
  const respuesta = error as {
    error?: { message?: string; detail?: string; error?: string } | string;
    message?: string;
  };
  if (typeof respuesta.error === 'string' && respuesta.error.trim()) {
    return respuesta.error;
  }
  if (respuesta.error && typeof respuesta.error === 'object') {
    const mensaje = respuesta.error.message || respuesta.error.detail || respuesta.error.error;
    if (mensaje && mensaje.trim() && mensaje !== 'Bad Request') return mensaje;
  }
  if (respuesta.message && respuesta.message.trim()) return respuesta.message;
  return porDefecto;
}

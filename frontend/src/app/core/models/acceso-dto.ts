export interface AccesoDTO {
  codper?: number;       // Opcional en modificación (B-4.6), necesario en asignación (B-4.5)
  login: string;
  passwd: string;
  repetirPasswd: string;
}

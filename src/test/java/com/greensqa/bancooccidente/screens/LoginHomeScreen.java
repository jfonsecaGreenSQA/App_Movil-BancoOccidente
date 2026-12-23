package com.greensqa.bancooccidente.screens;

import java.time.Duration;

/**
 * Entrada al login (v5.39.0+). Tiene dos variantes:
 * <ul>
 *   <li>Bienvenida: "¡Bienvenid@ a Banca Móvil Occidente!" con "Ingresa con tu contraseña".</li>
 *   <li>Usuario recordado: "¡Hola, NOMBRE!" con "Ingresar con mi contraseña" y "Olvidar usuario".
 *       La app recuerda el último documento autenticado, por eso no vuelve a pedirlo.</li>
 * </ul>
 */
public interface LoginHomeScreen {

    /** Cualquiera de las dos variantes visible. */
    boolean estaVisible(Duration espera);

    /** Consulta inmediata: la app muestra un usuario recordado. */
    boolean hayUsuarioRecordado();

    /** "Olvidar usuario" → confirma en el modal "Remover usuario" → vuelve a la bienvenida. */
    void olvidarUsuario();

    /** Desde la bienvenida: "Ingresa con tu contraseña" → pantalla de tipo de documento. */
    void ingresarConContrasena();
}

package io.univalle.guardianes_demo.input;

/**
 * Entrada opcional por movimientos corporales. El módulo core solo conoce esta interfaz;
 * la implementación real (CameraX + ML Kit) vive en el módulo android.
 */
public interface GestureInput {

    enum Estado { NO_DISPONIBLE, PERMISO_DENEGADO, INACTIVO, INICIANDO, ACTIVO, ERROR }

    Estado estado();

    /** Texto breve para mostrar al estudiante (por ejemplo, "Permiso de cámara denegado"). */
    String mensajeEstado();

    /** Solicita el permiso si hace falta y arranca la cámara. Puede completarse de forma asíncrona. */
    void activar();

    /** Libera la cámara y detiene el análisis. */
    void desactivar();

    /** Última lectura de las manos; seguro para llamar desde el hilo de render. */
    ControlManos controlActual();
}

package io.univalle.guardianes_demo.android.camera;

import android.Manifest;
import android.app.Activity;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.SystemClock;

import androidx.lifecycle.LifecycleOwner;

import io.univalle.guardianes_demo.input.ControlManos;
import io.univalle.guardianes_demo.input.GestureInput;

/**
 * Implementación Android de GestureInput: permiso de cámara, CameraX y ML Kit.
 * El juego funciona igual si no hay cámara, si el permiso se deniega o si ocurre un error.
 */
public final class AndroidGestureInput implements GestureInput, PoseDetectionManager.Receptor {
    public static final int CODIGO_PERMISO_CAMARA = 4118;
    private static final long CADUCIDAD_MS = 700L;

    private final Activity actividad;
    private final LifecycleOwner propietario;
    private final CameraManager camara;
    private PoseDetectionManager pose;

    private volatile Estado estado = Estado.INACTIVO;
    private volatile String mensaje = "Cámara desactivada.";
    private volatile ControlManos ultimo = ControlManos.AUSENTE;
    private volatile long ultimaMarca;
    private boolean deseaActiva;

    public AndroidGestureInput(Activity actividad, LifecycleOwner propietario) {
        this.actividad = actividad;
        this.propietario = propietario;
        this.camara = new CameraManager(actividad);
        if (!actividad.getPackageManager().hasSystemFeature(PackageManager.FEATURE_CAMERA_ANY)) {
            estado = Estado.NO_DISPONIBLE;
            mensaje = "Este dispositivo no tiene cámara. Usa los botones.";
        }
    }

    @Override public Estado estado() { return estado; }

    @Override public String mensajeEstado() { return mensaje; }

    @Override
    public ControlManos controlActual() {
        if (estado != Estado.ACTIVO) return ControlManos.AUSENTE;
        if (SystemClock.elapsedRealtime() - ultimaMarca > CADUCIDAD_MS) return ControlManos.AUSENTE;
        return ultimo;
    }

    // ---------------- Activación (se puede llamar desde el hilo de render) ----------------
    @Override
    public void activar() {
        actividad.runOnUiThread(this::activarEnHiloPrincipal);
    }

    private void activarEnHiloPrincipal() {
        if (estado == Estado.NO_DISPONIBLE || estado == Estado.ACTIVO || estado == Estado.INICIANDO) return;
        deseaActiva = true;
        if (Build.VERSION.SDK_INT >= 23
                && actividad.checkSelfPermission(Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            estado = Estado.INICIANDO;
            mensaje = "Esperando permiso de cámara…";
            actividad.requestPermissions(new String[]{Manifest.permission.CAMERA}, CODIGO_PERMISO_CAMARA);
            return;
        }
        iniciarCamara();
    }

    /** Llamado por AndroidLauncher.onRequestPermissionsResult. */
    public void alResultadoPermiso(int codigo, int[] resultados) {
        if (codigo != CODIGO_PERMISO_CAMARA) return;
        boolean concedido = resultados.length > 0 && resultados[0] == PackageManager.PERMISSION_GRANTED;
        if (concedido && deseaActiva) {
            estado = Estado.INACTIVO;
            iniciarCamara();
        } else {
            estado = Estado.PERMISO_DENEGADO;
            mensaje = "Permiso de cámara denegado. Puedes jugar con los botones o activarlo en Ajustes del sistema.";
            deseaActiva = false;
        }
    }

    private void iniciarCamara() {
        estado = Estado.INICIANDO;
        mensaje = "Iniciando cámara…";
        if (pose == null) pose = new PoseDetectionManager(this);
        pose.reiniciar();
        camara.iniciar(propietario, pose, pose.ejecutor(), new CameraManager.Receptor() {
            @Override
            public void alIniciar(boolean frontal) {
                pose.establecerEspejo(frontal);
                ultimaMarca = SystemClock.elapsedRealtime();
                if (deseaActiva) {
                    estado = Estado.ACTIVO;
                    mensaje = frontal ? "Cámara frontal activa." : "Cámara trasera activa.";
                } else {
                    camara.detener();
                    estado = Estado.INACTIVO;
                }
            }

            @Override
            public void alFallar(String texto) {
                estado = Estado.ERROR;
                mensaje = texto;
            }
        });
    }

    /** Libera la cámara. Seguro para llamarse varias veces y desde cualquier hilo. */
    @Override
    public void desactivar() {
        actividad.runOnUiThread(this::liberarEnHiloPrincipal);
    }

    private void liberarEnHiloPrincipal() {
        deseaActiva = false;
        camara.detener();
        ultimo = ControlManos.AUSENTE;
        if (estado == Estado.ACTIVO || estado == Estado.INICIANDO || estado == Estado.ERROR) {
            estado = Estado.INACTIVO;
            mensaje = "Cámara desactivada.";
        }
    }

    /** Liberación completa al destruir la actividad (cierra el detector y su hilo). */
    public void cerrar() {
        deseaActiva = false;
        camara.detener();
        if (pose != null) {
            pose.cerrar();
            pose = null;
        }
        estado = Estado.INACTIVO;
    }

    // ---------------- Resultados del detector (hilo de análisis) ----------------
    @Override
    public void alResultado(ControlManos control) {
        ultimo = control;
        ultimaMarca = SystemClock.elapsedRealtime();
    }

    @Override
    public void alError(String texto) {
        estado = Estado.ERROR;
        mensaje = texto;
    }
}

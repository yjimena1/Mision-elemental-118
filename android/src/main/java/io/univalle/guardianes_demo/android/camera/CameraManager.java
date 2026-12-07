package io.univalle.guardianes_demo.android.camera;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import androidx.camera.core.CameraSelector;
import androidx.camera.core.ImageAnalysis;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.lifecycle.LifecycleOwner;

import com.google.common.util.concurrent.ListenableFuture;

import java.util.concurrent.Executor;

/**
 * Enlaza y libera CameraX. Solo usa análisis de imágenes (no hay vista previa): el video no se muestra,
 * no se guarda y no sale del dispositivo. Todos los métodos deben llamarse desde el hilo principal.
 */
public final class CameraManager {

    public interface Receptor {
        /** @param frontal true si se usa la cámara frontal (se aplica efecto espejo). */
        void alIniciar(boolean frontal);

        void alFallar(String mensaje);
    }

    private final Context contexto;
    private final Handler manejadorPrincipal = new Handler(Looper.getMainLooper());
    private final Executor ejecutorPrincipal = manejadorPrincipal::post;
    private ProcessCameraProvider proveedor;
    private ImageAnalysis analisis;
    private boolean solicitudActiva;

    public CameraManager(Context contexto) {
        this.contexto = contexto.getApplicationContext();
    }

    public void iniciar(final LifecycleOwner propietario, final ImageAnalysis.Analyzer analizador,
                        final Executor ejecutorAnalisis, final Receptor receptor) {
        if (solicitudActiva) return;
        solicitudActiva = true;
        final ListenableFuture<ProcessCameraProvider> futuro = ProcessCameraProvider.getInstance(contexto);
        futuro.addListener(() -> {
            try {
                proveedor = futuro.get();
                proveedor.unbindAll();
                // KEEP_ONLY_LATEST: si el análisis va lento, se descartan fotogramas antiguos y no se bloquea la cámara.
                analisis = new ImageAnalysis.Builder()
                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                        .build();
                analisis.setAnalyzer(ejecutorAnalisis, analizador);
                boolean frontal = proveedor.hasCamera(CameraSelector.DEFAULT_FRONT_CAMERA);
                CameraSelector selector = frontal ? CameraSelector.DEFAULT_FRONT_CAMERA : CameraSelector.DEFAULT_BACK_CAMERA;
                proveedor.bindToLifecycle(propietario, selector, analisis);
                receptor.alIniciar(frontal);
            } catch (Exception e) {
                receptor.alFallar("No se pudo abrir la cámara: " + e.getMessage());
            } finally {
                solicitudActiva = false;
            }
        }, ejecutorPrincipal);
    }

    /** Libera la cámara: desvincula los casos de uso y quita el analizador. */
    public void detener() {
        if (analisis != null) {
            analisis.clearAnalyzer();
            analisis = null;
        }
        if (proveedor != null) proveedor.unbindAll();
    }
}

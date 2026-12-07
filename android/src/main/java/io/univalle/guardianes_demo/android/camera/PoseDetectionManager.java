package io.univalle.guardianes_demo.android.camera;

import android.graphics.PointF;
import android.media.Image;

import androidx.annotation.NonNull;
import androidx.annotation.OptIn;
import androidx.camera.core.ExperimentalGetImage;
import androidx.camera.core.ImageAnalysis;
import androidx.camera.core.ImageProxy;

import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.pose.Pose;
import com.google.mlkit.vision.pose.PoseDetection;
import com.google.mlkit.vision.pose.PoseDetector;
import com.google.mlkit.vision.pose.PoseLandmark;
import com.google.mlkit.vision.pose.defaults.PoseDetectorOptions;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import io.univalle.guardianes_demo.input.ControlManos;
import io.univalle.guardianes_demo.input.ConvertidorPostura;
import io.univalle.guardianes_demo.input.PuntoCorporal;

/**
 * Analiza cada fotograma de CameraX con ML Kit Pose Detection (modo STREAM) fuera del hilo principal.
 * Usa solo hombros, codos y muñecas, corrige la rotación de la imagen y el efecto espejo, y entrega
 * un ControlManos calculado por ConvertidorPostura (Java puro). Siempre cierra el ImageProxy al terminar.
 */
public final class PoseDetectionManager implements ImageAnalysis.Analyzer {

    /** Receptor de resultados; se invoca desde el hilo de análisis, nunca desde el hilo principal. */
    public interface Receptor {
        void alResultado(ControlManos control);

        void alError(String mensaje);
    }

    private final PoseDetector detector;
    private final ExecutorService ejecutor = Executors.newSingleThreadExecutor();
    private final ConvertidorPostura convertidor = new ConvertidorPostura();
    private final Receptor receptor;
    private volatile boolean espejo = true;
    private volatile boolean cerrado;
    private int fallosSeguidos;

    public PoseDetectionManager(Receptor receptor) {
        this.receptor = receptor;
        PoseDetectorOptions opciones = new PoseDetectorOptions.Builder()
                .setDetectorMode(PoseDetectorOptions.STREAM_MODE)
                .build();
        detector = PoseDetection.getClient(opciones);
    }

    public ExecutorService ejecutor() { return ejecutor; }

    /** true para la cámara frontal: la imagen se refleja horizontalmente para que se comporte como un espejo. */
    public void establecerEspejo(boolean espejo) { this.espejo = espejo; }

    public void reiniciar() {
        convertidor.reiniciar();
        fallosSeguidos = 0;
    }

    @OptIn(markerClass = ExperimentalGetImage.class)
    @Override
    public void analyze(@NonNull ImageProxy imagen) {
        if (cerrado) {
            imagen.close();
            return;
        }
        try {
            Image media = imagen.getImage();
            if (media == null) {
                imagen.close();
                return;
            }
            final int rotacion = imagen.getImageInfo().getRotationDegrees();
            // Las coordenadas de ML Kit están en la imagen ya girada en vertical: se intercambian ancho y alto si hay giro de 90° o 270°.
            final boolean girada = rotacion == 90 || rotacion == 270;
            final float ancho = girada ? imagen.getHeight() : imagen.getWidth();
            final float alto = girada ? imagen.getWidth() : imagen.getHeight();
            InputImage entrada = InputImage.fromMediaImage(media, rotacion);
            detector.process(entrada)
                    .addOnSuccessListener(ejecutor, pose -> {
                        fallosSeguidos = 0;
                        receptor.alResultado(convertir(pose, ancho, alto));
                    })
                    .addOnFailureListener(ejecutor, e -> {
                        fallosSeguidos++;
                        receptor.alResultado(ControlManos.AUSENTE);
                        if (fallosSeguidos >= 10) receptor.alError("El detector de postura falló varias veces: " + e.getMessage());
                    })
                    // El ImageProxy se cierra siempre, con éxito o con error, para que CameraX entregue el siguiente fotograma.
                    .addOnCompleteListener(ejecutor, tarea -> imagen.close());
        } catch (RuntimeException e) {
            imagen.close();
            receptor.alError("No se pudo analizar el fotograma: " + e.getMessage());
        }
    }

    private ControlManos convertir(Pose pose, float ancho, float alto) {
        return convertidor.convertir(
                punto(pose, PoseLandmark.LEFT_SHOULDER, ancho, alto),
                punto(pose, PoseLandmark.RIGHT_SHOULDER, ancho, alto),
                punto(pose, PoseLandmark.LEFT_ELBOW, ancho, alto),
                punto(pose, PoseLandmark.RIGHT_ELBOW, ancho, alto),
                punto(pose, PoseLandmark.LEFT_WRIST, ancho, alto),
                punto(pose, PoseLandmark.RIGHT_WRIST, ancho, alto));
    }

    private PuntoCorporal punto(Pose pose, int tipo, float ancho, float alto) {
        PoseLandmark marca = pose.getPoseLandmark(tipo);
        if (marca == null) return null;
        PointF p = marca.getPosition();
        float x = p.x / ancho;
        float y = p.y / alto;
        if (espejo) x = 1f - x;
        return new PuntoCorporal(x, y, marca.getInFrameLikelihood());
    }

    /** Libera el detector y el hilo de análisis. Después de cerrar no se aceptan más fotogramas. */
    public void cerrar() {
        cerrado = true;
        detector.close();
        ejecutor.shutdown();
    }
}

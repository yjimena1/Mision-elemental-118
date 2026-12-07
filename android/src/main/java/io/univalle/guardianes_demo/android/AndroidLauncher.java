package io.univalle.guardianes_demo.android;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.lifecycle.Lifecycle;
import androidx.lifecycle.LifecycleOwner;

import com.badlogic.gdx.backends.android.AndroidApplication;
import com.badlogic.gdx.backends.android.AndroidApplicationConfiguration;

import io.univalle.guardianes_demo.Main;
import io.univalle.guardianes_demo.android.camera.AndroidGestureInput;
import io.univalle.guardianes_demo.android.lifecycle.CicloVidaActividad;

/**
 * Lanza el juego en Android. Conecta la entrada corporal opcional (CameraX + ML Kit) y garantiza
 * que la cámara se libere al pausar o cerrar la aplicación.
 */
public class AndroidLauncher extends AndroidApplication implements LifecycleOwner {
    private final CicloVidaActividad cicloVida = new CicloVidaActividad();
    private AndroidGestureInput gestos;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        cicloVida.alCrear();
        gestos = new AndroidGestureInput(this, this);
        AndroidApplicationConfiguration configuration = new AndroidApplicationConfiguration();
        configuration.useImmersiveMode = true;
        configuration.useAccelerometer = false;
        configuration.useCompass = false;
        initialize(new Main(gestos), configuration);
    }

    @NonNull
    @Override
    public Lifecycle getLifecycle() { return cicloVida.getLifecycle(); }

    @Override
    protected void onResume() {
        super.onResume();
        cicloVida.alReanudar();
    }

    @Override
    protected void onPause() {
        // Se baja el ciclo de vida y se libera la cámara antes de pausar la actividad.
        cicloVida.alPausar();
        if (gestos != null) gestos.desactivar();
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        cicloVida.alDestruir();
        if (gestos != null) gestos.cerrar();
        super.onDestroy();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (gestos != null) gestos.alResultadoPermiso(requestCode, grantResults);
    }
}

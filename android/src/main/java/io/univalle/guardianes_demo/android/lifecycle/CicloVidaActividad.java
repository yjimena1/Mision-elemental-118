package io.univalle.guardianes_demo.android.lifecycle;

import androidx.annotation.NonNull;
import androidx.lifecycle.Lifecycle;
import androidx.lifecycle.LifecycleOwner;
import androidx.lifecycle.LifecycleRegistry;

/**
 * La actividad de LibGDX (AndroidApplication) no es un LifecycleOwner, pero CameraX necesita uno.
 * Esta clase mantiene un LifecycleRegistry sincronizado con el ciclo de vida real de la actividad.
 * Al pausar se baja a CREATED, de modo que CameraX cierra la cámara automáticamente.
 */
public final class CicloVidaActividad implements LifecycleOwner {
    private final LifecycleRegistry registro = new LifecycleRegistry(this);

    @NonNull
    @Override
    public Lifecycle getLifecycle() { return registro; }

    public void alCrear() { registro.setCurrentState(Lifecycle.State.CREATED); }

    public void alReanudar() { registro.setCurrentState(Lifecycle.State.RESUMED); }

    public void alPausar() { registro.setCurrentState(Lifecycle.State.CREATED); }

    public void alDestruir() { registro.setCurrentState(Lifecycle.State.DESTROYED); }
}

package io.univalle.guardianes_demo.audio;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.utils.Disposable;

import java.util.HashMap;
import java.util.Map;

/** Música y efectos con volúmenes independientes. Si el dispositivo no tiene audio, el juego sigue funcionando. */
public final class GestorAudio implements Disposable {
    private final Map<String, Sound> efectos = new HashMap<>();
    private Music musica;
    private float volumenMusica = 0.6f;
    private float volumenEfectos = 0.8f;

    public GestorAudio(float volumenMusica, float volumenEfectos) {
        this.volumenMusica = volumenMusica;
        this.volumenEfectos = volumenEfectos;
        try {
            for (String nombre : new String[]{"toque", "acierto", "error", "moneda", "salto", "descubrir", "victoria"}) {
                efectos.put(nombre, Gdx.audio.newSound(Gdx.files.internal("sounds/" + nombre + ".wav")));
            }
            musica = Gdx.audio.newMusic(Gdx.files.internal("music/musica.wav"));
            musica.setLooping(true);
            musica.setVolume(volumenMusica * 0.5f);
        } catch (RuntimeException e) {
            Gdx.app.error("Audio", "No se pudo inicializar el audio: " + e.getMessage());
            musica = null;
        }
    }

    public void efecto(String nombre) {
        Sound s = efectos.get(nombre);
        if (s != null && volumenEfectos > 0.01f) s.play(volumenEfectos);
    }

    public void iniciarMusica() {
        if (musica != null && !musica.isPlaying()) musica.play();
    }

    public void pausarMusica() {
        if (musica != null && musica.isPlaying()) musica.pause();
    }

    public void establecerVolumenes(float musicaVol, float efectosVol) {
        volumenMusica = musicaVol;
        volumenEfectos = efectosVol;
        if (musica != null) musica.setVolume(volumenMusica * 0.5f);
    }

    public float volumenMusica() { return volumenMusica; }

    public float volumenEfectos() { return volumenEfectos; }

    @Override
    public void dispose() {
        for (Sound s : efectos.values()) s.dispose();
        efectos.clear();
        if (musica != null) musica.dispose();
    }
}

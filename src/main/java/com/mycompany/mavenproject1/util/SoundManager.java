package com.mycompany.mavenproject1.util;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.SourceDataLine;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Gerenciador de Efeitos Sonoros Retrô (8-bit) sintetizados via Java Sound API.
 * Não requer arquivos externos de áudio.
 */
public class SoundManager {

    private static final float SAMPLE_RATE = 22050f;
    private static volatile boolean muted = false;

    private static final ExecutorService audioExecutor = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "SoundManager-Thread");
        t.setDaemon(true);
        return t;
    });

    public static boolean isMuted() {
        return muted;
    }

    public static void setMuted(boolean m) {
        muted = m;
    }

    public static boolean toggleMute() {
        muted = !muted;
        return muted;
    }

    public static void playIngrediente() {
        tocarSequencia(new int[][]{{660, 45, 35}});
    }

    public static void playSucesso() {
        tocarSequencia(new int[][]{{988, 70, 45}, {1319, 130, 45}});
    }

    public static void playErro() {
        tocarSequencia(new int[][]{{180, 110, 50}, {130, 150, 45}});
    }

    public static void playClienteSaiu() {
        tocarSequencia(new int[][]{{440, 80, 40}, {294, 140, 40}});
    }

    public static void playTicTac() {
        tocarSequencia(new int[][]{{880, 25, 22}});
    }

    public static void playVitoria() {
        tocarSequencia(new int[][]{
                {523, 90, 45},
                {659, 90, 45},
                {784, 90, 45},
                {1046, 220, 50}
        });
    }

    public static void playDerrota() {
        tocarSequencia(new int[][]{
                {392, 130, 45},
                {349, 130, 45},
                {294, 240, 45}
        });
    }

    /**
     * Cada nota em notas é {frequenciaHz, duracaoMs, volume0a100}.
     */
    private static void tocarSequencia(int[][] notas) {
        if (muted) return;
        audioExecutor.submit(() -> {
            if (muted) return;
            AudioFormat af = new AudioFormat(SAMPLE_RATE, 8, 1, true, false);
            try (SourceDataLine sdl = AudioSystem.getSourceDataLine(af)) {
                sdl.open(af);
                sdl.start();
                for (int[] nota : notas) {
                    if (muted) break;
                    escreverTom(sdl, nota[0], nota[1], nota[2]);
                }
                sdl.drain();
                sdl.stop();
            } catch (Exception ignored) {
                // Ignora silenciosamente se não houver dispositivo de áudio disponível
            }
        });
    }

    private static void escreverTom(SourceDataLine sdl, int hz, int msecs, int volumePercent) {
        int numSamples = (int) (msecs * SAMPLE_RATE / 1000.0);
        if (numSamples <= 0) return;

        byte[] buf = new byte[numSamples];
        double amplitude = 127.0 * (Math.max(0, Math.min(100, volumePercent)) / 100.0);
        int fadeSamples = Math.min(numSamples / 5, (int) (SAMPLE_RATE * 0.008));

        for (int i = 0; i < numSamples; i++) {
            double angle = i / (SAMPLE_RATE / hz) * 2.0 * Math.PI;
            // Onda quadrada suavizada para timbre retrô 8-bit
            double wave = Math.sin(angle) >= 0 ? 0.75 : -0.75;
            double envelope = 1.0;
            if (i < fadeSamples) {
                envelope = (double) i / fadeSamples;
            } else if (i > numSamples - fadeSamples) {
                envelope = (double) (numSamples - i) / fadeSamples;
            }
            buf[i] = (byte) (wave * amplitude * envelope);
        }
        sdl.write(buf, 0, buf.length);
    }
}

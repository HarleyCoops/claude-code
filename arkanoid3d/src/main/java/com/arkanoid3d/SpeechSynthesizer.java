package com.arkanoid3d;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingQueue;

/**
 * Speech synthesizer for Arkanoid 3D game.
 * Provides text-to-speech functionality using platform-native tools
 * or fallback implementations.
 */
public class SpeechSynthesizer {

    private ExecutorService executor;
    private LinkedBlockingQueue<String> speechQueue;
    private SpeechEngine engine;
    private volatile boolean running;

    public SpeechSynthesizer() {
        this.executor = Executors.newSingleThreadExecutor();
        this.speechQueue = new LinkedBlockingQueue<>();
        this.running = true;

        // Detect available speech engine
        this.engine = detectSpeechEngine();

        // Start speech processing thread
        startSpeechProcessor();

        System.out.println("Speech Synthesizer initialized with engine: " + engine.getName());
    }

    /**
     * Speaks the given text asynchronously.
     * Messages are queued and processed in order.
     */
    public void speak(String text) {
        if (text != null && !text.isEmpty()) {
            speechQueue.offer(text);
        }
    }

    /**
     * Speaks the given text immediately, clearing the queue.
     */
    public void speakImmediate(String text) {
        speechQueue.clear();
        speak(text);
    }

    private void startSpeechProcessor() {
        executor.submit(() -> {
            while (running) {
                try {
                    String text = speechQueue.take();
                    engine.speak(text);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                } catch (Exception e) {
                    System.err.println("Speech error: " + e.getMessage());
                }
            }
        });
    }

    private SpeechEngine detectSpeechEngine() {
        String os = System.getProperty("os.name").toLowerCase();

        // Try platform-specific engines
        if (os.contains("linux")) {
            // Try espeak first (most common on Linux)
            if (isCommandAvailable("espeak")) {
                return new EspeakEngine();
            }
            // Try festival
            if (isCommandAvailable("festival")) {
                return new FestivalEngine();
            }
            // Try spd-say (speech-dispatcher)
            if (isCommandAvailable("spd-say")) {
                return new SpdSayEngine();
            }
        } else if (os.contains("mac")) {
            // macOS has built-in 'say' command
            if (isCommandAvailable("say")) {
                return new MacSayEngine();
            }
        } else if (os.contains("windows")) {
            // Windows PowerShell has built-in TTS
            return new WindowsSpeechEngine();
        }

        // Fallback to console output
        System.out.println("No TTS engine found. Speech will be printed to console.");
        return new ConsoleSpeechEngine();
    }

    private boolean isCommandAvailable(String command) {
        try {
            ProcessBuilder pb = new ProcessBuilder("which", command);
            Process process = pb.start();
            int exitCode = process.waitFor();
            return exitCode == 0;
        } catch (Exception e) {
            return false;
        }
    }

    public void shutdown() {
        running = false;
        executor.shutdownNow();
    }

    // Speech Engine Interface
    private interface SpeechEngine {
        void speak(String text) throws Exception;
        String getName();
    }

    // Linux espeak engine
    private static class EspeakEngine implements SpeechEngine {
        @Override
        public void speak(String text) throws Exception {
            ProcessBuilder pb = new ProcessBuilder(
                "espeak",
                "-v", "en",
                "-s", "150",  // Speed
                "-p", "50",   // Pitch
                text
            );
            pb.redirectErrorStream(true);
            Process process = pb.start();
            process.waitFor();
        }

        @Override
        public String getName() {
            return "espeak";
        }
    }

    // Linux festival engine
    private static class FestivalEngine implements SpeechEngine {
        @Override
        public void speak(String text) throws Exception {
            ProcessBuilder pb = new ProcessBuilder(
                "bash", "-c",
                "echo \"" + text.replace("\"", "\\\"") + "\" | festival --tts"
            );
            pb.redirectErrorStream(true);
            Process process = pb.start();
            process.waitFor();
        }

        @Override
        public String getName() {
            return "festival";
        }
    }

    // Linux speech-dispatcher engine
    private static class SpdSayEngine implements SpeechEngine {
        @Override
        public void speak(String text) throws Exception {
            ProcessBuilder pb = new ProcessBuilder(
                "spd-say",
                "-w",  // Wait until finished
                text
            );
            pb.redirectErrorStream(true);
            Process process = pb.start();
            process.waitFor();
        }

        @Override
        public String getName() {
            return "spd-say";
        }
    }

    // macOS say command
    private static class MacSayEngine implements SpeechEngine {
        @Override
        public void speak(String text) throws Exception {
            ProcessBuilder pb = new ProcessBuilder(
                "say",
                "-v", "Alex",
                "-r", "180",
                text
            );
            pb.redirectErrorStream(true);
            Process process = pb.start();
            process.waitFor();
        }

        @Override
        public String getName() {
            return "macOS say";
        }
    }

    // Windows PowerShell TTS
    private static class WindowsSpeechEngine implements SpeechEngine {
        @Override
        public void speak(String text) throws Exception {
            String escapedText = text.replace("'", "''");
            ProcessBuilder pb = new ProcessBuilder(
                "powershell",
                "-Command",
                "Add-Type -AssemblyName System.Speech; " +
                "$synth = New-Object System.Speech.Synthesis.SpeechSynthesizer; " +
                "$synth.Rate = 1; " +
                "$synth.Speak('" + escapedText + "')"
            );
            pb.redirectErrorStream(true);
            Process process = pb.start();
            process.waitFor();
        }

        @Override
        public String getName() {
            return "Windows SAPI";
        }
    }

    // Fallback console engine (just prints the text)
    private static class ConsoleSpeechEngine implements SpeechEngine {
        @Override
        public void speak(String text) {
            System.out.println("[SPEECH] " + text);
        }

        @Override
        public String getName() {
            return "Console (fallback)";
        }
    }
}

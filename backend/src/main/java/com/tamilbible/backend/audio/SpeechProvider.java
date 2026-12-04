package com.tamilbible.backend.audio;

/**
 * Provider abstraction for Tamil AI Text-to-Speech services
 * (e.g., Sarvam AI, ElevenLabs, Azure AI Speech, Google Cloud TTS).
 * API keys are configured strictly on the backend, never in the Android APK.
 */
public interface SpeechProvider {
    record GeneratedSpeech(byte[] audioBytes, long durationMs, String format) {}

    GeneratedSpeech synthesize(String text, String voiceId, float speed, String format);
}

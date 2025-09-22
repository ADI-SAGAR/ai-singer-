package com.adi.songsinger.service;

import io.github.cdimascio.dotenv.Dotenv;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;

@Service
public class GeminiService {

    private final WebClient webClient;
    private final String apiKey;
    private static final String GEMINI_TEXT_ENDPOINT =
            "https://generativelanguage.googleapis.com/v1beta/models/gemini-1.5-flash:generateContent";

    public GeminiService() {
        // Load from environment or .env
        Dotenv dotenv = Dotenv.configure().ignoreIfMissing().load();
        this.apiKey = System.getenv("GEMINI_API_KEY") != null ?
                System.getenv("GEMINI_API_KEY") :
                dotenv.get("GEMINI_API_KEY", "");

        this.webClient = WebClient.builder()
                .baseUrl(GEMINI_TEXT_ENDPOINT + "?key=" + this.apiKey)
                .build();
    }

    public String generateLyrics(String theme) {
        Map<String, Object> requestBody = Map.of(
                "contents", new Object[]{
                        Map.of("parts", new Object[]{
                                Map.of("text", "Write creative song lyrics for the theme: " + theme)
                        })
                }
        );

        Map response = webClient.post()
                .contentType(MediaType.APPLICATION_JSON)
                .body(Mono.just(requestBody), Map.class)
                .retrieve()
                .bodyToMono(Map.class)
                .block();

        return extractText(response, "No lyrics generated.");
    }

    public String generateMusicPrompt(String theme, String mood, String genre) {
        Map<String, Object> requestBody = Map.of(
                "contents", new Object[]{
                        Map.of("parts", new Object[]{
                                Map.of("text", "Create a background music description for a " + mood + " " + genre +
                                        " song with the theme: " + theme +
                                        ". Provide details about tempo, instruments, and mood.")
                        })
                }
        );

        Map response = webClient.post()
                .contentType(MediaType.APPLICATION_JSON)
                .body(Mono.just(requestBody), Map.class)
                .retrieve()
                .bodyToMono(Map.class)
                .block();

        return extractText(response, "No music prompt generated.");
    }

    private String extractText(Map response, String fallback) {
        if (response != null && response.containsKey("candidates")) {
            List<Map> candidates = (List<Map>) response.get("candidates");
            if (!candidates.isEmpty()) {
                Map firstCandidate = candidates.get(0);
                if (firstCandidate.containsKey("content")) {
                    Map content = (Map) firstCandidate.get("content");
                    List<Map> parts = (List<Map>) content.get("parts");
                    if (!parts.isEmpty()) {
                        return (String) parts.get(0).get("text");
                    }
                }
            }
        }
        return fallback;
    }
}

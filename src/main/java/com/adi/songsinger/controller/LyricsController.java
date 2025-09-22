package com.adi.songsinger.controller;

import com.adi.songsinger.service.GeminiService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/song")
public class LyricsController {

    private final GeminiService geminiService;

    public LyricsController(GeminiService geminiService) {
        this.geminiService = geminiService;
    }

    @GetMapping("/lyrics")
    public String getLyrics(@RequestParam String theme) {
        return "🎵 Lyrics:\n" + geminiService.generateLyrics(theme);
    }

    @GetMapping("/music-prompt")
    public String getMusicPrompt(@RequestParam String theme,
                                 @RequestParam(defaultValue = "energetic") String mood,
                                 @RequestParam(defaultValue = "electronic") String genre) {
        return "🎶 Music Prompt:\n" + geminiService.generateMusicPrompt(theme, mood, genre);
    }

    @GetMapping("/full")
    public String getSong(@RequestParam String theme,
                          @RequestParam(defaultValue = "energetic") String mood,
                          @RequestParam(defaultValue = "electronic") String genre) {
        String lyrics = geminiService.generateLyrics(theme);
        String musicPrompt = geminiService.generateMusicPrompt(theme, mood, genre);
        return "🎵 Lyrics:\n" + lyrics + "\n\n🎶 Music Prompt:\n" + musicPrompt;
    }
}

async function generateSong() {
    const theme = document.getElementById("theme").value;
    const mood = document.getElementById("mood").value;
    const genre = document.getElementById("genre").value;

    if (!theme) {
        alert("Please enter a theme!");
        return;
    }

    const response = await fetch(`/api/song/full?theme=${encodeURIComponent(theme)}&mood=${mood}&genre=${genre}`);
    const text = await response.text();

    const parts = text.split("🎶 Music Prompt:");
    const lyrics = parts[0].replace("🎵 Lyrics:", "").trim();
    const musicPrompt = parts[1]?.trim();

    document.getElementById("lyrics").innerText = lyrics;
    document.getElementById("musicPrompt").innerText = musicPrompt || "No music prompt generated.";
}

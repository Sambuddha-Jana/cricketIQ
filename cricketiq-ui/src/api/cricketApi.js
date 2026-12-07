const BASE_URL = import.meta.env.VITE_API_URL || "http://localhost:8080/api";

export async function fetchCoaches() {
    const res = await fetch(`${BASE_URL}/coaches`);
    if (!res.ok) throw new Error("Failed to load coaches");
    return res.json();
}

export async function fetchTopPlayersByCoach(coachName, format = "T20", minMatches = 5, limit = 10) {
    const encodedCoach = encodeURIComponent(coachName);
    const url = `${BASE_URL}/analytics/coaches/${encodedCoach}/top-players?format=${format}&minMatches=${minMatches}&limit=${limit}`;
    const res = await fetch(url);
    if (!res.ok) throw new Error("Failed to load coach leaderboard");
    return res.json();
}

export async function fetchPlayerByCoach(playerName, format = "T20") {
    const encodedPlayer = encodeURIComponent(playerName.trim());
    const url = `${BASE_URL}/analytics/players/${encodedPlayer}/by-coach?format=${format}`;
    const res = await fetch(url);
    if (!res.ok) throw new Error("Failed to load player comparison");
    return res.json();
}

export async function fetchAiCoachReport(coachName, format = "T20", minMatches = 5) {
    const encodedCoach = encodeURIComponent(coachName);
    const url = `${BASE_URL}/analytics/ai/coaches/${encodedCoach}?format=${format}&minMatches=${minMatches}`;
    const res = await fetch(url);
    if (!res.ok) throw new Error("Failed to generate AI coach report");
    return res.json();
}

export async function fetchAiPlayerReport(playerName, format = "T20") {
    const encodedPlayer = encodeURIComponent(playerName.trim());
    const url = `${BASE_URL}/analytics/ai/players/${encodedPlayer}?format=${format}`;
    const res = await fetch(url);
    if (!res.ok) throw new Error("Failed to generate AI player report");
    return res.json();
}
import { useEffect, useState } from "react";
import { motion, AnimatePresence } from "framer-motion";
import Markdown from "react-markdown";
import TiltCard from "./TiltCard";
import {
    fetchCoaches,
    fetchTopPlayersByCoach,
    fetchAiCoachReport,
} from "../api/cricketApi";

export default function CoachLeaderboard() {
    const [coaches, setCoaches] = useState([]);
    const [selectedCoach, setSelectedCoach] = useState("Rahul Dravid");
    const [format, setFormat] = useState("ODI");
    const [minMatches, setMinMatches] = useState(5);
    const [players, setPlayers] = useState([]);
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState("");

    const [aiReport, setAiReport] = useState("");
    const [aiLoading, setAiLoading] = useState(false);

    useEffect(() => {
        fetchCoaches()
            .then((data) => {
                setCoaches(data);
                if (data.length > 0 && !data.some((c) => c.coachName === "Rahul Dravid")) {
                    setSelectedCoach(data[0].coachName);
                }
            })
            .catch((err) => setError(err.message));
    }, []);

    useEffect(() => {
        if (!selectedCoach) return;
        setLoading(true);
        setError("");
        setAiReport("");

        fetchTopPlayersByCoach(selectedCoach, format, minMatches, 10)
            .then((data) => setPlayers(data))
            .catch((err) => setError(err.message))
            .finally(() => setLoading(false));
    }, [selectedCoach, format, minMatches]);

    async function handleGenerateAi() {
        setAiLoading(true);
        setError("");
        try {
            const data = await fetchAiCoachReport(selectedCoach, format, minMatches);
            setAiReport(data.aiReport || "No report generated.");
        } catch (err) {
            setError(err.message);
        } finally {
            setAiLoading(false);
        }
    }

    return (
        <section>
            <div className="controls glass-panel">
                <label>
                    Head Coach
                    <select value={selectedCoach} onChange={(e) => setSelectedCoach(e.target.value)}>
                        {coaches.map((c) => (
                            <option key={c.id} value={c.coachName}>
                                {c.coachName} ({c.startDate} – {c.endDate ?? "Present"})
                            </option>
                        ))}
                    </select>
                </label>

                <label>
                    Format
                    <select value={format} onChange={(e) => setFormat(e.target.value)}>
                        <option value="T20">T20I</option>
                        <option value="ODI">ODI</option>
                        <option value="Test">Test</option>
                    </select>
                </label>

                <label>
                    Min Matches
                    <input
                        type="number"
                        min="1"
                        max="50"
                        value={minMatches}
                        onChange={(e) => setMinMatches(Number(e.target.value) || 1)}
                    />
                </label>

                <motion.button
                    whileHover={{ scale: 1.03 }}
                    whileTap={{ scale: 0.97 }}
                    type="button"
                    className="btn-ai"
                    onClick={handleGenerateAi}
                    disabled={aiLoading || players.length === 0}
                >
                    {aiLoading ? "Generating AI Brief..." : "AI Era Scouting Report"}
                </motion.button>
            </div>

            {error && <p className="error">{error}</p>}
            {loading && <div className="loading-bar">Crunching ball-by-ball data...</div>}

            <AnimatePresence>
                {aiReport && (
                    <motion.div
                        className="ai-panel"
                        initial={{ opacity: 0, y: -12, scale: 0.98 }}
                        animate={{ opacity: 1, y: 0, scale: 1 }}
                        exit={{ opacity: 0, y: -10 }}
                        transition={{ duration: 0.35 }}
                    >
                        <div className="ai-panel-header">AI Tactical Brief — {selectedCoach} ({format})</div>
                        <div className="markdown-body">
                            <Markdown>{aiReport}</Markdown>
                        </div>
                    </motion.div>
                )}
            </AnimatePresence>

            {!loading && !error && players.length === 0 && (
                <p className="status">
                    No players found for {selectedCoach} in {format} with at least {minMatches} matches.
                </p>
            )}

            <div className="card-grid">
                {players.map((p, index) => (
                    <TiltCard key={`${selectedCoach}-${format}-${p.playerName}`} index={index}>
                        <div className="card-header">
                            <div>
                                <span className="rank">#{index + 1}</span>
                                <h3>{p.playerName}</h3>
                                <span className="meta">
                  {p.matches} matches • {p.winPercentage}% win rate • {p.playerOfMatchAwards} POTM
                </span>
                            </div>
                            <div className="score-badge float-depth">
                                <span>Score</span>
                                <strong>{p.successScore}</strong>
                            </div>
                        </div>

                        <div className="stats-row">
                            {p.inningsBatted > 0 && (
                                <div className="stat-box">
                                    <h4>Batting</h4>
                                    <p>
                                        <strong>{p.totalRuns}</strong> runs • Avg <strong>{p.battingAverage}</strong> • SR{" "}
                                        <strong>{p.strikeRate}</strong>
                                    </p>
                                    {format !== "Test" && (
                                        <p className="sub">
                                            PP SR: {p.powerplayStrikeRate} | Mid SR: {p.middleOversStrikeRate} | Death SR:{" "}
                                            {p.deathOversStrikeRate}
                                        </p>
                                    )}
                                </div>
                            )}

                            {p.inningsBowled > 0 && (
                                <div className="stat-box">
                                    <h4>Bowling</h4>
                                    <p>
                                        <strong>{p.totalWickets}</strong> wkts • Econ <strong>{p.bowlingEconomy}</strong> • Dot{" "}
                                        <strong>{p.dotBallPercentage}%</strong>
                                    </p>
                                    {format !== "Test" && (
                                        <p className="sub">
                                            PP: {p.powerplayWickets}w | Mid: {p.middleOversWickets}w | Death: {p.deathOversWickets}w
                                        </p>
                                    )}
                                </div>
                            )}
                        </div>

                        <div className="why-box">
                            <h4>Why Successful</h4>
                            <ul>
                                {p.whySuccessful.map((reason, i) => (
                                    <li key={i}>{reason}</li>
                                ))}
                            </ul>
                        </div>
                    </TiltCard>
                ))}
            </div>
        </section>
    );
}
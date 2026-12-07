import { useState } from "react";
import { motion, AnimatePresence } from "framer-motion";
import Markdown from "react-markdown";
import TiltCard from "./TiltCard";
import { fetchPlayerByCoach, fetchAiPlayerReport } from "../api/cricketApi";

export default function PlayerComparison() {
    const [query, setQuery] = useState("Kohli");
    const [format, setFormat] = useState("ODI");
    const [result, setResult] = useState(null);
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState("");

    const [aiReport, setAiReport] = useState("");
    const [aiLoading, setAiLoading] = useState(false);

    async function handleSearch(e) {
        e.preventDefault();
        if (!query.trim()) return;

        setLoading(true);
        setError("");
        setAiReport("");
        try {
            const data = await fetchPlayerByCoach(query, format);
            setResult(data);
        } catch (err) {
            setError(err.message);
        } finally {
            setLoading(false);
        }
    }

    async function handleGenerateAi() {
        if (!query.trim()) return;
        setAiLoading(true);
        setError("");
        try {
            const data = await fetchAiPlayerReport(query, format);
            setAiReport(data.aiReport || "No report generated.");
            if (data.underlyingStats) {
                setResult(data.underlyingStats);
            }
        } catch (err) {
            setError(err.message);
        } finally {
            setAiLoading(false);
        }
    }

    return (
        <section>
            <form className="controls glass-panel" onSubmit={handleSearch}>
                <label>
                    Player Name (e.g. Kohli, Bumrah, Sharma, Yadav)
                    <input
                        type="text"
                        value={query}
                        onChange={(e) => setQuery(e.target.value)}
                        placeholder="e.g. Kohli"
                    />
                </label>

                <label>
                    Format
                    <select value={format} onChange={(e) => setFormat(e.target.value)}>
                        <option value="T20">T20I</option>
                        <option value="ODI">ODI</option>
                        <option value="Test">Test</option>
                    </select>
                </label>

                <motion.button
                    whileHover={{ scale: 1.03 }}
                    whileTap={{ scale: 0.97 }}
                    type="submit"
                    className="btn-primary"
                    disabled={loading}
                >
                    {loading ? "Analyzing..." : "Analyze Player"}
                </motion.button>

                <motion.button
                    whileHover={{ scale: 1.03 }}
                    whileTap={{ scale: 0.97 }}
                    type="button"
                    className="btn-ai"
                    onClick={handleGenerateAi}
                    disabled={aiLoading || !query.trim()}
                >
                    {aiLoading ? "Generating AI Brief..." : "AI Scouting Report"}
                </motion.button>
            </form>

            {error && <p className="error">{error}</p>}

            <AnimatePresence>
                {aiReport && (
                    <motion.div
                        className="ai-panel"
                        initial={{ opacity: 0, y: -12, scale: 0.98 }}
                        animate={{ opacity: 1, y: 0, scale: 1 }}
                        exit={{ opacity: 0, y: -10 }}
                        transition={{ duration: 0.35 }}
                    >
                        <div className="ai-panel-header">
                            AI Scouting Report — {result?.playerName || query} ({format})
                        </div>
                        <div className="markdown-body">
                            <Markdown>{aiReport}</Markdown>
                        </div>
                    </motion.div>
                )}
            </AnimatePresence>

            {result && (
                <div>
                    <motion.div
                        className="verdict-banner"
                        initial={{ opacity: 0, scale: 0.97 }}
                        animate={{ opacity: 1, scale: 1 }}
                        transition={{ duration: 0.35 }}
                    >
                        <h2>
                            {result.playerName} ({result.format})
                        </h2>
                        <p>{result.bestCoachVerdict}</p>
                    </motion.div>

                    <div className="card-grid">
                        {result.coachBreakdowns.map((c, index) => (
                            <TiltCard
                                key={`${result.playerName}-${result.format}-${c.coachName}`}
                                index={index}
                                className={c.coachName === result.bestCoach ? "highlight" : ""}
                            >
                                <div className="card-header">
                                    <div>
                                        {c.coachName === result.bestCoach && (
                                            <span className="best-tag">BEST COACH ERA</span>
                                        )}
                                        <h3>Under {c.coachName}</h3>
                                        <span className="meta">
                      {c.matches} matches • {c.winPercentage}% win rate • {c.playerOfMatchAwards} POTM
                    </span>
                                    </div>
                                    <div className="score-badge float-depth">
                                        <span>Score</span>
                                        <strong>{c.successScore}</strong>
                                    </div>
                                </div>

                                <div className="stats-row">
                                    {c.inningsBatted > 0 && (
                                        <div className="stat-box">
                                            <h4>Batting</h4>
                                            <p>
                                                <strong>{c.totalRuns}</strong> runs • Avg <strong>{c.battingAverage}</strong> • SR{" "}
                                                <strong>{c.strikeRate}</strong>
                                            </p>
                                            {result.format !== "TEST" && (
                                                <p className="sub">
                                                    PP SR: {c.powerplayStrikeRate} | Mid SR: {c.middleOversStrikeRate} | Death SR:{" "}
                                                    {c.deathOversStrikeRate}
                                                </p>
                                            )}
                                        </div>
                                    )}

                                    {c.inningsBowled > 0 && (
                                        <div className="stat-box">
                                            <h4>Bowling</h4>
                                            <p>
                                                <strong>{c.totalWickets}</strong> wkts • Econ <strong>{c.bowlingEconomy}</strong> • Dot{" "}
                                                <strong>{c.dotBallPercentage}%</strong>
                                            </p>
                                            {result.format !== "TEST" && (
                                                <p className="sub">
                                                    PP: {c.powerplayWickets}w | Mid: {c.middleOversWickets}w | Death: {c.deathOversWickets}w
                                                </p>
                                            )}
                                        </div>
                                    )}
                                </div>

                                <div className="why-box">
                                    <h4>Key Drivers</h4>
                                    <ul>
                                        {c.whySuccessful.map((reason, i) => (
                                            <li key={i}>{reason}</li>
                                        ))}
                                    </ul>
                                </div>
                            </TiltCard>
                        ))}
                    </div>
                </div>
            )}
        </section>
    );
}
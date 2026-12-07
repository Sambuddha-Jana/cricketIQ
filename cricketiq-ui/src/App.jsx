import { useState } from "react";
import { motion, AnimatePresence } from "framer-motion";
import CoachLeaderboard from "./components/CoachLeaderboard";
import PlayerComparison from "./components/PlayerComparison";
import "./App.css";

export default function App() {
    const [activeTab, setActiveTab] = useState("player");

    return (
        <div className="app-shell">
            {/* Animated ambient stadium-light orbs */}
            <div className="bg-orb orb-1" />
            <div className="bg-orb orb-2" />
            <div className="bg-grid" />

            <div className="app-container">
                <motion.header
                    className="app-header"
                    initial={{ opacity: 0, y: -18 }}
                    animate={{ opacity: 1, y: 0 }}
                    transition={{ duration: 0.5 }}
                >
                    <div className="brand-row">
                        <span className="brand-pill">AI + BALL-BY-BALL ENGINE</span>
                        <h1>CricketIQ</h1>
                    </div>
                    <p>
                        Ball-by-ball coach impact analytics &amp; AI tactical scouting across T20I, ODI, and Test cricket.
                    </p>

                    <nav className="tabs">
                        {[
                            { id: "player", label: "Player Across Coaches" },
                            { id: "coach", label: "Coach Leaderboard" },
                        ].map((tab) => (
                            <button
                                key={tab.id}
                                className={activeTab === tab.id ? "tab active" : "tab"}
                                onClick={() => setActiveTab(tab.id)}
                            >
                                {activeTab === tab.id && (
                                    <motion.span
                                        layoutId="activeTabPill"
                                        className="tab-pill-bg"
                                        transition={{ type: "spring", stiffness: 380, damping: 30 }}
                                    />
                                )}
                                <span className="tab-label">{tab.label}</span>
                            </button>
                        ))}
                    </nav>
                </motion.header>

                <main>
                    <AnimatePresence mode="wait">
                        <motion.div
                            key={activeTab}
                            initial={{ opacity: 0, y: 14 }}
                            animate={{ opacity: 1, y: 0 }}
                            exit={{ opacity: 0, y: -10 }}
                            transition={{ duration: 0.25 }}
                        >
                            {activeTab === "coach" ? <CoachLeaderboard /> : <PlayerComparison />}
                        </motion.div>
                    </AnimatePresence>
                </main>
            </div>
        </div>
    );
}
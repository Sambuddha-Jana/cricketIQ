import { useRef } from "react";
import { motion, useMotionValue, useSpring, useTransform } from "framer-motion";

export default function TiltCard({ children, className = "", index = 0 }) {
    const cardRef = useRef(null);

    const mouseX = useMotionValue(0);
    const mouseY = useMotionValue(0);

    const rotateX = useSpring(useTransform(mouseY, [-0.5, 0.5], [8, -8]), {
        stiffness: 260,
        damping: 22,
    });
    const rotateY = useSpring(useTransform(mouseX, [-0.5, 0.5], [-8, 8]), {
        stiffness: 260,
        damping: 22,
    });

    const glareX = useTransform(mouseX, [-0.5, 0.5], ["0%", "100%"]);
    const glareY = useTransform(mouseY, [-0.5, 0.5], ["0%", "100%"]);

    function handleMouseMove(e) {
        const rect = cardRef.current?.getBoundingClientRect();
        if (!rect) return;
        const x = (e.clientX - rect.left) / rect.width - 0.5;
        const y = (e.clientY - rect.top) / rect.height - 0.5;
        mouseX.set(x);
        mouseY.set(y);
    }

    function handleMouseLeave() {
        mouseX.set(0);
        mouseY.set(0);
    }

    return (
        <motion.div
            className="tilt-perspective"
            initial={{ opacity: 0, y: 28, scale: 0.96 }}
            animate={{ opacity: 1, y: 0, scale: 1 }}
            transition={{
                duration: 0.45,
                delay: Math.min(index * 0.07, 0.45),
                ease: [0.22, 1, 0.36, 1],
            }}
        >
            <motion.article
                ref={cardRef}
                className={`card tilt-card ${className}`}
                style={{
                    rotateX,
                    rotateY,
                    transformStyle: "preserve-3d",
                }}
                onMouseMove={handleMouseMove}
                onMouseLeave={handleMouseLeave}
                whileHover={{ scale: 1.015 }}
            >
                <motion.div
                    className="tilt-glare"
                    style={{
                        background: useTransform(
                            [glareX, glareY],
                            ([x, y]) =>
                                `radial-gradient(circle at ${x} ${y}, rgba(56, 189, 248, 0.16), transparent 60%)`
                        ),
                    }}
                />
                <div className="tilt-content">{children}</div>
            </motion.article>
        </motion.div>
    );
}
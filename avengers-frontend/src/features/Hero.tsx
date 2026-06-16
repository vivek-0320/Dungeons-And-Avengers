"use client";

import { motion, useScroll, useTransform } from "framer-motion";
import Image from "next/image";
import Link from "next/link";
import { useRouter } from "next/navigation";
import { useRef } from "react";
import { ChevronDown, Crosshair } from "lucide-react";
import useIdStore from "@/store/useSessionStore";
import useGameStateStore from "@/store/useGameStateStore";
import { API_BASE_URL } from "@/lib/api";

const Hero = () => {
  const containerRef = useRef(null);
  const router = useRouter();

  const { scrollYProgress } = useScroll({
    target: containerRef,
    offset: ["start start", "end start"],
  });

  const backgroundY = useTransform(scrollYProgress, [0, 1], ["0%", "50%"]);
  const opacityFade = useTransform(scrollYProgress, [0, 0.8], [1, 0]);

  async function createGame() {
    try {
      const response = await fetch(
        `${API_BASE_URL}/api/game/create-session`,
        {
          method: "POST"
        }
      );
      const data = await response.json();
      console.log("Game session created:", data);
      useIdStore.getState().setSessionId(data.sessionId);
      useGameStateStore.getState().setRoomId(data.roomId);
      useGameStateStore.getState().setCurrentLevel(data.currentLevel);
      router.push("/create");
    } catch (error) {
      console.error("Error creating game session:", error);
    }
  }

  return (
    <div
      ref={containerRef}
      className="relative min-h-screen flex items-center justify-center overflow-hidden bg-slate-950"
    >
      {/* Parallax Background */}
      <motion.div
        style={{ y: backgroundY, opacity: opacityFade }}
        className="absolute inset-0 w-full h-full z-0"
      >
        <Image
          src="/hero_bg.png"
          alt="Stark Tower Siege"
          fill
          className="object-cover object-top opacity-40" // Fixed invalid tailwind class
          priority
        />
        <div className="absolute inset-0 bg-linear-to-b from-slate-950/40 via-slate-950/60 to-slate-950"></div>
      </motion.div>

      {/* Main Content */}
      <div className="relative z-10 w-full max-w-5xl px-6 flex flex-col items-center text-center mt-20">
        {/* Tactical Tag */}
        <motion.div
          initial={{ opacity: 0, y: -20 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ duration: 0.6, ease: "easeOut" }}
          className="flex items-center gap-2 mb-6"
        >
          <span className="w-2 h-2 rounded-full bg-red-500 animate-pulse"></span>
          <span className="text-red-500 font-mono text-sm tracking-widest uppercase font-bold">
            Alert: Extraterrestrial hostile forces detected. Tactical response required.
          </span>
        </motion.div>

        {/* Main Headline */}
        <motion.div
          initial={{ opacity: 0, y: 30 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ duration: 0.8, delay: 0.2, ease: "easeOut" }}
        >
          <h1 className="text-5xl md:text-7xl font-extrabold tracking-tight text-white mb-6 drop-shadow-xl">
            COMMAND THE BATTLE. <br className="hidden md:block" />
            <span className="text-transparent bg-clip-text bg-linear-to-r from-slate-300 via-white to-slate-500">
              SHAPE THE STORY.
            </span>
          </h1>
        </motion.div>

        {/* Description Text */}
        <motion.p
          initial={{ opacity: 0 }}
          animate={{ opacity: 1 }}
          transition={{ duration: 1, delay: 0.5 }}
          className="text-lg md:text-xl text-slate-300 max-w-3xl leading-relaxed mb-10 font-light"
        >
          Experience a new breed of tactical RPG where high-stakes Marvel combat
          meets real-time AI narrative generation. Manage your health,
          inventory, and tactical positioning while a dynamic Game Master engine
          calculates the physics of your every move. Command your hero, navigate
          the battlefield, and survive the invasion in a world
          that adapts to your strategy.
        </motion.p>

        {/* CTA Buttons */}
        <motion.div
          initial={{ opacity: 0, y: 20 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ duration: 0.6, delay: 0.8 }}
          className="flex flex-col sm:flex-row items-center gap-4"
        >
          <button
            onClick={createGame}
            className="group relative flex items-center gap-2 bg-red-600 text-white px-8 py-4 rounded-md font-bold uppercase tracking-wider overflow-hidden transition-all hover:bg-red-500 hover:shadow-[0_0_20px_rgba(220,38,38,0.4)]"
          >
            <Crosshair className="w-5 h-5 group-hover:rotate-90 transition-transform duration-300" />
            <span>Choose Your Avenger</span>
            <div className="absolute inset-0 h-full w-full bg-linear-to-r from-transparent via-white/20 to-transparent -translate-x-full group-hover:animate-[shimmer_1.5s_infinite]"></div>
          </button>

          <Link
            href="#how-to-play"
            className="flex items-center gap-2 px-8 py-4 rounded-md font-bold uppercase tracking-wider text-slate-300 border border-slate-700 hover:text-white hover:border-slate-500 hover:bg-slate-800/50 transition-all"
          >
            Read Briefing
            <ChevronDown className="w-5 h-5" />
          </Link>
        </motion.div>
      </div>

      {/* Decorative Bottom Fade for Smooth Transition to HowToPlay */}
      <div className="absolute bottom-0 left-0 w-full h-32 bg-linear-to-t from-slate-950 to-transparent z-10 pointer-events-none"></div>
    </div>
  );
};

export default Hero;

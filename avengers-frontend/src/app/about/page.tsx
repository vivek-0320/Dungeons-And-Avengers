"use client";

import React from "react";
import { motion } from "framer-motion";
import { Layers, Server, BrainCircuit, ArrowDown } from "lucide-react";
import Link from "next/link";

export default function AboutPage() {
  return (
    <div className="min-h-screen bg-slate-950 text-slate-300 font-sans selection:bg-red-500/30">


      <main className="max-w-4xl mx-auto px-6 py-20">
        <div className="text-center mb-20">
          <motion.h1 
            initial={{ opacity: 0, y: 20 }}
            animate={{ opacity: 1, y: 0 }}
            className="text-4xl md:text-6xl font-black text-white uppercase tracking-wider mb-6"
          >
            System <span className="text-red-500">Architecture</span>
          </motion.h1>
          <motion.p 
            initial={{ opacity: 0, y: 20 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ delay: 0.1 }}
            className="text-lg text-slate-400 leading-relaxed max-w-2xl mx-auto"
          >
            A high-performance, real-time web application powered by modern tools to deliver an immersive AI-driven text adventure.
          </motion.p>
        </div>

        <div className="space-y-12">
          {/* Frontend */}
          <motion.section 
            initial={{ opacity: 0, x: -50 }}
            whileInView={{ opacity: 1, x: 0 }}
            viewport={{ once: true }}
            className="bg-slate-900/50 border border-slate-800 rounded-2xl p-8 relative overflow-hidden"
          >
            <div className="absolute top-0 right-0 w-64 h-64 bg-blue-500/5 rounded-full blur-3xl -mr-32 -mt-32 pointer-events-none"></div>
            <div className="flex items-start gap-6 relative z-10">
              <div className="p-4 bg-blue-500/10 rounded-xl border border-blue-500/20 shrink-0">
                <Layers className="w-8 h-8 text-blue-400" />
              </div>
              <div>
                <h2 className="text-2xl font-bold text-white mb-4 uppercase tracking-wide">Client Interface (Frontend)</h2>
                <ul className="space-y-3 text-slate-300">
                  <li><strong className="text-white">Next.js & React:</strong> Provides server-side rendering, routing, and a robust component architecture.</li>
                  <li><strong className="text-white">Tailwind CSS:</strong> Utility-first styling for rapid, responsive, and beautiful UI design in dark mode.</li>
                  <li><strong className="text-white">Framer Motion:</strong> Drives fluid animations and interactive overlays for floating cards.</li>
                  <li><strong className="text-white">Zustand:</strong> Lightweight global state management for tracking player vitals and game room state.</li>
                </ul>
              </div>
            </div>
          </motion.section>

          <div className="flex justify-center text-slate-600">
            <ArrowDown className="w-8 h-8 animate-bounce" />
          </div>

          {/* Backend */}
          <motion.section 
            initial={{ opacity: 0, x: 50 }}
            whileInView={{ opacity: 1, x: 0 }}
            viewport={{ once: true }}
            className="bg-slate-900/50 border border-slate-800 rounded-2xl p-8 relative overflow-hidden"
          >
            <div className="absolute top-0 left-0 w-64 h-64 bg-emerald-500/5 rounded-full blur-3xl -ml-32 -mt-32 pointer-events-none"></div>
            <div className="flex items-start gap-6 relative z-10">
              <div className="p-4 bg-emerald-500/10 rounded-xl border border-emerald-500/20 shrink-0">
                <Server className="w-8 h-8 text-emerald-400" />
              </div>
              <div>
                <h2 className="text-2xl font-bold text-white mb-4 uppercase tracking-wide">Core Engine (Backend)</h2>
                <ul className="space-y-3 text-slate-300">
                  <li><strong className="text-white">Java Spring Boot:</strong> A scalable and robust backend framework handling game logic and REST APIs.</li>
                  <li><strong className="text-white">Server-Sent Events (SSE):</strong> Streams narrative responses from the AI directly to the frontend, providing a typewriter-like real-time experience without WebSockets overhead.</li>
                  <li><strong className="text-white">State Persistence:</strong> Manages player sessions, stats, inventory, and location mapping.</li>
                </ul>
              </div>
            </div>
          </motion.section>

          <div className="flex justify-center text-slate-600">
            <ArrowDown className="w-8 h-8 animate-bounce" />
          </div>

          {/* AI */}
          <motion.section 
            initial={{ opacity: 0, y: 50 }}
            whileInView={{ opacity: 1, y: 0 }}
            viewport={{ once: true }}
            className="bg-slate-900/50 border border-slate-800 rounded-2xl p-8 relative overflow-hidden"
          >
            <div className="absolute top-0 right-0 w-64 h-64 bg-purple-500/5 rounded-full blur-3xl -mr-32 -mt-32 pointer-events-none"></div>
            <div className="flex items-start gap-6 relative z-10">
              <div className="p-4 bg-purple-500/10 rounded-xl border border-purple-500/20 shrink-0">
                <BrainCircuit className="w-8 h-8 text-purple-400" />
              </div>
              <div>
                <h2 className="text-2xl font-bold text-white mb-4 uppercase tracking-wide">Game Master (AI LLM)</h2>
                <ul className="space-y-3 text-slate-300">
                  <li><strong className="text-white">Natural Language Processing:</strong> Interprets free-text user commands into actionable game mechanics.</li>
                  <li><strong className="text-white">Dynamic Generation:</strong> Creates immersive narrative descriptions of rooms, combat, and loot.</li>
                  <li><strong className="text-white">Rule Enforcement:</strong> Validates actions based on the provided character stats and game context.</li>
                </ul>
              </div>
            </div>
          </motion.section>
        </div>
      </main>
    </div>
  );
}

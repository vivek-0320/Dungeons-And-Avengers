'use client';
import React from 'react';
import { Terminal, Shield, Award, Sparkles } from 'lucide-react';

export default function HowToPlay() {
  const steps = [
    {
      icon: <Shield className="w-6 h-6 text-red-500" />,
      title: "1. Deploy Your Hero",
      description: "Initialize your tactical session and select an Avenger. Each hero comes loaded with distinct base stats, weapons, and game-altering signature abilities."
    },
    {
      icon: <Terminal className="w-6 h-6 text-blue-400" />,
      title: "2. Issue Tactical Commands",
      description: "Type your actions in natural language. Move through rooms, scan environments, search supply crates, or initiate strikes. The AI Game Master translates your intent."
    },
    {
      icon: <Sparkles className="w-6 h-6 text-purple-400" />,
      title: "3. Face the Physics Engine",
      description: "The AI cannot fudge the numbers. Every attack, navigation check, or search triggers behind-the-scenes Java dice tools. The roll dictates the narrative reality."
    },
    {
      icon: <Award className="w-6 h-6 text-emerald-400" />,
      title: "4. Secure the Objective",
      description: "Manage your real-time HP and inventory. Clear room threats, infiltrate hostile strongholds, defeat the enemy commanders, and secure mission-critical assets."
    }
  ];

  return (
    <section id="how-to-play" className="py-24 bg-slate-950 text-white relative overflow-hidden border-t border-slate-800">
      {/* Subtle background tech glow */}
      <div className="absolute top-1/2 left-1/2 -translate-x-1/2 -translate-y-1/2 w-125 h-125 bg-red-900/10 rounded-full blur-[120px] pointer-events-none" />
      
      <div className="max-w-6xl mx-auto px-6 relative z-10">
        <div className="text-center mb-16">
          <h2 className="text-sm font-mono tracking-widest text-red-500 uppercase mb-2">
            SYSTEM ORIENTATION
          </h2>
          <p className="text-4xl font-extrabold tracking-tight bg-linear-to-r from-white via-slate-200 to-slate-500 bg-clip-text text-transparent">
            How Operational Control Works
          </p>
          <div className="w-12 h-0.5 bg-red-600 mx-auto mt-4" />
        </div>

        {/* 4-Step Grid */}
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
          {steps.map((step, index) => (
            <div 
              key={index} 
              className="group bg-slate-900/40 backdrop-blur-sm border border-slate-800 hover:border-slate-700/80 p-6 rounded-xl transition-all duration-300 hover:-translate-y-1 hover:shadow-xl hover:shadow-red-950/10 flex flex-col justify-between"
            >
              <div>
                <div className="w-12 h-12 rounded-lg bg-slate-950 flex items-center justify-center border border-slate-800 group-hover:border-slate-700 transition-colors mb-6 shadow-inner">
                  {step.icon}
                </div>
                <h3 className="text-lg font-bold text-slate-100 mb-3 group-hover:text-white transition-colors">
                  {step.title}
                </h3>
                <p className="text-slate-400 text-sm leading-relaxed font-normal">
                  {step.description}
                </p>
              </div>
              
              {/* Subtle tech structural numbering */}
              <div className="text-right mt-6 font-mono text-xs text-slate-700 select-none group-hover:text-slate-500 transition-colors">
                SEC_0{index + 1}
              </div>
            </div>
          ))}
        </div>

        {/* Tactical Note Footer */}
        <div className="mt-16 bg-slate-900/20 border border-slate-800/60 rounded-xl p-6 max-w-3xl mx-auto text-center font-mono text-xs text-slate-400">
          <span className="text-red-500 font-bold">⚠️ OVERWATCH LOG:</span> This operations deck utilizes real-time Server-Sent Events (SSE). Expect sub-second narrative updates as the battlefield environment dynamically mutates.
        </div>
      </div>
    </section>
  );
}
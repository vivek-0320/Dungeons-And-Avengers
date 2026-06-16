"use client";

import React from "react";
import { motion } from "framer-motion";
import { ShieldAlert, Cpu, Globe } from "lucide-react";

const features = [
  {
    icon: <Globe className="w-8 h-8 text-blue-500" />,
    title: "Global Threat",
    description: "An unprecedented threat has arrived on Earth. The Avengers must assemble to navigate the chaos and protect humanity."
  },
  {
    icon: <Cpu className="w-8 h-8 text-purple-500" />,
    title: "AI-Powered Narrative",
    description: "Every decision matters. Our advanced Game Master AI dynamically reacts to your natural language commands, creating a unique story every time."
  },
  {
    icon: <ShieldAlert className="w-8 h-8 text-red-500" />,
    title: "Tactical Combat",
    description: "Manage your HP, Energy, and specialized powers to defeat enemy forces. Strategy and resource management are the keys to survival."
  }
];

export default function GameStory() {
  return (
    <section className="py-20 bg-slate-950 relative overflow-hidden border-t border-slate-900">
      <div className="absolute inset-0 bg-[radial-gradient(ellipse_at_top,_var(--tw-gradient-stops))] from-blue-900/10 via-slate-950 to-slate-950"></div>
      
      <div className="container mx-auto px-6 relative z-10">
        <div className="text-center max-w-3xl mx-auto mb-16">
          <motion.h2 
            initial={{ opacity: 0, y: 20 }}
            whileInView={{ opacity: 1, y: 0 }}
            viewport={{ once: true }}
            className="text-3xl md:text-5xl font-black text-white uppercase tracking-wider mb-6"
          >
            The <span className="text-blue-500">Chitauri</span> Fight
          </motion.h2>
          <motion.p 
            initial={{ opacity: 0, y: 20 }}
            whileInView={{ opacity: 1, y: 0 }}
            viewport={{ once: true }}
            transition={{ delay: 0.1 }}
            className="text-slate-400 text-lg leading-relaxed"
          >
            Step into the shoes of Earth's Mightiest Heroes. Navigate dangerous combat zones, fight an extraterrestrial army, and secure the city. You are communicating directly with the tactical command grid.
          </motion.p>
        </div>

        <div className="grid md:grid-cols-3 gap-8 max-w-5xl mx-auto">
          {features.map((feature, idx) => (
            <motion.div
              key={idx}
              initial={{ opacity: 0, y: 30 }}
              whileInView={{ opacity: 1, y: 0 }}
              viewport={{ once: true }}
              transition={{ delay: idx * 0.1 }}
              className="bg-slate-900/50 border border-slate-800 p-8 rounded-2xl hover:border-slate-700 transition-colors group"
            >
              <div className="mb-6 bg-slate-950 w-16 h-16 flex items-center justify-center rounded-xl border border-slate-800 group-hover:scale-110 transition-transform">
                {feature.icon}
              </div>
              <h3 className="text-xl font-bold text-white mb-3 uppercase tracking-wide">{feature.title}</h3>
              <p className="text-slate-400 text-sm leading-relaxed">{feature.description}</p>
            </motion.div>
          ))}
        </div>
      </div>
    </section>
  );
}

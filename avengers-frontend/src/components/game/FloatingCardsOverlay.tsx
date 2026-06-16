import React, { useState, useEffect } from "react";
import { motion, AnimatePresence } from "framer-motion";
import { X, User, Info, Target, Skull, Loader2 } from "lucide-react";
import { API_BASE_URL } from "@/lib/api";

type Enemy = { name: string; templateId: string; hp: number; maxHp: number };

interface HeroDescriptionData {
  name: string;
  description: string;
  special: string;
  specialDescription: string;
}

interface FloatingCardsOverlayProps {
  activeCard: string | null;
  setActiveCard: (card: "avenger" | "how-to-play" | "objectives" | "enemies" | null) => void;
  heroName: string;
  enemies: Enemy[];
}

export default function FloatingCardsOverlay({
  activeCard,
  setActiveCard,
  heroName,
  enemies,
}: FloatingCardsOverlayProps) {
  const [objectives, setObjectives] = useState<string[] | null>(null);
  const [loadingObjectives, setLoadingObjectives] = useState(false);
  const [heroDesc, setHeroDesc] = useState<HeroDescriptionData | null>(null);
  const [loadingHeroDesc, setLoadingHeroDesc] = useState(false);

  // Fetch objectives (cached after first load)
  useEffect(() => {
    if (activeCard === "objectives" && !objectives) {
      setLoadingObjectives(true);
      fetch(`${API_BASE_URL}/api/game/objectives?level=1`)
        .then(res => res.json())
        .then((data: string[]) => {
          setObjectives(data);
          setLoadingObjectives(false);
        })
        .catch(err => {
          console.error("Failed to fetch objectives", err);
          setObjectives(["Error loading objectives."]);
          setLoadingObjectives(false);
        });
    }
  }, [activeCard, objectives]);

  // Fetch hero description (cached after first load)
  useEffect(() => {
    if (activeCard === "avenger" && !heroDesc && heroName) {
      setLoadingHeroDesc(true);
      fetch(`${API_BASE_URL}/api/game/hero-description?name=${encodeURIComponent(heroName)}`)
        .then(res => res.json())
        .then((data: HeroDescriptionData) => {
          setHeroDesc(data);
          setLoadingHeroDesc(false);
        })
        .catch(err => {
          console.error("Failed to fetch hero description", err);
          setLoadingHeroDesc(false);
        });
    }
  }, [activeCard, heroDesc, heroName]);

  return (
    <AnimatePresence>
      {activeCard && (
        <motion.div
          initial={{ opacity: 0 }}
          animate={{ opacity: 1 }}
          exit={{ opacity: 0 }}
          className="absolute inset-0 z-50 flex items-center justify-center bg-black/60 backdrop-blur-sm p-4"
          onClick={() => setActiveCard(null)}
        >
          <motion.div
            initial={{ scale: 0.95, y: 20 }}
            animate={{ scale: 1, y: 0 }}
            exit={{ scale: 0.95, y: 20 }}
            onClick={(e) => e.stopPropagation()}
            className="bg-slate-900 border border-slate-700 rounded-2xl shadow-2xl max-w-lg w-full overflow-hidden relative max-h-[80vh] overflow-y-auto custom-scrollbar"
          >
            <button
              onClick={() => setActiveCard(null)}
              className="absolute top-4 right-4 text-slate-400 hover:text-white bg-slate-800 hover:bg-red-500 rounded-full p-1 transition-colors z-10"
            >
              <X className="w-5 h-5" />
            </button>

            {/* ───── KNOW YOUR AVENGER ───── */}
            {activeCard === "avenger" && (
              <div className="p-6 md:p-8">
                <div className="flex items-center gap-3 mb-6">
                  <User className="w-8 h-8 text-blue-500" />
                  <h2 className="text-2xl font-black text-white uppercase tracking-wider">Know Your Avenger</h2>
                </div>
                {loadingHeroDesc ? (
                  <div className="flex items-center gap-2 text-slate-400 py-8 justify-center">
                    <Loader2 className="w-5 h-5 animate-spin" />
                    <span className="font-mono text-sm">Loading dossier...</span>
                  </div>
                ) : heroDesc ? (
                  <div className="space-y-5 text-slate-300 leading-relaxed">
                    <h3 className="text-xl font-bold text-blue-400 uppercase tracking-wide">{heroDesc.name}</h3>
                    <p className="text-sm leading-relaxed">{heroDesc.description}</p>
                    
                    <div className="bg-slate-950 p-4 rounded-lg border border-purple-500/30">
                      <div className="flex items-center gap-2 mb-2">
                        <span className="text-xs font-mono text-purple-400 uppercase tracking-widest">Special Ability</span>
                      </div>
                      <p className="text-purple-200 font-bold text-lg uppercase tracking-wide">{heroDesc.special.replace(/_/g, " ")}</p>
                      <p className="text-slate-400 text-sm mt-1">{heroDesc.specialDescription}</p>
                    </div>

                    <p className="text-xs border-l-2 border-blue-500 pl-4 py-2 bg-slate-800/50 text-slate-400 italic">
                      Tip: Use your special ability wisely — it consumes energy and has a cooldown, but can turn the tide of battle.
                    </p>
                  </div>
                ) : (
                  <p className="text-slate-500 text-sm">No hero data available.</p>
                )}
              </div>
            )}

            {/* ───── HOW TO PLAY ───── */}
            {activeCard === "how-to-play" && (
              <div className="p-6 md:p-8">
                <div className="flex items-center gap-3 mb-6">
                  <Info className="w-8 h-8 text-amber-500" />
                  <h2 className="text-2xl font-black text-white uppercase tracking-wider">How to Play</h2>
                </div>
                <div className="space-y-4 text-slate-300 leading-relaxed text-sm">
                  <p>The A.I. Game Master parses your natural language input into discrete tactical actions. Everything operates on strict backend rules.</p>
                  
                  <div className="bg-slate-950 p-4 rounded-lg border border-slate-800">
                    <h3 className="font-bold text-amber-500 uppercase mb-2 text-xs">Action System</h3>
                    <ul className="list-disc pl-5 space-y-1 text-slate-400">
                      <li><strong>Movement:</strong> &quot;Move north&quot; or &quot;Go to the armory&quot;</li>
                      <li><strong>Combat:</strong> &quot;Attack the drone&quot; or &quot;Hit them with repulsors&quot;</li>
                      <li><strong>Looting:</strong> &quot;Take the keycard&quot; or &quot;Loot the room&quot;</li>
                      <li><strong>Interaction:</strong> &quot;Use health pack&quot; or &quot;Deploy special&quot;</li>
                    </ul>
                  </div>

                  <div className="bg-slate-950 p-4 rounded-lg border border-slate-800">
                    <h3 className="font-bold text-red-400 uppercase mb-2 text-xs">Combat & Physics Engine</h3>
                    <p className="text-slate-400 mb-2">Combat runs on a classic d20 tabletop system. When you attack, the backend rolls a virtual 20-sided die.</p>
                    <ul className="list-disc pl-5 space-y-1 text-slate-400">
                      <li><strong>Hit Calculation:</strong> <code className="text-xs bg-slate-900 px-1 py-0.5 rounded text-red-300">d20 + Power</code> must beat the enemy&apos;s Defense.</li>
                      <li><strong>Damage:</strong> Based on the hero&apos;s base Power plus any weapon bonuses.</li>
                      <li><strong>Capabilities:</strong> You can only perform actions your specific Avenger is capable of. (e.g. Thor cannot hack computers).</li>
                    </ul>
                  </div>

                  <div className="bg-slate-950 p-4 rounded-lg border border-slate-800">
                    <h3 className="font-bold text-blue-400 uppercase mb-2 text-xs">Resource Management</h3>
                    <ul className="list-disc pl-5 space-y-1 text-slate-400">
                      <li><strong>HP:</strong> Reaches 0, you die. Use health items to recover.</li>
                      <li><strong>Energy:</strong> Consumed when you deploy your Special Ability.</li>
                      <li><strong>Inventory:</strong> You can carry a maximum of 10 items at once.</li>
                    </ul>
                  </div>
                </div>
              </div>
            )}

            {/* ───── MISSIONS / OBJECTIVES ───── */}
            {activeCard === "objectives" && (
              <div className="p-6 md:p-8">
                <div className="flex items-center gap-3 mb-6">
                  <Target className="w-8 h-8 text-red-500" />
                  <h2 className="text-2xl font-black text-white uppercase tracking-wider">Mission Objectives</h2>
                </div>
                <div className="space-y-4 text-slate-300 leading-relaxed">
                  {loadingObjectives ? (
                    <div className="flex items-center gap-2 text-slate-400 py-8 justify-center">
                      <Loader2 className="w-5 h-5 animate-spin" />
                      <span className="font-mono text-sm">Decrypting mission parameters...</span>
                    </div>
                  ) : objectives ? (
                    <ul className="space-y-3">
                      {objectives.map((obj, idx) => (
                        <li key={idx} className="flex items-start gap-3 bg-slate-950 p-4 rounded-lg border border-slate-800">
                          <div className="w-3 h-3 rounded-full bg-red-500 shrink-0 mt-1 shadow-[0_0_8px_rgba(239,68,68,0.5)]" />
                          <span className="text-sm text-slate-300 leading-relaxed">{obj}</span>
                        </li>
                      ))}
                    </ul>
                  ) : (
                    <p className="text-slate-500 text-sm">No objectives available.</p>
                  )}
                </div>
              </div>
            )}

            {/* ───── ENEMIES ───── */}
            {activeCard === "enemies" && (
              <div className="p-6 md:p-8">
                <div className="flex items-center gap-3 mb-6">
                  <Skull className="w-8 h-8 text-purple-500" />
                  <h2 className="text-2xl font-black text-white uppercase tracking-wider">Hostile Forces</h2>
                </div>
                <div className="space-y-3 text-slate-300">
                  {enemies.length === 0 ? (
                    <div className="bg-slate-950 p-6 rounded-lg border border-slate-800 text-center">
                      <p className="text-emerald-400 font-mono text-sm">Area Clear — No hostiles detected.</p>
                    </div>
                  ) : (
                    enemies.map((enemy, idx) => (
                      <div key={idx} className="bg-slate-950 p-4 rounded-lg border border-slate-800">
                        <div className="flex justify-between items-center mb-2">
                          <span className="font-bold text-red-400 uppercase tracking-wide text-sm">{enemy.name}</span>
                          <span className="text-[10px] font-mono text-slate-600 uppercase">{enemy.templateId}</span>
                        </div>
                        <div className="flex justify-between text-xs font-mono mb-1">
                          <span className="text-slate-500">HP</span>
                          <span className={enemy.hp < enemy.maxHp * 0.3 ? "text-red-500 font-bold" : "text-slate-300"}>
                            {enemy.hp} / {enemy.maxHp}
                          </span>
                        </div>
                        <div className="h-2 w-full bg-slate-900 rounded-full overflow-hidden border border-slate-800">
                          <div
                            className={`h-full transition-all duration-500 ${enemy.hp < enemy.maxHp * 0.3 ? "bg-red-500" : "bg-red-600"}`}
                            style={{ width: `${enemy.maxHp > 0 ? (enemy.hp / enemy.maxHp) * 100 : 0}%` }}
                          />
                        </div>
                      </div>
                    ))
                  )}
                </div>
              </div>
            )}
          </motion.div>
        </motion.div>
      )}
    </AnimatePresence>
  );
}

import React from "react";
import { Activity, Shield, Zap, Package, DatabaseZap, User, Info, Target, Skull } from "lucide-react";

interface TacticalHUDProps {
  status: string;
  heroName: string;
  hp: number;
  maxHp: number;
  energy: number;
  maxEnergy: number;
  power: number;
  defense: number;
  specialAbilities: string;
  inventory: string[];
  isStreaming: boolean;
  submitAction: (action: string) => void;
  activeCard: string | null;
  setActiveCard: (card: "avenger" | "how-to-play" | "objectives" | "enemies" | null) => void;
  enemies: Array<{ name: string; templateId: string; hp: number; maxHp: number }>;
}

export default function TacticalHUD({
  status,
  heroName,
  hp,
  maxHp,
  energy,
  maxEnergy,
  power,
  defense,
  specialAbilities,
  inventory,
  isStreaming,
  submitAction,
  activeCard,
  setActiveCard,
  enemies
}: TacticalHUDProps) {
  const hasEnemies = enemies && enemies.length > 0;

  return (
    <aside className="w-full md:w-80 bg-slate-950 border-l border-slate-800 flex flex-col z-30 shadow-[-10px_0_30px_rgba(0,0,0,0.5)]">
      {/* Profile Header */}
      <div className="p-5 border-b border-slate-800 bg-slate-900/30">
        <div className="flex justify-between items-end mb-4">
          <h2 className="text-xs font-mono tracking-widest text-slate-500 uppercase">Operative</h2>
          <span className={`text-[10px] font-mono px-2 py-0.5 rounded-sm uppercase tracking-widest ${status === 'ALIVE' ? 'bg-emerald-500/20 text-emerald-400' : 'bg-red-500/20 text-red-400'}`}>
            {status}
          </span>
        </div>
        <div className="text-2xl font-black text-white uppercase tracking-wider flex items-center gap-2 mb-5">
          <Shield className="w-5 h-5 text-slate-400" /> {heroName}
        </div>
        
        {/* Quick Links — vertical stack with full labels */}
        <div className="flex flex-col gap-2">
          <button 
            onClick={() => setActiveCard(activeCard === 'avenger' ? null : 'avenger')} 
            className={`flex items-center gap-3 w-full px-3 py-2.5 rounded-lg text-sm font-mono uppercase tracking-wider transition-all border ${activeCard === 'avenger' ? 'bg-blue-500/20 border-blue-500/50 text-blue-300' : 'bg-slate-800 border-slate-700 text-slate-300 hover:bg-slate-700 hover:border-slate-500'}`}
          >
            <User className="w-4 h-4 shrink-0" />
            <span>Know Your Avenger</span>
          </button>
          <button 
            onClick={() => setActiveCard(activeCard === 'how-to-play' ? null : 'how-to-play')} 
            className={`flex items-center gap-3 w-full px-3 py-2.5 rounded-lg text-sm font-mono uppercase tracking-wider transition-all border ${activeCard === 'how-to-play' ? 'bg-amber-500/20 border-amber-500/50 text-amber-300' : 'bg-slate-800 border-slate-700 text-slate-300 hover:bg-slate-700 hover:border-slate-500'}`}
          >
            <Info className="w-4 h-4 shrink-0" />
            <span>How to Play</span>
          </button>
          <button 
            onClick={() => setActiveCard(activeCard === 'objectives' ? null : 'objectives')} 
            className={`flex items-center gap-3 w-full px-3 py-2.5 rounded-lg text-sm font-mono uppercase tracking-wider transition-all border ${activeCard === 'objectives' ? 'bg-red-500/20 border-red-500/50 text-red-300' : 'bg-slate-800 border-slate-700 text-slate-300 hover:bg-slate-700 hover:border-slate-500'}`}
          >
            <Target className="w-4 h-4 shrink-0" />
            <span>Missions</span>
          </button>
          <button 
            onClick={() => setActiveCard(activeCard === 'enemies' ? null : 'enemies')} 
            className={`flex items-center gap-3 w-full px-3 py-2.5 rounded-lg text-sm font-mono uppercase tracking-wider transition-all border ${activeCard === 'enemies' ? 'bg-purple-500/20 border-purple-500/50 text-purple-300' : hasEnemies ? 'bg-red-500/20 border-red-500/50 text-red-400 animate-pulse hover:bg-red-500/30' : 'bg-slate-800 border-slate-700 text-slate-300 hover:bg-slate-700 hover:border-slate-500'}`}
          >
            <Skull className="w-4 h-4 shrink-0" />
            <span>Enemies {hasEnemies && `(${enemies.length})`}</span>
          </button>
        </div>
      </div>

      <div className="p-5 space-y-6 overflow-y-auto custom-scrollbar flex-1">
        {/* Vitals */}
        <div>
          <h3 className="flex items-center gap-2 text-xs font-mono text-slate-400 mb-3 uppercase tracking-widest">
            <Activity className="w-4 h-4 text-emerald-400" /> Vitals
          </h3>
          <div className="space-y-4">
            {/* HP Bar */}
            <div>
              <div className="flex justify-between text-xs font-mono mb-1">
                <span className="text-slate-400">Integrity (HP)</span>
                <span className={hp < maxHp * 0.3 ? "text-red-500 font-bold" : "text-emerald-400"}>
                  {hp} <span className="text-slate-600">/ {maxHp}</span>
                </span>
              </div>
              <div className="h-2 w-full bg-slate-950 rounded-full overflow-hidden border border-slate-800">
                <div className={`h-full transition-all duration-500 ${hp < maxHp * 0.3 ? "bg-red-500 shadow-[0_0_10px_rgba(239,68,68,0.5)]" : "bg-emerald-500"}`} style={{ width: `${maxHp > 0 ? (hp / maxHp) * 100 : 0}%` }} />
              </div>
            </div>
            
            {/* Energy Bar */}
            <div>
              <div className="flex justify-between text-xs font-mono mb-1">
                <span className="text-slate-400">Energy</span>
                <span className="text-blue-400">
                  {energy} <span className="text-slate-600">/ {maxEnergy}</span>
                </span>
              </div>
              <div className="h-2 w-full bg-slate-950 rounded-full overflow-hidden border border-slate-800">
                <div className="h-full bg-blue-500 transition-all duration-500 shadow-[0_0_10px_rgba(59,130,246,0.5)]" style={{ width: `${maxEnergy > 0 ? (energy / maxEnergy) * 100 : 0}%` }} />
              </div>
            </div>
          </div>
        </div>

        {/* Core Stats */}
        <div className="grid grid-cols-2 gap-2">
          <div className="bg-slate-900 border border-slate-800 p-3 rounded-lg flex flex-col items-center justify-center relative overflow-hidden group">
            <Zap className="w-4 h-4 text-amber-500 mb-1 opacity-50 group-hover:opacity-100 transition-opacity" />
            <span className="text-xs font-mono text-slate-500 uppercase">Power</span>
            <span className="text-lg font-bold text-slate-200">{power}</span>
          </div>
          <div className="bg-slate-900 border border-slate-800 p-3 rounded-lg flex flex-col items-center justify-center relative overflow-hidden group">
            <Shield className="w-4 h-4 text-emerald-500 mb-1 opacity-50 group-hover:opacity-100 transition-opacity" />
            <span className="text-xs font-mono text-slate-500 uppercase">Defense</span>
            <span className="text-lg font-bold text-slate-200">{defense}</span>
          </div>
        </div>

        {/* Special Ability */}
        <div>
          <button
            disabled={isStreaming}
            onClick={() => submitAction("SPECIAL")}
            className="w-full relative group overflow-hidden rounded-lg border border-purple-500/30 bg-purple-500/10 p-4 transition-all hover:bg-purple-500/20 disabled:opacity-50"
          >
            <div className="absolute inset-0 bg-gradient-to-r from-purple-500/0 via-purple-500/10 to-purple-500/0 translate-x-[-100%] group-hover:translate-x-[100%] transition-transform duration-1000" />
            <div className="flex items-center justify-center gap-3 relative z-10">
              <DatabaseZap className="w-5 h-5 text-purple-400 group-hover:scale-110 transition-transform" />
              <span className="font-mono text-sm font-bold text-purple-100 uppercase tracking-widest">
                Deploy {specialAbilities || "Special"}
              </span>
            </div>
          </button>
        </div>

        {/* Inventory */}
        <div>
          <h3 className="flex items-center gap-2 text-xs font-mono text-slate-400 mb-3 uppercase tracking-widest">
            <Package className="w-4 h-4 text-amber-600" /> Inventory
          </h3>
          {inventory.length === 0 ? (
            <div className="bg-slate-900/50 border border-slate-800/50 rounded-lg p-4 text-center">
              <p className="text-xs text-slate-600 font-mono">Empty</p>
            </div>
          ) : (
            <ul className="space-y-2">
              {inventory.map((item, idx) => (
                <li key={idx} className="bg-slate-900 border border-slate-800 p-2 rounded-lg flex items-center justify-between group hover:border-slate-700 transition-colors">
                  <span className="text-xs font-mono text-slate-300 uppercase flex items-center gap-2">
                    <div className="w-1.5 h-1.5 rounded-full bg-amber-500/50" />
                    {item}
                  </span>
                  <button
                    disabled={isStreaming}
                    onClick={() => submitAction(`USE ${item}`)}
                    className="opacity-0 group-hover:opacity-100 px-2 py-1 bg-slate-800 hover:bg-slate-700 text-[10px] font-mono text-slate-300 uppercase rounded transition-all disabled:opacity-50"
                  >
                    Use
                  </button>
                </li>
              ))}
            </ul>
          )}
        </div>
      </div>
    </aside>
  );
}

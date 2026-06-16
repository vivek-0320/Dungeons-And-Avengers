"use client";

import { useState, useEffect } from "react";
import { motion } from "framer-motion";
import useIdStore from "@/store/useSessionStore";
import usePlayerDataStore from "@/store/usePlayerDataStore";
import { useRouter } from "next/navigation";
import { API_BASE_URL } from "@/lib/api";

interface Hero {
  heroName: string;
  hp: number;
  energy: number;
  power: number;
  defense: number;
  agility: number;
  specialAbilities: string;
}

const ChooseAvenger = () => {
  const [avengers, setAvengers] = useState<Hero[]>([]);
  const [selectedHero, setSelectedHero] = useState<Hero | null>(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    async function fetchHeroes() {
      try {
        const response = await fetch(`${API_BASE_URL}/api/game/heroes`);
        if (!response.ok) throw new Error("Failed to fetch heroes");
        const data = await response.json();

        const mappedHeroes = data.map((hero: {
          name: string;
          hp: number;
          energy: number;
          power: number;
          defense: number;
          agility: number;
          special: string;
        }) => ({
          heroName: hero.name,
          hp: hero.hp,
          energy: hero.energy,
          power: hero.power * 10,
          defense: hero.defense * 10,
          agility: hero.agility * 10,
          specialAbilities: hero.special || "None",
        }));

        setAvengers(mappedHeroes);
        if (mappedHeroes.length > 0) {
          setSelectedHero(mappedHeroes[0]);
        }
      } catch (err) {
        console.error(err);
      } finally {
        setLoading(false);
      }
    }
    fetchHeroes();
  }, []);

  const router = useRouter();

  async function startGame() {
    if (!selectedHero) return;

    const body = {
      sessionId: useIdStore.getState().sessionId,
      heroName: selectedHero.heroName,
    };

    const response = await fetch(`${API_BASE_URL}/api/game/create-player`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(body),
    });

    if (!response.ok) {
      console.error("Failed to create player:", await response.text());
      return;
    }

    const data = await response.json();
    const playerStore = usePlayerDataStore.getState();

    playerStore.setPlayerId(data.playerId);
    playerStore.setHeroName(data.heroName);
    playerStore.setHp(data.hp);
    playerStore.setMaxHp(selectedHero.hp);
    playerStore.setEnergy(selectedHero.energy);
    playerStore.setMaxEnergy(selectedHero.energy);
    playerStore.setPower(selectedHero.power);
    playerStore.setDefense(selectedHero.defense);
    playerStore.setAgility(selectedHero.agility);
    playerStore.setInventory(data.inventory);

    router.push("/game");
  }

  if (loading) {
    return (
      <div className="min-h-screen bg-neutral-950 text-white p-8 pt-24 font-sans flex justify-center items-center selection:bg-red-500/30">
        <div className="flex flex-col items-center gap-4">
          <div className="w-8 h-8 rounded-full bg-red-500 animate-pulse"></div>
          <p className="text-xl font-mono text-red-500 uppercase tracking-widest">Initializing Tactical Database...</p>
        </div>
      </div>
    );
  }

  if (!selectedHero) {
    return (
      <div className="min-h-screen bg-neutral-950 text-white p-8 pt-24 font-sans flex justify-center items-center selection:bg-red-500/30">
        <p className="text-xl font-mono text-neutral-500 uppercase tracking-widest">No Operatives Available</p>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-neutral-950 text-white p-8 pt-24 font-sans selection:bg-red-500/30">
      <div className="max-w-7xl mx-auto">
        {/* Header Section */}
        <div className="mb-12">
          <h1 className="text-4xl md:text-5xl font-bold uppercase tracking-wider text-transparent bg-clip-text bg-gradient-to-r from-red-500 to-orange-400">
            Select Your Commander
          </h1>
          <p className="text-neutral-400 mt-2 text-lg">
            Choose your tactical leader.
          </p>
        </div>

        <div className="grid grid-cols-1 lg:grid-cols-3 gap-12">
          {/* LEFT COLUMN: Roster Grid (Takes up 2/3 of the space on desktop) */}
          <div className="lg:col-span-2 grid grid-cols-2 md:grid-cols-3 gap-4">
            {avengers.map((hero, index) => {
              const isSelected = selectedHero?.heroName === hero.heroName;
              return (
                <motion.button
                  key={hero.heroName}
                  initial={{ opacity: 0, y: 20 }}
                  animate={{ opacity: 1, y: 0 }}
                  transition={{ delay: index * 0.05 }}
                  onClick={() => setSelectedHero(hero)}
                  className={`relative overflow-hidden p-6 rounded-xl border text-left transition-all duration-300 ${isSelected
                      ? "border-red-500 bg-red-950/30 shadow-[0_0_20px_rgba(239,68,68,0.2)]"
                      : "border-neutral-800 bg-neutral-900/50 hover:border-neutral-600 hover:bg-neutral-800"
                    }`}
                >
                  <h3
                    className={`text-xl font-bold ${isSelected ? "text-red-400" : "text-white"}`}
                  >
                    {hero.heroName}
                  </h3>
                  <p className="text-sm text-neutral-500 mt-1">HP: {hero.hp}</p>

                  {/* Decorative corner accent if selected */}
                  {isSelected && (
                    <div className="absolute top-0 right-0 w-8 h-8 bg-gradient-to-bl from-red-500 to-transparent opacity-50"></div>
                  )}
                </motion.button>
              );
            })}
          </div>

          {/* RIGHT COLUMN: Active Hero Details (Sticky on scroll) */}
          <div className="lg:col-span-1">
            <motion.div
              key={selectedHero.heroName} // Forces re-animation when hero changes
              initial={{ opacity: 0, x: 20 }}
              animate={{ opacity: 1, x: 0 }}
              className="sticky top-24 bg-neutral-900 border border-neutral-800 rounded-2xl p-8"
            >
              <h2 className="text-3xl font-black uppercase mb-6 border-b border-neutral-800 pb-4">
                {selectedHero.heroName}
              </h2>

              {/* Stats Section */}
              <div className="space-y-6 mb-8">
                <StatBar
                  label="Health Points (HP)"
                  value={selectedHero.hp}
                  max={200}
                  color="bg-green-500"
                />
                <StatBar
                  label="Power"
                  value={selectedHero.power}
                  max={120}
                  color="bg-red-500"
                />
                <StatBar
                  label="Defense"
                  value={selectedHero.defense}
                  max={120}
                  color="bg-blue-500"
                />
                <StatBar
                  label="Agility"
                  value={selectedHero.agility}
                  max={120}
                  color="bg-yellow-500"
                />
              </div>

              {/* Special Abilities Section */}
              <div>
                <h4 className="text-sm tracking-widest text-neutral-500 uppercase mb-4">
                  Tactical Abilities
                </h4>
                <div className="flex flex-wrap gap-2">
                  {selectedHero.specialAbilities.split(", ").map((ability) => (
                    <span
                      key={ability}
                      className="px-3 py-1.5 bg-neutral-950 border border-neutral-700 rounded-md text-sm text-neutral-300"
                    >
                      {ability}
                    </span>
                  ))}
                </div>
              </div>

              {/* Action Button */}
              <button
                onClick={startGame}
                disabled={!selectedHero}
                className="w-full mt-10 bg-red-600 hover:bg-red-500 disabled:opacity-50 text-white font-bold py-4 rounded-xl transition-colors shadow-lg shadow-red-900/20"
              >
                CONFIRM DEPLOYMENT
              </button>
            </motion.div>
          </div>
        </div>
      </div>
    </div>
  );
};

// 3. A reusable UI component for the stat progress bars
const StatBar = ({
  label,
  value,
  max,
  color,
}: {
  label: string;
  value: number;
  max: number;
  color: string;
}) => {
  // Calculate percentage for the width (capped at 100%)
  const percentage = Math.min((value / max) * 100, 100);

  return (
    <div>
      <div className="flex justify-between text-sm mb-2">
        <span className="text-neutral-400 font-medium">{label}</span>
        <span className="font-bold">{value}</span>
      </div>
      <div className="h-2 w-full bg-neutral-950 rounded-full overflow-hidden">
        <motion.div
          initial={{ width: 0 }}
          animate={{ width: `${percentage}%` }}
          transition={{ duration: 0.5, ease: "easeOut" }}
          className={`h-full ${color}`}
        />
      </div>
    </div>
  );
};

export default ChooseAvenger;

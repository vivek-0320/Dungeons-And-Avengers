"use client";

import React, { useState, useRef, useEffect, useCallback } from "react";
import usePlayerDataStore from "@/store/usePlayerDataStore";
import useGameStateStore from "@/store/useGameStateStore";
import { streamSSE, fetchPlayerStatus, API_BASE_URL } from "@/lib/api";

import NarrativeChat from "@/components/game/NarrativeChat";
import TacticalHUD from "@/components/game/TacticalHUD";
import FloatingCardsOverlay from "@/components/game/FloatingCardsOverlay";

type Message = {
  id: string;
  role: "system" | "user" | "gm";
  content: string;
};

export default function GameInterface() {
  const [inputText, setInputText] = useState("");
  const [isStreaming, setIsStreaming] = useState(false);
  const [messages, setMessages] = useState<Message[]>([]);
  const [activeCard, setActiveCard] = useState<"avenger" | "how-to-play" | "objectives" | "enemies" | null>(null);
  const messagesEndRef = useRef<HTMLDivElement>(null);
  const hasStarted = useRef(false);

  // Player Store
  const {
    playerId,
    heroName,
    hp,
    maxHp,
    energy,
    maxEnergy,
    power,
    defense,
    status,
    specialAbilities,
    inventory,
    setHp,
    setEnergy,
    setMaxEnergy,
    setPower,
    setDefense,
    setStatus,
    setSpecialAbilities,
    setInventory,
  } = usePlayerDataStore();

  // Game State Store
  const {
    enemies,
    setRoomId,
    setRoomName,
    setRoomSummary,
    setExits,
    setEnemies,
    setAvailableLoot,
  } = useGameStateStore();

  const syncStatus = useCallback(async () => {
    if (!playerId) return;
    try {
      const state = await fetchPlayerStatus(playerId);
      setHp(state.hp);
      usePlayerDataStore.getState().setMaxHp(state.maxHp);
      setEnergy(state.energy);
      setMaxEnergy(state.maxEnergy);
      setPower(state.power);
      setDefense(state.defense);
      setStatus(state.status);
      setSpecialAbilities(state.specialAbilities || "");
      setInventory(state.inventory);
      
      setRoomId(state.roomId);
      setRoomName(state.roomName);
      setRoomSummary(state.roomSummary);
      setExits(state.exits);
      setEnemies(state.enemies);
      setAvailableLoot(state.availableLoot);
    } catch (err) {
      console.error("Status sync failed", err);
    }
  }, [
    playerId,
    setHp,
    setMaxEnergy,
    setEnergy,
    setPower,
    setDefense,
    setStatus,
    setSpecialAbilities,
    setInventory,
    setRoomId,
    setRoomName,
    setRoomSummary,
    setExits,
    setEnemies,
    setAvailableLoot,
  ]);

  useEffect(() => {
    if (hasStarted.current || !playerId) return;
    hasStarted.current = true;

    const gmMessageId = "gm-boot";
    setMessages([{ id: gmMessageId, role: "gm", content: "" }]);
    setIsStreaming(true);

    streamSSE(`${API_BASE_URL}/api/play/start`, { playerId }, (chunk) => {
      const cleanChunk = chunk.replace(/data:\s*/g, "");
      setMessages((prev) =>
        prev.map((m) =>
          m.id === gmMessageId ? { ...m, content: m.content + cleanChunk } : m,
        ),
      );
    })
      .then(syncStatus)
      .catch((err) => console.error("Boot stream failed:", err))
      .finally(() => setIsStreaming(false));
  }, [playerId, syncStatus]);

  useEffect(() => {
    messagesEndRef.current?.scrollIntoView({ behavior: "smooth" });
  }, [messages]);

  const submitAction = async (actionText: string) => {
    if (!actionText.trim() || isStreaming || !playerId) return;

    const userMsg: Message = {
      id: Date.now().toString(),
      role: "user",
      content: actionText,
    };
    setMessages((prev) => [...prev, userMsg]);
    setIsStreaming(true);

    const gmMessageId = (Date.now() + 1).toString();
    setMessages((prev) => [
      ...prev,
      { id: gmMessageId, role: "gm", content: "" },
    ]);

    try {
      await streamSSE(
        `${API_BASE_URL}/api/play/action`,
        { playerId, action: actionText },
        (chunk) => {
          const cleanChunk = chunk.replace(/data:\s*/g, "");
          setMessages((prev) =>
            prev.map((m) =>
              m.id === gmMessageId
                ? { ...m, content: m.content + cleanChunk }
                : m,
            ),
          );
        },
      );
      await syncStatus();
    } catch (err) {
      console.error("Action stream failed:", err);
    } finally {
      setIsStreaming(false);
    }
  };

  const handleActionSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    const text = inputText;
    setInputText("");
    submitAction(text);
  };

  return (
    <div className="flex-1 h-[calc(100vh-65px)] bg-slate-950 text-slate-300 font-sans flex flex-col md:flex-row overflow-hidden selection:bg-red-500/30 relative">
      <NarrativeChat 
        messages={messages}
        inputText={inputText}
        setInputText={setInputText}
        isStreaming={isStreaming}
        handleActionSubmit={handleActionSubmit}
        heroName={heroName}
        messagesEndRef={messagesEndRef}
        activeCard={activeCard}
        setActiveCard={setActiveCard}
      />

      <TacticalHUD 
        status={status}
        heroName={heroName}
        hp={hp}
        maxHp={maxHp}
        energy={energy}
        maxEnergy={maxEnergy}
        power={power}
        defense={defense}
        specialAbilities={specialAbilities}
        inventory={inventory}
        isStreaming={isStreaming}
        submitAction={submitAction}
        activeCard={activeCard}
        setActiveCard={setActiveCard}
        enemies={enemies}
      />

      <FloatingCardsOverlay 
        activeCard={activeCard}
        setActiveCard={setActiveCard}
        heroName={heroName}
        enemies={enemies}
      />

      <style dangerouslySetInnerHTML={{__html: `
        .custom-scrollbar::-webkit-scrollbar { width: 6px; }
        .custom-scrollbar::-webkit-scrollbar-track { background: transparent; }
        .custom-scrollbar::-webkit-scrollbar-thumb { background: #334155; border-radius: 6px; }
        .custom-scrollbar::-webkit-scrollbar-thumb:hover { background: #475569; }
      `}} />
    </div>
  );
}

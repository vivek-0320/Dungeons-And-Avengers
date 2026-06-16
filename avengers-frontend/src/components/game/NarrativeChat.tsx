import React from "react";
import { motion, AnimatePresence } from "framer-motion";
import { Send, Terminal, User, Info, Target } from "lucide-react";

type Message = {
  id: string;
  role: "system" | "user" | "gm";
  content: string;
};

interface NarrativeChatProps {
  messages: Message[];
  inputText: string;
  setInputText: (val: string) => void;
  isStreaming: boolean;
  handleActionSubmit: (e: React.FormEvent) => void;
  heroName: string;
  messagesEndRef: React.RefObject<HTMLDivElement | null>;
  activeCard: string | null;
  setActiveCard: (card: "avenger" | "game" | "objectives" | null) => void;
}

export default function NarrativeChat({
  messages,
  inputText,
  setInputText,
  isStreaming,
  handleActionSubmit,
  heroName,
  messagesEndRef,
  activeCard,
  setActiveCard
}: NarrativeChatProps) {
  return (
    <div className="flex-1 flex flex-col relative bg-[radial-gradient(ellipse_at_center,_var(--tw-gradient-stops))] from-slate-900 via-slate-950 to-black z-20">
      <div className="absolute inset-0 bg-[url('/grid.svg')] bg-center [mask-image:linear-gradient(180deg,white,rgba(255,255,255,0))] opacity-10 pointer-events-none"></div>
      <header className="bg-slate-900/80 backdrop-blur-md border-b border-slate-800 p-4 flex items-center justify-between z-10 shadow-lg">
        <div className="flex items-center gap-3">
          <Terminal className="text-red-500 w-5 h-5" />
          <span className="font-mono text-sm tracking-widest text-slate-100 uppercase">A.I. Director Comm Link</span>
        </div>
        <div className="flex items-center gap-4">
          <div className="flex items-center gap-2 font-mono text-xs pl-4">
            <span className="relative flex h-2 w-2">
              <span className={isStreaming ? "animate-ping absolute inline-flex h-full w-full rounded-full bg-amber-400 opacity-75" : ""}></span>
              <span className={`relative inline-flex rounded-full h-2 w-2 ${isStreaming ? "bg-amber-500" : "bg-emerald-500"}`}></span>
            </span>
            {isStreaming ? "RECEIVING..." : "IDLE"}
          </div>
        </div>
      </header>

      <div className="flex-1 overflow-y-auto p-6 max-w-6xl mx-auto w-full space-y-6 pb-24 custom-scrollbar relative z-10">
        <AnimatePresence initial={false}>
          {messages.map((msg) => (
            <motion.div
              key={msg.id}
              initial={{ opacity: 0, y: 10 }}
              animate={{ opacity: 1, y: 0 }}
              className={`flex flex-col ${msg.role === "user" ? "items-end" : "items-start"}`}
            >
              {msg.role === "system" && (
                <div className="w-full text-center mb-2">
                  <span className="inline-block bg-slate-900 border border-slate-800 text-slate-500 font-mono text-[10px] px-2 py-1 rounded uppercase tracking-widest">
                    {msg.content}
                  </span>
                </div>
              )}
              {msg.role === "user" && (
                <div className="max-w-[75%] bg-slate-800 border border-slate-700 text-slate-100 p-4 rounded-2xl rounded-tr-sm text-sm shadow-md">
                  <span className="flex items-center gap-2 text-[10px] text-blue-400 font-mono mb-1 uppercase tracking-wider">
                    {heroName || "Player"}
                  </span>
                  <span className="font-mono text-base">{msg.content}</span>
                </div>
              )}
              {msg.role === "gm" && (
                <div className="max-w-[85%] bg-slate-900/80 backdrop-blur-sm border border-slate-800 p-5 rounded-2xl rounded-tl-sm shadow-xl">
                  <span className="flex items-center gap-2 text-[10px] text-red-500 font-mono mb-2 uppercase tracking-wider">
                    A.I. Director
                  </span>
                  <p className="text-slate-300 leading-relaxed whitespace-pre-wrap text-[15px] font-medium">
                    {msg.content}
                    {isStreaming && msg.id === messages[messages.length - 1].id && (
                      <span className="inline-block w-2 h-4 ml-1 bg-red-500 animate-pulse align-middle" />
                    )}
                  </p>
                </div>
              )}
            </motion.div>
          ))}
        </AnimatePresence>
        <div ref={messagesEndRef} />
      </div>

      <div className="absolute bottom-0 left-0 w-full bg-gradient-to-t from-slate-950 via-slate-950/90 to-transparent p-6 z-20">
        <form onSubmit={handleActionSubmit} className="relative max-w-6xl mx-auto">
          <input
            type="text"
            value={inputText}
            onChange={(e) => setInputText(e.target.value)}
            disabled={isStreaming}
            placeholder="What do you want to do? (e.g. 'Look around', 'Move north', 'Engage hostiles')"
            className="w-full bg-slate-900/90 backdrop-blur border-2 border-slate-700 text-white rounded-xl pl-4 pr-12 py-4 text-base focus:outline-none focus:border-red-500 shadow-2xl font-mono transition-colors disabled:opacity-50"
          />
          <button
            type="submit"
            disabled={isStreaming || !inputText.trim()}
            className="absolute right-2 top-1/2 -translate-y-1/2 p-2.5 bg-red-600 hover:bg-red-500 text-white disabled:bg-slate-800 disabled:text-slate-500 rounded-lg transition-all shadow-lg"
          >
            <Send className="w-5 h-5" />
          </button>
        </form>
      </div>
    </div>
  );
}

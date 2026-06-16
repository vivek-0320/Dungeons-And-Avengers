"use client";

import React, { useState } from "react";
import { motion } from "framer-motion";
import { Send, Star, MessageSquareQuote } from "lucide-react";
import Link from "next/link";

export default function ReviewPage() {
  const [rating, setRating] = useState(0);
  const [hoverRating, setHoverRating] = useState(0);
  const [name, setName] = useState("");
  const [review, setReview] = useState("");

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    
    const subject = encodeURIComponent(`Game Review from ${name} - ${rating} Stars`);
    const body = encodeURIComponent(`Rating: ${rating}/5\n\nReview:\n${review}`);
    
    // Trigger default email client
    window.location.href = `mailto:vivek.kesarwani.dev@gmail.com?subject=${subject}&body=${body}`;
  };

  return (
    <div className="min-h-screen bg-slate-950 text-slate-300 font-sans selection:bg-red-500/30 flex flex-col">


      <main className="flex-1 flex items-center justify-center p-6 relative overflow-hidden">
        <div className="absolute top-1/2 left-1/2 -translate-x-1/2 -translate-y-1/2 w-full max-w-3xl aspect-square bg-red-500/5 rounded-full blur-[100px] pointer-events-none"></div>

        <motion.div 
          initial={{ opacity: 0, scale: 0.95 }}
          animate={{ opacity: 1, scale: 1 }}
          className="w-full max-w-xl bg-slate-900/80 backdrop-blur-xl border border-slate-800 rounded-3xl p-8 shadow-2xl relative z-10"
        >
          <div className="text-center mb-8">
            <div className="inline-flex items-center justify-center w-16 h-16 bg-red-500/10 rounded-2xl border border-red-500/20 text-red-500 mb-6">
              <MessageSquareQuote className="w-8 h-8" />
            </div>
            <h1 className="text-3xl font-black text-white uppercase tracking-wider mb-2">Leave a Review</h1>
            <p className="text-slate-400 text-sm">Tell us about your experience in the field, Operative.</p>
          </div>

          <form onSubmit={handleSubmit} className="space-y-6">
            {/* Rating */}
            <div className="flex flex-col items-center justify-center space-y-2 mb-8">
              <span className="text-xs font-mono tracking-widest text-slate-500 uppercase">Rate your experience</span>
              <div className="flex gap-2">
                {[1, 2, 3, 4, 5].map((star) => (
                  <button
                    key={star}
                    type="button"
                    onClick={() => setRating(star)}
                    onMouseEnter={() => setHoverRating(star)}
                    onMouseLeave={() => setHoverRating(0)}
                    className="focus:outline-none transition-transform hover:scale-110"
                  >
                    <Star 
                      className={`w-8 h-8 transition-colors ${
                        star <= (hoverRating || rating) 
                          ? "fill-amber-500 text-amber-500 drop-shadow-[0_0_10px_rgba(245,158,11,0.5)]" 
                          : "fill-transparent text-slate-700"
                      }`} 
                    />
                  </button>
                ))}
              </div>
            </div>

            <div className="space-y-4">
              <div>
                <label htmlFor="name" className="block text-xs font-mono tracking-widest text-slate-500 uppercase mb-2">Your Designation (Name)</label>
                <input
                  id="name"
                  type="text"
                  required
                  value={name}
                  onChange={(e) => setName(e.target.value)}
                  className="w-full bg-slate-950 border border-slate-800 rounded-xl px-4 py-3 text-white focus:outline-none focus:border-red-500 focus:ring-1 focus:ring-red-500 transition-all font-mono"
                  placeholder="Agent Romanoff"
                />
              </div>

              <div>
                <label htmlFor="review" className="block text-xs font-mono tracking-widest text-slate-500 uppercase mb-2">Mission Report (Review)</label>
                <textarea
                  id="review"
                  required
                  rows={4}
                  value={review}
                  onChange={(e) => setReview(e.target.value)}
                  className="w-full bg-slate-950 border border-slate-800 rounded-xl px-4 py-3 text-white focus:outline-none focus:border-red-500 focus:ring-1 focus:ring-red-500 transition-all resize-none custom-scrollbar font-mono"
                  placeholder="The AI Director provided excellent tactical support..."
                />
              </div>
            </div>

            <button
              type="submit"
              disabled={!rating || !name || !review}
              className="w-full flex items-center justify-center gap-3 bg-red-600 hover:bg-red-500 text-white font-bold uppercase tracking-wider py-4 rounded-xl transition-all disabled:opacity-50 disabled:cursor-not-allowed group"
            >
              <Send className="w-5 h-5 group-hover:translate-x-1 transition-transform" />
              Transmit Report
            </button>
            <p className="text-center text-[10px] text-slate-600 font-mono mt-4">
              This will open your default email client to send to vivek.kesarwani.dev@gmail.com
            </p>
          </form>
        </motion.div>
      </main>
      
      <style dangerouslySetInnerHTML={{__html: `
        .custom-scrollbar::-webkit-scrollbar { width: 4px; }
        .custom-scrollbar::-webkit-scrollbar-track { background: transparent; }
        .custom-scrollbar::-webkit-scrollbar-thumb { background: #334155; border-radius: 4px; }
        .custom-scrollbar::-webkit-scrollbar-thumb:hover { background: #475569; }
      `}} />
    </div>
  );
}

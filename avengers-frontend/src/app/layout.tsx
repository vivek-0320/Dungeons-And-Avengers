import type { Metadata } from "next";
import "./globals.css";
import Navbar from "@/components/Navbar";

export const metadata: Metadata = {
  title: "Dungeons & Avengers | Tactical Comm Link",
  description: "A tactical RPG powered by AI and Spring Boot.",
};

export default function RootLayout({
  children,
}: Readonly<{
  children: React.ReactNode;
}>) {
  return (
    <html lang="en">
      <body className="min-h-screen bg-slate-950 text-slate-300 font-sans selection:bg-red-500/30 selection:text-red-200 flex flex-col custom-scrollbar">
        <Navbar />
        {children}
      </body>
    </html>
  );
}

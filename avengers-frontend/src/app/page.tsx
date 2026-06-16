import Hero from "@/features/Hero";
import HowToPlay from "@/features/HowToPlay";
import GameStory from "@/features/GameStory";

export default function Home() {
  return (
    <main className="flex flex-col min-h-screen">
      <Hero />
      <GameStory />
      <HowToPlay />
    </main>
  );
}

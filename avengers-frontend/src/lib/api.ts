export const API_BASE_URL = process.env.NEXT_PUBLIC_API_BASE_URL ?? "http://localhost:8080";

export async function streamSSE(
  url: string,
  body: unknown,
  onChunk: (text: string) => void
) {
  const response = await fetch(url, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(body),
  });

  if (!response.ok || !response.body) {
    throw new Error(`Stream request failed: ${response.status}`);
  }

  const reader = response.body.getReader();
  const decoder = new TextDecoder();
  let buffer = "";

  while (true) {
    const { done, value } = await reader.read();
    if (done) break;

    buffer += decoder.decode(value, { stream: true });
    const events = buffer.split("\n\n");
    buffer = events.pop() ?? ""; // keep partial event for next loop

    for (const raw of events) {
      const text = raw.startsWith("data:") ? raw.slice(5) : raw;
      if (text.length > 0) onChunk(text);
    }
  }
}

export async function fetchPlayerStatus(playerId: string) {
  const res = await fetch(`${API_BASE_URL}/api/game/player/${playerId}/status`);
  if (!res.ok) throw new Error(`Status fetch failed: ${res.status}`);
  return res.json() as Promise<{
    hp: number;
    maxHp: number;
    energy: number;
    maxEnergy: number;
    power: number;
    defense: number;
    agility: number;
    status: string;
    specialAbilities: string;
    roomId: string;
    roomName: string;
    roomSummary: string;
    exits: Record<string, string>;
    enemies: Array<{ name: string; templateId: string; hp: number; maxHp: number }>;
    availableLoot: string[];
    inventory: string[];
  }>;
}
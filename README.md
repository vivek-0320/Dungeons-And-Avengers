#  Dungeon-And-Avengers 🦸‍♂️

Welcome to **Dungeons & Avengers**, an interactive, AI-driven text-based RPG where you take on the role of your favorite Avengers! Powered by modern web technologies and Large Language Models (LLMs), this game offers an immersive storytelling experience combined with deterministic RPG mechanics.

---

## 🎮 The Game

In this, you select an Avenger (e.g., Iron Man, Captain America, Thor, Black Widow) and navigate through various rooms, battling enemies, collecting loot, and utilizing unique special abilities. 

The game blends:
- **Deterministic RPG Mechanics**: HP, energy, inventory, movement, and combat logic are handled deterministically by the game engine.
- **AI-Driven Storytelling**: The narrative, enemy descriptions, and combat flavor text are generated in real-time by LLMs (OpenAI or local Ollama), acting as your personal Dungeon Master. Each Avenger has a unique AI agent that tailors the narrative to their specific persona and abilities.

## 🕹️ How to Play

1. **Select your Avenger**: Choose from a roster of iconic heroes.
2. **Start the Session**: The AI will set the scene for your starting room.
3. **Take Actions**: You can perform actions by submitting commands through the interface. Common actions include:
   - `move <direction>` (e.g., North, South, East, West)
   - `attack <target>`
   - `special` (Use your hero's unique ability)
   - `loot` (Pick up items in the room)
   - `pickup <item>` / `use <item>`
4. **Real-time Responses**: The game uses Server-Sent Events (SSE) to stream the AI's narration back to you in real-time, just like a live storyteller.

---

## 🏗️ Architecture

The project is divided into two main components: a Next.js frontend and a Spring Boot backend.

### Frontend Architecture (`avengers-frontend`)
A modern, responsive, and dynamic user interface built for real-time text streaming.
- **Framework**: Next.js 15+ (App Router) with React 19.
- **Styling**: Tailwind CSS 4 for utility-first styling.
- **Animations**: Framer Motion for smooth micro-animations and transitions.
- **State Management**: Zustand for lightweight, fast state management.
- **Communication**: Uses SSE (Server-Sent Events) to consume real-time text streams from the backend API.

### Backend Architecture (`avengers-backend`)
A robust, scalable Java backend that orchestrates game state and AI interactions. The core design principle: **Java owns every mechanic, the LLM only narrates.**

The model never rolls dice, decides damage, moves the player, or grants items. A deterministic engine resolves every action and hands the LLM a factual result to dramatize. This ensures combat outcomes are reproducible, state is consistent, and even smaller local models can narrate reliably because they never have to do math.

```text
Player free text
       │
       ▼
┌─────────────┐     ┌──────────────┐     ┌────────────┐
│ IntentService│────▶│IntentResolver│────▶│  Narrator   │
│ (parse)      │     │ (resolve)    │     │  (stream)   │
└─────────────┘     └──────────────┘     └────────────┘
   LLM call #1        Pure Java            LLM call #2
   text → action       engine               result → prose
                        │
          ┌─────────────┼─────────────┐
          ▼             ▼             ▼
     CombatService MovementService InventoryService
```

#### The LLM Layer (Parse → Resolve → Narrate)
- **Parse (`IntentService`)**: The LLM classifies free text into a typed action (ATTACK, MOVE, USE_ITEM, etc.) and enforces the hero's capability profile. If a hero tries to do something impossible (like Thor hacking a console), the parse returns `CANT` and no state is touched.
- **Resolve (`IntentResolver`)**: The typed action routes to the pure Java deterministic engine. Dice rolls, damage calculations, status effects, and loot are handled here. The engine returns a structured text result with exact numbers.
- **Narrate (`AgentService`)**: The Game Master persona streams cinematic prose from the result via Server-Sent Events (SSE). It sees the hero's name and the ground-truth state panel but never touches a number.

#### Deterministic Game Engine
- **Combat System**: A robust d20-based combat loop. Hits and damage are calculated using Java (`ThreadLocalRandom`). Status effects (STUNNED, POISONED) and energy costs are strictly managed.
- **Special Abilities**: Implemented using the Strategy pattern (`SpecialAbility` interface). New abilities can be added as single beans without touching the core engine.
- **World Model**: A server-owned room graph loaded from JSON data that validates room exits and locked doors on boot, guaranteeing the LLM cannot hallucinate rooms or teleport the player.
- **Lore & RAG**: Context documents (like room atmospheres) are strictly separated from mechanical data and ingested into a vector store (pgvector). The narrator pulls flavor from this lore, but the engine handles the truth.

- **Stack Details**: Spring Boot 4, Spring AI 2.0.0-M6, Hibernate 7, Java 21, PostgreSQL 16 (pgvector).

---

## 🛠️ Necessary Things (Prerequisites)

To run this project locally, you will need:
- **Java 21**: For compiling and running the Spring Boot backend.
- **Node.js (v20+) & npm**: For the Next.js frontend.
- **Docker**: To run the PostgreSQL database with the pgvector extension via Docker Compose.
- **API Keys / Local AI**: 
  - An OpenAI API Key (`OPENAI_API_KEY`) **OR**
  - A local installation of [Ollama](https://ollama.com/) running a compatible model.

---

## 🚀 How to Clone and Contribute

### 1. Clone the Repository
```bash
git clone https://github.com/your-username/avengers-command-orchestrator.git
cd dungeon-and-avengers
```

### 2. Backend Setup
1. Navigate to the backend directory:
   ```bash
   cd avengers-backend
   ```
2. Start the database using Docker Compose:
   ```bash
   docker compose up -d
   ```
3. Configure your environment variables. Create or update the `.env` file in `avengers-backend`:
   ```env
   POSTGRES_USER=postgres
   POSTGRES_PASSWORD=your_password
   OPENAI_API_KEY=your_openai_api_key
   ```
4. Run the Spring Boot application using Maven Wrapper:
   ```bash
   ./mvnw spring-boot:run
   ```

### 3. Frontend Setup
1. Open a new terminal and navigate to the frontend directory:
   ```bash
   cd avengers-frontend
   ```
2. Install dependencies:
   ```bash
   npm install
   ```
3. Run the development server:
   ```bash
   npm run dev
   ```
4. Open your browser and navigate to `http://localhost:3000`.

### 4. Contributing
Contributions are welcome! Whether it's adding new Avengers, expanding the map, enhancing the AI prompts, or improving the UI.
1. Fork the project.
2. Create your feature branch (`git checkout -b feature/AmazingFeature`).
3. Commit your changes (`git commit -m 'Add some AmazingFeature'`).
4. Push to the branch (`git push origin feature/AmazingFeature`).
5. Open a Pull Request.

---
*Assemble your team and dive into the adventure!*

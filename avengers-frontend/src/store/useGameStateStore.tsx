import {create} from 'zustand';

interface GameStateStore {
    roomId: string;
    roomName: string;
    roomSummary: string;
    exits: Record<string, string>;
    enemies: Array<{ name: string; templateId: string; hp: number; maxHp: number }>;
    availableLoot: string[];
    currentLevel: number;
    setRoomId: (newRoomId: string) => void;
    setRoomName: (newName: string) => void;
    setRoomSummary: (newSummary: string) => void;
    setExits: (newExits: Record<string, string>) => void;
    setEnemies: (newEnemies: Array<{ name: string; templateId: string; hp: number; maxHp: number }>) => void;
    setAvailableLoot: (newItems: string[]) => void;
    setCurrentLevel: (newLevel: number) => void;
}

const useGameStateStore = create<GameStateStore>((set) => ({
    roomId: '',
    roomName: '',
    roomSummary: '',
    exits: {},
    enemies: [],
    availableLoot: [],
    currentLevel: 1,
    setRoomId: (newRoomId) => set({roomId: newRoomId}),
    setRoomName: (newName) => set({roomName: newName}),
    setRoomSummary: (newSummary) => set({roomSummary: newSummary}),
    setExits: (newExits) => set({exits: newExits}),
    setEnemies: (newEnemies) => set({enemies: newEnemies}),
    setAvailableLoot: (newItems) => set({availableLoot: newItems}),
    setCurrentLevel: (newLevel) => set({currentLevel: newLevel}),
}));    

export default useGameStateStore;
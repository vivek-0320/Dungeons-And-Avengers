import {create} from 'zustand';

interface PlayerData {
    playerId: string,
    heroName: string,
    maxHp: number,
    hp: number,
    energy: number,
    maxEnergy: number,
    power: number,
    defense: number,
    agility: number,
    status: string,
    specialAbilities: string,
    inventory: string[],
    setPlayerId: (newPlayerId: string) => void;
    setHeroName: (newHeroName: string) => void;
    setMaxHp: (newMaxHp: number) => void;
    setHp: (newHp: number) => void;
    setEnergy: (newEnergy: number) => void;
    setMaxEnergy: (newMaxEnergy: number) => void;
    setPower: (newPower: number) => void;
    setDefense: (newDefense: number) => void;
    setAgility: (newAgility: number) => void;           
    setStatus: (newStatus: string) => void;
    setSpecialAbilities: (newSpecialAbilities: string) => void;
    setInventory: (newInventory: string[]) => void;
}   
    
const usePlayerDataStore = create<PlayerData>((set) => ({
    playerId: '',
    heroName: '',   
    maxHp: 0,
    hp: 0,
    energy: 0,
    maxEnergy: 0,
    power: 0,
    defense: 0,
    agility: 0,
    status: 'ALIVE',
    specialAbilities: '',
    inventory: [],
    setPlayerId: (newPlayerId) => set({playerId: newPlayerId}),
    setHeroName: (newHeroName) => set({heroName: newHeroName}),
    setMaxHp: (newMaxHp) => set({maxHp: newMaxHp}),
    setHp: (newHp) => set({hp: newHp}),
    setEnergy: (newEnergy) => set({energy: newEnergy}),
    setMaxEnergy: (newMaxEnergy) => set({maxEnergy: newMaxEnergy}),
    setPower: (newPower) => set({power: newPower}),
    setDefense: (newDefense) => set({defense: newDefense}),
    setAgility: (newAgility) => set({agility: newAgility}),
    setStatus: (newStatus) => set({status: newStatus}),
    setSpecialAbilities: (newSpecialAbilities) => set({specialAbilities: newSpecialAbilities}),
    setInventory: (newInventory) => set({inventory: newInventory}),
}));

export default usePlayerDataStore;

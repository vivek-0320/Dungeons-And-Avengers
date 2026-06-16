import {create} from 'zustand';

interface IdStore {
  sessionId: string;
  setSessionId: (newSessionId: string) => void;
}

const useIdStore = create<IdStore>((set) => ({
  sessionId: '',
  setSessionId: (newSessionId) => set({sessionId: newSessionId}),
}));

export default useIdStore;
import { create } from 'zustand';
import { Ball, ChatMessage, LeaderboardEntry, Scoreboard } from '../api/types';

interface MatchStore {
  balls: Ball[];
  scoreboard: Scoreboard | null;
  chatMessages: ChatMessage[];
  leaderboard: LeaderboardEntry[];

  setBalls: (balls: Ball[]) => void;
  addBall: (ball: Ball) => void;
  setScoreboard: (scoreboard: Scoreboard) => void;
  setChatMessages: (messages: ChatMessage[]) => void;
  addChatMessage: (message: ChatMessage) => void;
  setLeaderboard: (entries: LeaderboardEntry[]) => void;
  updateBallCommentary: (seq: number, commentary: string) => void;
  reset: () => void;
}

export const useMatchStore = create<MatchStore>((set) => ({
  balls: [],
  scoreboard: null,
  chatMessages: [],
  leaderboard: [],

  setBalls: (balls: Ball[]) =>
    set({
      balls: [...balls].sort((a, b) => b.seq - a.seq),
    }),

  addBall: (ball: Ball) =>
    set((state) => {
      if (state.balls.some((b) => b.seq === ball.seq)) {
        return state;
      }
      return {
        balls: [ball, ...state.balls].sort((a, b) => b.seq - a.seq),
      };
    }),

  setScoreboard: (scoreboard: Scoreboard) =>
    set({ scoreboard }),

  setChatMessages: (messages: ChatMessage[]) =>
    set((state) => {
      const sorted = [...messages].sort((a, b) => a.id - b.id);
      if (
        sorted.length === state.chatMessages.length &&
        sorted.every((m, i) => m.id === state.chatMessages[i]?.id)
      ) {
        return state;
      }
      return { chatMessages: sorted };
    }),

  addChatMessage: (message: ChatMessage) =>
    set((state) => {
      if (state.chatMessages.some((m) => m.id === message.id)) {
        return state;
      }
      return {
        chatMessages: [...state.chatMessages, message].sort((a, b) => a.id - b.id),
      };
    }),

  setLeaderboard: (entries: LeaderboardEntry[]) =>
    set({ leaderboard: entries }),

  updateBallCommentary: (seq: number, commentary: string) =>
    set((state) => ({
      balls: state.balls.map((ball) =>
        ball.seq === seq ? { ...ball, commentary } : ball
      ),
    })),

  reset: () =>
    set({
      balls: [],
      scoreboard: null,
      chatMessages: [],
      leaderboard: [],
    }),
}));

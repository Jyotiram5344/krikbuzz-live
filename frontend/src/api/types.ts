export interface User {
  userId: string;
  name: string;
  email: string;
  role: string;
  token: string;
}

export interface Match {
  id: string;
  title: string;
  teamA: string;
  teamB: string;
  status: 'LIVE' | 'COMPLETED' | 'SCHEDULED';
  currentInnings: number;
  nextSeq: number;
  oversLimit: number;
  createdAt: string;
  updatedAt: string;
}

export interface Ball {
  id: number;
  matchId: string;
  seq: number;
  innings: number;
  overNumber: number;
  ballInOver: number;
  batter: string;
  bowler: string;
  runsOffBat: number;
  extras: number;
  extraType?: string;
  isLegal: boolean;
  isWicket: boolean;
  dismissalType?: string;
  commentary?: string;
  createdAt: string;
}

export interface Scoreboard {
  matchId: string;
  title: string;
  teamA: string;
  teamB: string;
  status: string;
  currentInnings: number;
  innings_1: InningsScoreboard;
  innings_2: InningsScoreboard;
}

export interface InningsScoreboard {
  runs: number;
  wickets: number;
  overs: string;
  run_rate: number;
  current_batter: string;
  current_bowler: string;
  last_6_balls: string;
}

export interface Prediction {
  id: number;
  matchId: string;
  userId: string;
  innings: number;
  overNumber: number;
  bucket: '0-5' | '6-10' | '11+';
  pointsAwarded?: number;
  createdAt: string;
}

export interface LeaderboardEntry {
  user_id: string;
  name: string;
  total_points: number;
}

export interface ChatMessage {
  id: number;
  matchId: string;
  userId: string;
  userName: string;
  text: string;
  createdAt: string;
}

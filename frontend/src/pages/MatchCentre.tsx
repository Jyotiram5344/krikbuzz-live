import { useState, useEffect, useMemo } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { apiClient } from '../api/client';
import { useMatchSocket } from '../hooks/useMatchSocket';
import { useMatchStore } from '../store/store';
import { useAuth } from '../hooks/useAuth';
import { Ball, ChatMessage, LeaderboardEntry } from '../api/types';
import Scoreboard from '../components/Scoreboard';
import BallFeed from '../components/BallFeed';
import PredictionCard from '../components/PredictionCard';
import Leaderboard from '../components/Leaderboard';
import FanChat from '../components/FanChat';
import AskMatch from '../components/AskMatch';

interface MatchCentreProps {
  onOpenAuth: () => void;
}

export default function MatchCentre({ onOpenAuth }: MatchCentreProps) {
  const { matchId = 'demo' } = useParams();
  const navigate = useNavigate();
  const { user, isAuthenticated, logout } = useAuth();
  const [tab, setTab] = useState<'live' | 'predict' | 'chat' | 'ask'>('live');
  const [loading, setLoading] = useState(true);
  const [innings, setInnings] = useState(1);

  const {
    setBalls,
    addBall,
    setScoreboard,
    updateBallCommentary,
    addChatMessage,
    setLeaderboard,
    reset,
  } = useMatchStore();

  const socketCallbacks = useMemo(
    () => ({
      onBallReceived: (ball: Ball) => addBall(ball),
      onCommentaryReceived: (seq: number, commentary: string) => updateBallCommentary(seq, commentary),
      onChatReceived: (message: ChatMessage) => addChatMessage(message),
      onLeaderboardReceived: (entries: LeaderboardEntry[]) => setLeaderboard(entries),
    }),
    [addBall, updateBallCommentary, addChatMessage, setLeaderboard]
  );

  const { connected, reconnecting } = useMatchSocket(matchId, socketCallbacks);

  useEffect(() => {
    let active = true;
    let latestSeq = 0;
    reset();

    const extractBalls = (data: any): Ball[] =>
      Array.isArray(data) ? data : Array.isArray(data?.balls) ? data.balls : [];

    const fetchInitial = async () => {
      try {
        const [ballsRes, scoreboardRes] = await Promise.all([
          apiClient.getBalls(matchId, 0),
          apiClient.getScoreboard(matchId),
        ]);
        if (!active) return;
        const ballsData = extractBalls(ballsRes.data);
        if (ballsData.length > 0) {
          latestSeq = Math.max(...ballsData.map((b) => b.seq));
        }
        setBalls(ballsData);
        setScoreboard(scoreboardRes.data);
        if (scoreboardRes.data?.currentInnings) {
          setInnings(scoreboardRes.data.currentInnings);
        }
      } catch (error) {
        console.error('Failed to fetch match data:', error);
      } finally {
        if (active) setLoading(false);
      }
    };

    const refreshIncremental = async () => {
      if (document.visibilityState !== 'visible') return;
      try {
        const currentBalls = useMatchStore.getState().balls;
        if (currentBalls.length > 0 && currentBalls[0].seq > latestSeq) {
          latestSeq = currentBalls[0].seq;
        }
        const [ballsRes, scoreboardRes] = await Promise.all([
          apiClient.getBalls(matchId, latestSeq),
          apiClient.getScoreboard(matchId),
        ]);
        if (!active) return;
        const newBalls = extractBalls(ballsRes.data);
        newBalls.forEach((b) => {
          if (b.seq > latestSeq) latestSeq = b.seq;
          addBall(b);
        });
        setScoreboard(scoreboardRes.data);
        if (scoreboardRes.data?.currentInnings) {
          setInnings(scoreboardRes.data.currentInnings);
        }
      } catch (error) {
        console.error('Failed to refresh match data:', error);
      }
    };

    fetchInitial();
    const interval = setInterval(refreshIncremental, 8000);

    return () => {
      active = false;
      clearInterval(interval);
    };
  }, [matchId, setBalls, addBall, setScoreboard, reset]);

  if (loading) {
    return (
      <div className="flex items-center justify-center h-screen" role="status" aria-live="polite">
        <div className="text-center">
          <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-cricket-gold mx-auto mb-4"></div>
          <p className="text-cricket-gold">Loading match...</p>
        </div>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-cricket-dark">
      <header className="bg-gray-800 border-b border-gray-700 p-4">
        <div className="container mx-auto flex justify-between items-center gap-4">
          <div className="flex items-center gap-3">
            <button
              onClick={() => navigate('/')}
              aria-label="Back to matches"
              className="text-gray-400 hover:text-cricket-gold text-sm transition"
            >
              ← Matches
            </button>
            <h1 className="text-2xl font-bold text-cricket-gold">KrikBuzz Match Centre</h1>
          </div>
          <div className="flex items-center gap-4">
            <div className="flex items-center gap-2" aria-live="polite">
              <div
                className={`w-3 h-3 rounded-full ${
                  connected ? 'bg-green-500' : reconnecting ? 'bg-yellow-500' : 'bg-red-500'
                }`}
              ></div>
              <span className="text-sm text-gray-400">
                {connected ? 'Live' : reconnecting ? 'Reconnecting...' : 'Offline'}
              </span>
            </div>
            {isAuthenticated && user ? (
              <div className="flex items-center gap-2">
                <span className="text-sm text-gray-300 hidden sm:inline">{user.name}</span>
                <button
                  onClick={logout}
                  className="bg-gray-700 text-white px-3 py-1.5 rounded text-sm hover:bg-gray-600 transition"
                >
                  Logout
                </button>
              </div>
            ) : (
              <button
                onClick={onOpenAuth}
                className="bg-cricket-gold text-black px-3 py-1.5 rounded font-medium text-sm hover:opacity-90 transition"
              >
                Login
              </button>
            )}
          </div>
        </div>
      </header>

      <main className="container mx-auto px-4 py-6">
        <nav className="lg:hidden mb-6 flex gap-2 overflow-x-auto" aria-label="Match sections">
          {(['live', 'predict', 'chat', 'ask'] as const).map((t) => (
            <button
              key={t}
              onClick={() => setTab(t)}
              aria-pressed={tab === t}
              className={`px-4 py-2 rounded font-medium whitespace-nowrap transition ${
                tab === t
                  ? 'bg-cricket-gold text-black'
                  : 'bg-gray-800 text-gray-400 hover:bg-gray-700'
              }`}
            >
              {t === 'live' ? 'Live' : t === 'predict' ? 'Predict' : t === 'chat' ? 'Chat' : 'Ask'}
            </button>
          ))}
        </nav>

        <div className="lg:hidden">
          {tab === 'live' && (
            <div className="space-y-6">
              <Scoreboard />
              <BallFeed />
            </div>
          )}
          {tab === 'predict' && (
            <div className="space-y-6">
              <PredictionCard innings={innings} />
              <Leaderboard />
            </div>
          )}
          {tab === 'chat' && <FanChat />}
          {tab === 'ask' && <AskMatch innings={innings} />}
        </div>

        <div className="hidden lg:grid lg:grid-cols-3 gap-6">
          <div className="lg:col-span-2 space-y-6">
            <Scoreboard />
            <BallFeed />
          </div>

          <div className="space-y-6">
            <PredictionCard innings={innings} />
            <Leaderboard />
            <FanChat />
            <AskMatch innings={innings} />
          </div>
        </div>
      </main>
    </div>
  );
}

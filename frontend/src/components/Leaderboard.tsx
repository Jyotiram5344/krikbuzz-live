import { useEffect, useState } from 'react';
import { useParams } from 'react-router-dom';
import { apiClient } from '../api/client';
import { useMatchStore } from '../store/store';

export default function Leaderboard() {
  const { matchId = 'demo' } = useParams();
  const { leaderboard, setLeaderboard } = useMatchStore();
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const fetchLeaderboard = async () => {
      if (document.visibilityState !== 'visible') return;
      try {
        const response = await apiClient.getLeaderboard(matchId);
        if (Array.isArray(response.data)) {
          setLeaderboard(response.data);
        }
      } catch (error) {
        console.error('Failed to fetch leaderboard:', error);
      } finally {
        setLoading(false);
      }
    };

    fetchLeaderboard();
    const interval = setInterval(fetchLeaderboard, 15000);
    return () => clearInterval(interval);
  }, [matchId, setLeaderboard]);

  return (
    <section className="bg-gray-800 rounded-lg p-6 border border-gray-700" aria-label="Leaderboard">
      <h3 className="text-lg font-bold mb-4">Leaderboard</h3>

      {loading ? (
        <p className="text-gray-400 text-center">Loading...</p>
      ) : leaderboard.length === 0 ? (
        <p className="text-gray-400 text-center text-sm">No predictions scored yet</p>
      ) : (
        <ol className="space-y-2">
          {leaderboard.slice(0, 10).map((entry, idx) => (
            <li key={entry.user_id} className="flex justify-between items-center bg-gray-700 rounded p-2">
              <div className="flex items-center gap-3">
                <span className="text-cricket-gold font-bold w-6">#{idx + 1}</span>
                <span className="font-medium text-sm">{entry.name}</span>
              </div>
              <span className="text-cricket-gold font-bold">{entry.total_points}</span>
            </li>
          ))}
        </ol>
      )}
    </section>
  );
}

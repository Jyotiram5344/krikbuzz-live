import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { apiClient } from '../api/client';
import { Match } from '../api/types';
import { useAuth } from '../hooks/useAuth';

interface MatchLobbyProps {
  onOpenAuth: () => void;
}

export default function MatchLobby({ onOpenAuth }: MatchLobbyProps) {
  const [matches, setMatches] = useState<Match[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const navigate = useNavigate();
  const { user, isAuthenticated, logout } = useAuth();

  useEffect(() => {
    const fetchMatches = async () => {
      try {
        const response = await apiClient.getMatches();
        setMatches(Array.isArray(response.data) ? response.data : []);
      } catch (err) {
        console.error('Failed to fetch matches:', err);
        setError('Could not load matches. Make sure the backend is running on port 8080.');
      } finally {
        setLoading(false);
      }
    };

    fetchMatches();
  }, []);

  if (loading) {
    return (
      <div className="flex items-center justify-center h-screen">
        <div className="text-center">
          <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-cricket-gold mx-auto mb-4"></div>
          <p className="text-cricket-gold">Loading matches...</p>
        </div>
      </div>
    );
  }

  return (
    <div className="container mx-auto px-4 py-8">
      <div className="flex justify-between items-center mb-8">
        <h1 className="text-4xl font-bold text-cricket-gold">KrikBuzz</h1>
        <div className="flex items-center gap-3">
          {isAuthenticated && user ? (
            <>
              <span className="text-sm text-gray-300">{user.name}</span>
              <button
                onClick={logout}
                className="bg-gray-700 text-white px-4 py-2 rounded text-sm hover:bg-gray-600 transition"
              >
                Logout
              </button>
            </>
          ) : (
            <button
              onClick={onOpenAuth}
              className="bg-cricket-gold text-black px-4 py-2 rounded font-medium text-sm hover:opacity-90 transition"
            >
              Login / Sign Up
            </button>
          )}
        </div>
      </div>

      {error && (
        <div className="bg-red-900/40 border border-red-600 text-red-200 rounded-lg p-4 mb-6">
          {error}
        </div>
      )}

      {matches.length === 0 && !error ? (
        <p className="text-gray-400">No matches available right now.</p>
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
          {matches.map((match) => (
            <div
              key={match.id}
              className="bg-gray-800 rounded-lg p-6 cursor-pointer hover:bg-gray-700 transition border border-gray-700 hover:border-cricket-gold"
              onClick={() => navigate(`/match/${match.id}`)}
            >
              <h2 className="text-xl font-bold mb-2">{match.title}</h2>
              <p className="text-gray-400 mb-4">
                {match.teamA} vs {match.teamB}
              </p>
              <div className="flex justify-between items-center">
                <span className={`px-3 py-1 rounded text-sm font-medium ${
                  match.status === 'LIVE'
                    ? 'bg-red-600 text-white'
                    : match.status === 'COMPLETED'
                    ? 'bg-gray-600 text-white'
                    : 'bg-blue-600 text-white'
                }`}>
                  {match.status}
                </span>
                <span className="text-cricket-gold">→</span>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}

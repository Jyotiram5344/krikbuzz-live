import { useState, useEffect } from 'react';
import { useParams } from 'react-router-dom';
import { apiClient } from '../api/client';
import { useAuth } from '../hooks/useAuth';
import { useMatchStore } from '../store/store';

interface PredictionCardProps {
  innings: number;
}

export default function PredictionCard({ innings }: PredictionCardProps) {
  const { matchId = 'demo' } = useParams();
  const { isAuthenticated } = useAuth();
  const { scoreboard } = useMatchStore();
  const currentInningsScore = innings === 1 ? scoreboard?.innings_1 : scoreboard?.innings_2;
  const currentOver = currentInningsScore ? parseInt(currentInningsScore.overs.split('.')[0] || '0', 10) : 0;
  const suggestedOver = currentOver + 1;

  const [overNumber, setOverNumber] = useState(suggestedOver);
  const [bucket, setBucket] = useState<'0-5' | '6-10' | '11+'>('6-10');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  useEffect(() => {
    setOverNumber((prev) => (prev < suggestedOver ? suggestedOver : prev));
  }, [suggestedOver]);

  const handleSubmit = async () => {
    if (!isAuthenticated) {
      setError('Please login to place a prediction.');
      return;
    }

    setError('');
    setSuccess('');
    setLoading(true);

    try {
      await apiClient.createPrediction(matchId, innings, overNumber, bucket);
      setSuccess(`Prediction placed for Innings ${innings}, Over ${overNumber} (${bucket})!`);
      setOverNumber(overNumber + 1);
    } catch (err: any) {
      setError(err.response?.data?.message || 'Failed to place prediction');
    } finally {
      setLoading(false);
    }
  };

  return (
    <section className="bg-gray-800 rounded-lg p-6 border border-gray-700" aria-label="Over predictions">
      <div className="flex justify-between items-center mb-4">
        <h3 className="text-lg font-bold">Make Prediction</h3>
        <span className="text-xs text-gray-400">Next over: {suggestedOver}</span>
      </div>

      <div className="space-y-4">
        <div>
          <label htmlFor="prediction-over" className="block text-sm text-gray-400 mb-2">
            Over Number (Innings {innings})
          </label>
          <input
            id="prediction-over"
            type="number"
            value={overNumber}
            onChange={(e) => setOverNumber(Number(e.target.value))}
            min="0"
            className="w-full bg-gray-700 border border-gray-600 rounded px-3 py-2 text-white"
          />
        </div>

        <div>
          <span className="block text-sm text-gray-400 mb-2">Runs Bucket</span>
          <div className="grid grid-cols-3 gap-2" role="group" aria-label="Runs bucket options">
            {(['0-5', '6-10', '11+'] as const).map((b) => (
              <button
                key={b}
                type="button"
                onClick={() => setBucket(b)}
                aria-pressed={bucket === b}
                className={`py-2 rounded font-medium transition ${
                  bucket === b
                    ? 'bg-cricket-gold text-black'
                    : 'bg-gray-700 text-gray-300 hover:bg-gray-600'
                }`}
              >
                {b}
              </button>
            ))}
          </div>
        </div>

        {error && <p className="text-red-400 text-sm" role="alert">{error}</p>}
        {success && <p className="text-green-400 text-sm" role="status">{success}</p>}

        <button
          onClick={handleSubmit}
          disabled={loading}
          className="w-full bg-cricket-gold text-black font-medium py-2 rounded hover:opacity-90 disabled:opacity-50"
        >
          {loading ? 'Placing...' : 'Place Prediction'}
        </button>
      </div>
    </section>
  );
}

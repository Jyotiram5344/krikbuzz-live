import { useState } from 'react';
import { useParams } from 'react-router-dom';
import { apiClient } from '../api/client';
import { useAuth } from '../hooks/useAuth';

interface AskMatchProps {
  innings: number;
}

export default function AskMatch({ innings }: AskMatchProps) {
  const { matchId = 'demo' } = useParams();
  const { isAuthenticated } = useAuth();
  const [question, setQuestion] = useState('');
  const [answer, setAnswer] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  const handleAsk = async () => {
    if (!question.trim()) return;
    if (!isAuthenticated) {
      setError('Please login to ask the match.');
      return;
    }

    setLoading(true);
    setAnswer('');
    setError('');

    try {
      const response = await apiClient.askQuestion(matchId, question, innings);
      setAnswer(response.data.answer);
    } catch (err: any) {
      if (err.response?.status === 401) {
        setError('Please login to ask the match.');
      } else {
        setError(err.response?.data?.message || 'Failed to get answer. Please try again.');
      }
    } finally {
      setLoading(false);
    }
  };

  return (
    <section className="bg-gray-800 rounded-lg p-6 border border-gray-700" aria-label="Ask the match">
      <h3 className="text-lg font-bold mb-4">Ask the Match</h3>

      <div className="space-y-3">
        <textarea
          value={question}
          onChange={(e) => setQuestion(e.target.value)}
          placeholder="e.g. Who is the top scorer?"
          aria-label="Ask a question about the match"
          rows={3}
          className="w-full bg-gray-700 border border-gray-600 rounded px-3 py-2 text-sm text-white placeholder-gray-500 focus:border-cricket-gold resize-none"
        />

        <button
          onClick={handleAsk}
          disabled={loading || !question.trim()}
          className="w-full bg-cricket-gold text-black font-medium py-2 rounded hover:opacity-90 disabled:opacity-50"
        >
          {loading ? 'Thinking...' : 'Ask'}
        </button>

        {error && <p className="text-red-400 text-xs" role="alert">{error}</p>}

        {answer && (
          <div className="bg-gray-700 rounded p-3 text-sm border-l-2 border-cricket-gold" aria-live="polite">
            <p className="text-gray-200">{answer}</p>
          </div>
        )}
      </div>
    </section>
  );
}

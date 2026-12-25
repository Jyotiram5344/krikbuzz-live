import { useMatchStore } from '../store/store';

export default function BallFeed() {
  const { balls } = useMatchStore();

  return (
    <div className="bg-gray-800 rounded-lg p-6 border border-gray-700">
      <h3 className="text-lg font-bold mb-4">Ball Feed</h3>

      <div className="space-y-3 max-h-96 overflow-y-auto">
        {balls.length === 0 ? (
          <p className="text-gray-400 text-center py-8">Waiting for ball updates...</p>
        ) : (
          balls.map((ball) => (
            <div key={ball.seq} className="bg-gray-700 rounded p-3 text-sm border-l-2 border-cricket-gold">
              <div className="flex justify-between mb-2">
                <span className="font-semibold">
                  {ball.batter} vs {ball.bowler}
                </span>
                <span className="text-cricket-gold">Seq {ball.seq}</span>
              </div>

              <div className="flex gap-2 mb-2">
                <span className="bg-gray-600 px-2 py-1 rounded">
                  Over {ball.overNumber}.{ball.ballInOver}
                </span>
                {ball.isWicket && (
                  <span className="bg-red-700 px-2 py-1 rounded">W</span>
                )}
              </div>

              <p className="text-gray-300">
                Runs: {ball.runsOffBat + ball.extras}
                {ball.extraType && ` (${ball.extraType})`}
              </p>

              {ball.commentary && (
                <p className="text-gray-400 italic mt-2 text-xs">{ball.commentary}</p>
              )}
            </div>
          ))
        )}
      </div>
    </div>
  );
}

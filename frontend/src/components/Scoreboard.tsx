import { useMatchStore } from '../store/store';

export default function Scoreboard() {
  const { scoreboard } = useMatchStore();

  if (!scoreboard) {
    return <div className="bg-gray-800 rounded-lg p-6 text-gray-400">Loading scoreboard...</div>;
  }

  const current = scoreboard.currentInnings === 1 ? scoreboard.innings_1 : scoreboard.innings_2;
  const battingTeam = scoreboard.currentInnings === 1 ? scoreboard.teamA : scoreboard.teamB;

  return (
    <section className="bg-gray-800 rounded-lg p-6 border border-gray-700" aria-label="Live scoreboard">
      <div className="flex justify-between items-center mb-4">
        <h2 className="text-xl font-bold">{scoreboard.title}</h2>
        <span className="text-xs px-2 py-1 rounded bg-gray-700 text-cricket-gold font-medium">
          Innings {scoreboard.currentInnings}
        </span>
      </div>

      <div className="grid grid-cols-2 gap-4 mb-6">
        <div>
          <p className="text-gray-400 text-sm mb-1">{battingTeam}</p>
          <p className="text-2xl font-bold text-cricket-gold" aria-live="polite">
            {current.runs}/{current.wickets}
          </p>
          {scoreboard.currentInnings === 2 && (
            <p className="text-xs text-gray-400 mt-1">
              {scoreboard.teamA}: {scoreboard.innings_1.runs}/{scoreboard.innings_1.wickets} ({scoreboard.innings_1.overs})
            </p>
          )}
        </div>
        <div className="text-right">
          <p className="text-gray-400 text-sm mb-1">Overs</p>
          <p className="text-2xl font-bold text-cricket-gold">{current.overs}</p>
        </div>
      </div>

      <div className="grid grid-cols-2 gap-4">
        <div>
          <p className="text-gray-400 text-xs">Run Rate</p>
          <p className="text-lg font-semibold">{current.run_rate}</p>
        </div>
        <div>
          <p className="text-gray-400 text-xs">Batter</p>
          <p className="text-sm">{current.current_batter}</p>
        </div>
        <div>
          <p className="text-gray-400 text-xs">Bowler</p>
          <p className="text-sm">{current.current_bowler}</p>
        </div>
        <div>
          <p className="text-gray-400 text-xs">Last 6</p>
          <p className="text-sm font-mono">{current.last_6_balls || '—'}</p>
        </div>
      </div>
    </section>
  );
}

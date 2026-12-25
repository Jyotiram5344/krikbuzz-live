import { useState } from 'react';
import { BrowserRouter as Router, Routes, Route, Navigate } from 'react-router-dom';
import { useAuth } from './hooks/useAuth';
import MatchLobby from './pages/MatchLobby';
import MatchCentre from './pages/MatchCentre';
import AuthModal from './components/AuthModal';
import StatusBanner from './components/StatusBanner';

function App() {
  const { loading } = useAuth();
  const [showAuth, setShowAuth] = useState(false);

  if (loading) {
    return (
      <div className="flex items-center justify-center h-screen bg-cricket-dark">
        <div className="text-center">
          <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-cricket-gold mx-auto mb-4"></div>
          <p className="text-cricket-gold">Loading KrikBuzz...</p>
        </div>
      </div>
    );
  }

  return (
    <Router>
      <div className="min-h-screen bg-cricket-dark text-white">
        <StatusBanner />
        {showAuth && <AuthModal onClose={() => setShowAuth(false)} />}

        <Routes>
          <Route path="/" element={<MatchLobby onOpenAuth={() => setShowAuth(true)} />} />
          <Route
            path="/match/:matchId"
            element={<MatchCentre onOpenAuth={() => setShowAuth(true)} />}
          />
          <Route path="*" element={<Navigate to="/" />} />
        </Routes>
      </div>
    </Router>
  );
}

export default App;

import { useState, useEffect } from 'react';

export default function StatusBanner() {
  const [status, setStatus] = useState<'connected' | 'reconnecting' | 'offline'>('connected');

  useEffect(() => {
    const handleOnline = () => setStatus('connected');
    const handleOffline = () => setStatus('offline');

    window.addEventListener('online', handleOnline);
    window.addEventListener('offline', handleOffline);

    return () => {
      window.removeEventListener('online', handleOnline);
      window.removeEventListener('offline', handleOffline);
    };
  }, []);

  if (status === 'connected') {
    return null;
  }

  return (
    <div className={`fixed top-0 left-0 right-0 py-2 px-4 text-center text-sm font-medium z-50 ${
      status === 'offline' ? 'bg-red-600' : 'bg-yellow-600'
    }`}>
      {status === 'offline' ? (
        <span>No internet connection</span>
      ) : (
        <span>Reconnecting...</span>
      )}
    </div>
  );
}

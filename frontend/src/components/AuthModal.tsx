import { useState } from 'react';
import { useAuth } from '../hooks/useAuth';
import { apiClient } from '../api/client';

interface AuthModalProps {
  onClose: () => void;
}

export default function AuthModal({ onClose }: AuthModalProps) {
  const [tab, setTab] = useState<'login' | 'signup'>('login');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const { login } = useAuth();

  const [formData, setFormData] = useState({
    email: '',
    password: '',
    name: '',
  });

  const handleChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    setFormData({
      ...formData,
      [e.target.name]: e.target.value,
    });
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError('');
    setLoading(true);

    try {
      let response;
      if (tab === 'login') {
        response = await apiClient.login(formData.email, formData.password);
      } else {
        response = await apiClient.signup(formData.email, formData.password, formData.name);
      }

      login(response.data);
      onClose();
    } catch (err: any) {
      setError(err.response?.data?.message || 'An error occurred');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
      <div className="bg-cricket-dark border border-cricket-gold rounded-lg p-8 w-96 relative">
        <button
          onClick={onClose}
          aria-label="Close"
          className="absolute top-3 right-3 text-gray-400 hover:text-white text-xl leading-none px-2 py-1"
        >
          ×
        </button>
        <h2 className="text-2xl font-bold mb-6 text-cricket-gold">KrikBuzz</h2>

        {/* Tabs */}
        <div className="flex gap-4 mb-6">
          <button
            onClick={() => setTab('login')}
            className={`flex-1 py-2 px-4 rounded font-medium transition ${
              tab === 'login'
                ? 'bg-cricket-gold text-black'
                : 'bg-gray-700 text-white hover:bg-gray-600'
            }`}
          >
            Login
          </button>
          <button
            onClick={() => setTab('signup')}
            className={`flex-1 py-2 px-4 rounded font-medium transition ${
              tab === 'signup'
                ? 'bg-cricket-gold text-black'
                : 'bg-gray-700 text-white hover:bg-gray-600'
            }`}
          >
            Sign Up
          </button>
        </div>

        {/* Form */}
        <form onSubmit={handleSubmit} className="space-y-4">
          {tab === 'signup' && (
            <div>
              <label className="block text-sm font-medium mb-2">Name</label>
              <input
                type="text"
                name="name"
                value={formData.name}
                onChange={handleChange}
                className="w-full bg-gray-800 border border-gray-700 rounded px-3 py-2 text-white focus:border-cricket-gold"
                required={tab === 'signup'}
              />
            </div>
          )}

          <div>
            <label className="block text-sm font-medium mb-2">Email</label>
            <input
              type="email"
              name="email"
              value={formData.email}
              onChange={handleChange}
              className="w-full bg-gray-800 border border-gray-700 rounded px-3 py-2 text-white focus:border-cricket-gold"
              required
            />
          </div>

          <div>
            <label className="block text-sm font-medium mb-2">Password</label>
            <input
              type="password"
              name="password"
              value={formData.password}
              onChange={handleChange}
              className="w-full bg-gray-800 border border-gray-700 rounded px-3 py-2 text-white focus:border-cricket-gold"
              required
            />
          </div>

          {error && <p className="text-red-500 text-sm">{error}</p>}

          <button
            type="submit"
            disabled={loading}
            className="w-full bg-cricket-gold text-black font-medium py-2 rounded hover:opacity-90 disabled:opacity-50"
          >
            {loading ? 'Loading...' : tab === 'login' ? 'Login' : 'Sign Up'}
          </button>
        </form>

        <p className="text-center text-gray-400 text-sm mt-4">
          Demo: admin@krikbuzz.com / admin123
        </p>
      </div>
    </div>
  );
}

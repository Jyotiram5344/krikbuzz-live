import { useEffect, useState } from 'react';
import { User } from '../api/types';

type AuthListener = (user: User | null) => void;

const listeners = new Set<AuthListener>();

function readStoredUser(): User | null {
  const storedUser = localStorage.getItem('user');
  if (!storedUser) return null;
  try {
    return JSON.parse(storedUser) as User;
  } catch (e) {
    console.error('Failed to parse user:', e);
    localStorage.removeItem('user');
    localStorage.removeItem('token');
    return null;
  }
}

let currentUser: User | null = readStoredUser();

function notifyListeners(nextUser: User | null) {
  currentUser = nextUser;
  listeners.forEach((listener) => listener(nextUser));
}

export function clearAuthSession() {
  localStorage.removeItem('user');
  localStorage.removeItem('token');
  notifyListeners(null);
}

export const useAuth = () => {
  const [user, setUser] = useState<User | null>(currentUser);
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    const listener: AuthListener = (nextUser) => setUser(nextUser);
    listeners.add(listener);
    setUser(readStoredUser());
    setLoading(false);

    const handleStorage = (event: StorageEvent) => {
      if (event.key === 'user' || event.key === 'token') {
        notifyListeners(readStoredUser());
      }
    };
    window.addEventListener('storage', handleStorage);

    return () => {
      listeners.delete(listener);
      window.removeEventListener('storage', handleStorage);
    };
  }, []);

  const login = (userData: User) => {
    localStorage.setItem('user', JSON.stringify(userData));
    localStorage.setItem('token', userData.token);
    notifyListeners(userData);
  };

  const logout = () => {
    clearAuthSession();
  };

  const isAuthenticated = !!user;
  const isAdmin = user?.role === 'ROLE_ADMIN';

  return { user, loading, login, logout, isAuthenticated, isAdmin };
};

import { useEffect, useRef, useState } from 'react';
import { useParams } from 'react-router-dom';
import { useAuth } from '../hooks/useAuth';
import { apiClient } from '../api/client';
import { useMatchStore } from '../store/store';

export default function FanChat() {
  const { matchId = 'demo' } = useParams();
  const { isAuthenticated } = useAuth();
  const { chatMessages, setChatMessages, addChatMessage } = useMatchStore();
  const [text, setText] = useState('');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const chatContainerRef = useRef<HTMLDivElement>(null);
  const lastMsgIdRef = useRef<number | null>(null);

  useEffect(() => {
    const latestId = chatMessages.length > 0 ? chatMessages[chatMessages.length - 1].id : null;
    if (latestId !== null && latestId !== lastMsgIdRef.current) {
      const el = chatContainerRef.current;
      if (el) {
        // Scroll ONLY the chat box itself — never the whole browser page
        el.scrollTop = el.scrollHeight;
      }
      lastMsgIdRef.current = latestId;
    }
  }, [chatMessages]);

  useEffect(() => {
    const fetchMessages = async () => {
      if (document.visibilityState !== 'visible') return;
      try {
        const response = await apiClient.getMessages(matchId);
        if (Array.isArray(response.data)) {
          setChatMessages(response.data);
        }
      } catch (err) {
        console.error('Failed to fetch messages:', err);
      }
    };

    fetchMessages();
    const interval = setInterval(fetchMessages, 15000);
    return () => clearInterval(interval);
  }, [matchId, setChatMessages]);

  const handleSend = async () => {
    if (!text.trim()) return;
    if (!isAuthenticated) {
      setError('Please login to post in chat.');
      return;
    }

    setError('');
    setLoading(true);

    try {
      const response = await apiClient.sendMessage(matchId, text);
      addChatMessage(response.data);
      setText('');
    } catch (err: any) {
      if (err.response?.status === 429) {
        setError('Rate limited (max 5 messages per 10s). Wait a moment.');
      } else if (err.response?.status === 422) {
        setError(err.response?.data?.message || 'Message blocked by AI moderation.');
      } else if (err.response?.status === 401) {
        setError('Please login to post in chat.');
      } else {
        setError(err.response?.data?.message || 'Failed to send message');
      }
    } finally {
      setLoading(false);
    }
  };

  return (
    <section className="bg-gray-800 rounded-lg p-6 border border-gray-700 h-96 flex flex-col" aria-label="Fan chat">
      <h3 className="text-lg font-bold mb-4">Fan Chat</h3>

      <div
        ref={chatContainerRef}
        className="flex-1 overflow-y-auto mb-4 space-y-2"
        role="log"
        aria-live="polite"
      >
        {chatMessages.length === 0 ? (
          <p className="text-gray-400 text-center text-sm py-8">No messages yet. Be first to chat!</p>
        ) : (
          chatMessages.map((msg) => (
            <div key={msg.id} className="bg-gray-700 rounded p-2">
              <p className="text-xs text-cricket-gold font-medium">{msg.userName}</p>
              <p className="text-sm text-gray-200">{msg.text}</p>
            </div>
          ))
        )}
      </div>

      {error && <p className="text-red-400 text-xs mb-2" role="alert">{error}</p>}

      <div className="flex gap-2">
        <input
          type="text"
          value={text}
          onChange={(e) => setText(e.target.value.substring(0, 500))}
          onKeyDown={(e) => e.key === 'Enter' && handleSend()}
          placeholder={isAuthenticated ? 'Type a message...' : 'Login to chat...'}
          aria-label="Chat message"
          disabled={loading}
          className="flex-1 bg-gray-700 border border-gray-600 rounded px-3 py-2 text-sm text-white placeholder-gray-500 focus:border-cricket-gold disabled:opacity-50"
        />
        <button
          onClick={handleSend}
          disabled={loading || !text.trim()}
          className="bg-cricket-gold text-black px-4 py-2 rounded font-medium text-sm hover:opacity-90 disabled:opacity-50"
        >
          Send
        </button>
      </div>
    </section>
  );
}

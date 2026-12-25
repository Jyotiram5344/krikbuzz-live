import { useEffect, useRef, useState, useCallback } from 'react';
import { Ball, ChatMessage, LeaderboardEntry } from '../api/types';

interface WebSocketMessage {
  type: 'ball' | 'commentary' | 'chat' | 'leaderboard';
  seq?: number;
  matchId?: string;
  commentary?: string;
  data?: any;
  entries?: LeaderboardEntry[];
}

interface SocketCallbacks {
  onBallReceived?: (ball: Ball) => void;
  onCommentaryReceived?: (seq: number, commentary: string) => void;
  onChatReceived?: (message: ChatMessage) => void;
  onLeaderboardReceived?: (entries: LeaderboardEntry[]) => void;
}

export const useMatchSocket = (matchId: string, callbacks: SocketCallbacks = {}) => {
  const [connected, setConnected] = useState(false);
  const [reconnecting, setReconnecting] = useState(false);
  const ws = useRef<WebSocket | null>(null);
  const lastSeqRef = useRef(0);
  const reconnectTimeoutRef = useRef<ReturnType<typeof setTimeout>>();
  const reconnectAttemptsRef = useRef(0);
  const unmountedRef = useRef(false);
  const callbacksRef = useRef<SocketCallbacks>(callbacks);

  useEffect(() => {
    callbacksRef.current = callbacks;
  }, [callbacks]);

  const attemptReconnect = useCallback(() => {
    if (unmountedRef.current) return;
    reconnectAttemptsRef.current++;
    const delay = Math.min(500 * Math.pow(2, reconnectAttemptsRef.current - 1), 10000);
    setReconnecting(true);
    reconnectTimeoutRef.current = setTimeout(() => {
      connect();
    }, delay);
  // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [matchId]);

  const connect = useCallback(() => {
    if (unmountedRef.current) return;
    if (ws.current?.readyState === WebSocket.OPEN || ws.current?.readyState === WebSocket.CONNECTING) {
      return;
    }

    const envWsUrl = import.meta.env.VITE_WS_URL as string | undefined;
    const envApiUrl = import.meta.env.VITE_API_URL as string | undefined;
    let baseWsUrl: string;
    if (envWsUrl && envWsUrl.trim()) {
      baseWsUrl = envWsUrl.trim().replace(/\/+$/, '');
    } else if (envApiUrl && /^https?:\/\//i.test(envApiUrl.trim())) {
      const apiOrigin = envApiUrl.trim().replace(/\/api\/?$/i, '').replace(/\/+$/, '');
      baseWsUrl = `${apiOrigin.replace(/^http/i, 'ws')}/ws`;
    } else {
      const protocol = window.location.protocol === 'https:' ? 'wss:' : 'ws:';
      baseWsUrl = `${protocol}//${window.location.host}/ws`;
    }
    const wsUrl = `${baseWsUrl}?matchId=${matchId}&since=${lastSeqRef.current}`;

    try {
      ws.current = new WebSocket(wsUrl);

      ws.current.onopen = () => {
        setConnected(true);
        setReconnecting(false);
        reconnectAttemptsRef.current = 0;
      };

      ws.current.onmessage = (event) => {
        try {
          const message: WebSocketMessage = JSON.parse(event.data);

          switch (message.type) {
            case 'ball':
              if (message.seq && message.seq > lastSeqRef.current) {
                lastSeqRef.current = message.seq;
                sessionStorage.setItem(`lastSeq_${matchId}`, String(message.seq));
                callbacksRef.current.onBallReceived?.(message.data);
              }
              break;

            case 'commentary':
              if (typeof message.seq === 'number' && typeof message.commentary === 'string') {
                callbacksRef.current.onCommentaryReceived?.(message.seq, message.commentary);
              }
              break;

            case 'chat':
              if (message.data) {
                callbacksRef.current.onChatReceived?.(message.data);
              }
              break;

            case 'leaderboard':
              if (Array.isArray(message.entries)) {
                callbacksRef.current.onLeaderboardReceived?.(message.entries);
              }
              break;
          }
        } catch (e) {
          console.error('Error parsing WebSocket message:', e);
        }
      };

      ws.current.onerror = () => {
        setConnected(false);
      };

      ws.current.onclose = () => {
        setConnected(false);
        if (!unmountedRef.current) {
          attemptReconnect();
        }
      };
    } catch (error) {
      console.error('Failed to create WebSocket:', error);
      attemptReconnect();
    }
  }, [matchId, attemptReconnect]);

  const disconnect = useCallback(() => {
    if (reconnectTimeoutRef.current) {
      clearTimeout(reconnectTimeoutRef.current);
    }
    if (ws.current) {
      ws.current.onclose = null;
      ws.current.close();
      ws.current = null;
    }
    setConnected(false);
  }, []);

  useEffect(() => {
    unmountedRef.current = false;
    const storedSeq = sessionStorage.getItem(`lastSeq_${matchId}`);
    if (storedSeq) {
      lastSeqRef.current = parseInt(storedSeq, 10) || 0;
    } else {
      lastSeqRef.current = 0;
    }

    connect();

    return () => {
      unmountedRef.current = true;
      disconnect();
    };
  }, [matchId, connect, disconnect]);

  return { connected, reconnecting, disconnect };
};

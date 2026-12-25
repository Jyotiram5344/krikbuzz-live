import axios, { AxiosInstance, AxiosError } from 'axios';

const API_URL = import.meta.env.VITE_API_URL || 'http://localhost:8080/api';

class ApiClient {
  private client: AxiosInstance;

  constructor() {
    this.client = axios.create({
      baseURL: API_URL,
      headers: {
        'Content-Type': 'application/json',
      },
    });

    // Add token to requests
    this.client.interceptors.request.use((config) => {
      const token = localStorage.getItem('token');
      if (token) {
        config.headers.Authorization = `Bearer ${token}`;
      }
      return config;
    });

    // Handle errors
    this.client.interceptors.response.use(
      (response) => response,
      (error: AxiosError) => {
        if (error.response?.status === 401) {
          const url = error.config?.url || '';
          if (!url.includes('/auth/')) {
            localStorage.removeItem('token');
            localStorage.removeItem('user');
          }
        }
        return Promise.reject(error);
      }
    );
  }

  // Auth endpoints
  async signup(email: string, password: string, name: string) {
    return this.client.post('/auth/signup', { email, password, name });
  }

  async login(email: string, password: string) {
    return this.client.post('/auth/login', { email, password });
  }

  // Match endpoints
  async getMatches() {
    return this.client.get('/matches');
  }

  async getMatch(matchId: string) {
    return this.client.get(`/matches/${matchId}`);
  }

  async getScoreboard(matchId: string) {
    return this.client.get(`/matches/${matchId}/scoreboard`);
  }

  async getBalls(matchId: string, since: number = 0) {
    return this.client.get(`/matches/${matchId}/balls`, { params: { since } });
  }

  // Prediction endpoints
  async createPrediction(matchId: string, innings: number, over: number, bucket: string) {
    return this.client.post(`/matches/${matchId}/predictions`, {
      innings,
      over,
      bucket,
    });
  }

  async getLeaderboard(matchId: string) {
    return this.client.get(`/matches/${matchId}/leaderboard`);
  }

  // Chat endpoints
  async sendMessage(matchId: string, text: string) {
    return this.client.post(`/matches/${matchId}/chat`, {
      text,
    });
  }

  async getMessages(matchId: string) {
    return this.client.get(`/matches/${matchId}/chat`);
  }

  // AI endpoints
  async askQuestion(matchId: string, question: string, innings: number = 1) {
    return this.client.post(`/matches/${matchId}/ask`, { question }, {
      params: { innings }
    });
  }

  // Health check
  async health() {
    return this.client.get('/health');
  }
}

export const apiClient = new ApiClient();

import type {
  ApiErrorBody,
  Health,
  RecommendationsResponse,
  SimilarResponse,
  UsersResponse,
} from './types';

/**
 * Base URL of the API. Empty means "same origin", which is how the app runs when the
 * Spring Boot jar serves the built files. Set VITE_API_BASE_URL to point somewhere else.
 */
const baseUrl = (import.meta.env.VITE_API_BASE_URL ?? '').replace(/\/+$/, '');

export class ApiError extends Error {
  readonly status: number;

  constructor(message: string, status: number) {
    super(message);
    this.name = 'ApiError';
    this.status = status;
  }
}

function isApiErrorBody(value: unknown): value is ApiErrorBody {
  if (typeof value !== 'object' || value === null) {
    return false;
  }
  const candidate = value as { message?: unknown };
  return typeof candidate.message === 'string';
}

async function getJson<T>(path: string): Promise<T> {
  const response = await fetch(`${baseUrl}${path}`, { headers: { Accept: 'application/json' } });
  if (!response.ok) {
    let message = `Request failed with status ${response.status}`;
    try {
      const body: unknown = await response.json();
      if (isApiErrorBody(body)) {
        message = body.message;
      }
    } catch {
      // The body was not JSON; keep the status message.
    }
    throw new ApiError(message, response.status);
  }
  return (await response.json()) as T;
}

export const api = {
  health: () => getJson<Health>('/api/health'),
  users: (limit: number) => getJson<UsersResponse>(`/api/users?limit=${limit}`),
  recommendations: (userId: number, limit: number) =>
    getJson<RecommendationsResponse>(`/api/users/${userId}/recommendations?limit=${limit}`),
  similar: (movieId: number, limit: number) =>
    getJson<SimilarResponse>(`/api/movies/${movieId}/similar?limit=${limit}`),
};

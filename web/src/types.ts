export interface Health {
  status: string;
  users: number;
  movies: number;
  ratings: number;
  catalogLoaded: boolean;
  dataDir: string;
}

export interface UserSummary {
  userId: number;
  ratingCount: number;
}

export interface UsersResponse {
  total: number;
  returned: number;
  users: UserSummary[];
}

export interface Recommendation {
  rank: number;
  movieId: number;
  title?: string;
  year?: number;
  genres?: string[];
  score: number;
  basedOn?: string;
}

export interface RecommendationsResponse {
  userId: number;
  ratedMovies: number;
  likedMovies: number;
  limit: number;
  recommendations: Recommendation[];
}

export interface SimilarMovie {
  rank: number;
  movieId: number;
  title?: string;
  year?: number;
  genres?: string[];
  score: number;
}

export interface SimilarResponse {
  movieId: number;
  title?: string;
  year?: number;
  genres?: string[];
  similar: SimilarMovie[];
}

export interface ApiErrorBody {
  status: number;
  error: string;
  message: string;
}

import type { Dictionary } from '../i18n';
import type { Recommendation, SimilarMovie } from '../types';
import PosterTile from './PosterTile';

interface MovieCardProps {
  movie: Recommendation | SimilarMovie;
  t: Dictionary;
  onOpen: (movieId: number, title: string) => void;
}

export default function MovieCard({ movie, t, onOpen }: MovieCardProps) {
  const title = movie.title ?? t.movieFallback(movie.movieId);
  const meta = [movie.year, ...(movie.genres ?? [])].filter(Boolean).join(' · ');
  const basedOn = 'basedOn' in movie ? movie.basedOn : undefined;

  return (
    <button type="button" className="card" title={t.viewSimilar} onClick={() => onOpen(movie.movieId, title)}>
      <PosterTile movieId={movie.movieId} rank={movie.rank} />
      <span className="card-title">{title}</span>
      {meta ? <span className="card-meta">{meta}</span> : null}
      <span className="card-score">
        {t.score} {movie.score.toFixed(2)}
      </span>
      {basedOn ? <span className="card-why">{t.because(basedOn)}</span> : null}
    </button>
  );
}

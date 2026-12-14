import type { Dictionary } from '../i18n';
import type { SimilarResponse } from '../types';
import MovieCard from './MovieCard';

interface SimilarDrawerProps {
  t: Dictionary;
  selected: { movieId: number; title: string } | null;
  response: SimilarResponse | null;
  busy: boolean;
  onClose: () => void;
  onOpen: (movieId: number, title: string) => void;
}

export default function SimilarDrawer({ t, selected, response, busy, onClose, onOpen }: SimilarDrawerProps) {
  if (!selected) {
    return null;
  }

  return (
    <>
      <div className="scrim" onClick={onClose} aria-hidden="true" />
      <aside className="drawer" role="dialog" aria-modal="true" aria-label={t.similarTitle(selected.title)}>
        <header className="drawer-head">
          <div>
            <h2 className="drawer-title">{t.similarTitle(selected.title)}</h2>
            <p className="panel-subtitle">{t.similarSubtitle}</p>
          </div>
          <button type="button" className="ghost" onClick={onClose}>
            {t.close}
          </button>
        </header>

        {busy ? <p className="muted">{t.loading}</p> : null}

        {response && !busy ? (
          <div className="grid grid-compact">
            {response.similar.map((movie) => (
              <MovieCard key={movie.movieId} movie={movie} t={t} onOpen={onOpen} />
            ))}
          </div>
        ) : null}
      </aside>
    </>
  );
}

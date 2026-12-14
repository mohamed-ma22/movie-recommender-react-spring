import { useEffect, useState } from 'react';
import { ApiError, api } from './api';
import type { Health, RecommendationsResponse, SimilarResponse, UserSummary } from './types';
import { dictionaries, type Lang } from './i18n';
import MovieCard from './components/MovieCard';
import SimilarDrawer from './components/SimilarDrawer';
import UserPicker from './components/UserPicker';

type Failure = { kind: 'api'; message: string } | { kind: 'network' };

function toFailure(cause: unknown): Failure {
  return cause instanceof ApiError ? { kind: 'api', message: cause.message } : { kind: 'network' };
}

export default function App() {
  const [lang, setLang] = useState<Lang>('en');
  const t = dictionaries[lang];

  const [health, setHealth] = useState<Health | null>(null);
  const [sampleUsers, setSampleUsers] = useState<UserSummary[]>([]);
  const [recommendations, setRecommendations] = useState<RecommendationsResponse | null>(null);
  const [busy, setBusy] = useState(false);
  const [failure, setFailure] = useState<Failure | null>(null);

  const [selected, setSelected] = useState<{ movieId: number; title: string } | null>(null);
  const [similar, setSimilar] = useState<SimilarResponse | null>(null);
  const [similarBusy, setSimilarBusy] = useState(false);

  useEffect(() => {
    document.documentElement.lang = lang;
    document.documentElement.dir = lang === 'ar' ? 'rtl' : 'ltr';
  }, [lang]);

  useEffect(() => {
    let cancelled = false;
    (async () => {
      try {
        const [healthResponse, usersResponse] = await Promise.all([api.health(), api.users(8)]);
        if (cancelled) {
          return;
        }
        setHealth(healthResponse);
        setSampleUsers(usersResponse.users);
        const first = usersResponse.users[0];
        if (first) {
          const firstRecommendations = await api.recommendations(first.userId, 12);
          if (!cancelled) {
            setRecommendations(firstRecommendations);
          }
        }
      } catch (cause) {
        if (!cancelled) {
          setFailure(toFailure(cause));
        }
      }
    })();
    return () => {
      cancelled = true;
    };
  }, []);

  async function loadUser(userId: number) {
    setBusy(true);
    setFailure(null);
    setSelected(null);
    setSimilar(null);
    try {
      setRecommendations(await api.recommendations(userId, 12));
    } catch (cause) {
      setFailure(toFailure(cause));
      setRecommendations(null);
    } finally {
      setBusy(false);
    }
  }

  async function openMovie(movieId: number, title: string) {
    setSelected({ movieId, title });
    setSimilar(null);
    setSimilarBusy(true);
    try {
      setSimilar(await api.similar(movieId, 12));
    } catch (cause) {
      setFailure(toFailure(cause));
    } finally {
      setSimilarBusy(false);
    }
  }

  return (
    <div className="app">
      <header className="topbar">
        <div>
          <h1 className="brand">{t.appTitle}</h1>
          <p className="tagline">{t.tagline}</p>
        </div>
        <button type="button" className="ghost" onClick={() => setLang(lang === 'en' ? 'ar' : 'en')}>
          {t.switchLabel}
        </button>
      </header>

      <main className="layout">
        <UserPicker
          t={t}
          sampleUsers={sampleUsers}
          currentUserId={recommendations?.userId ?? null}
          busy={busy}
          onSubmit={(userId) => void loadUser(userId)}
        />

        <section className="results">
          {failure ? (
            <div className="notice" role="alert">
              <strong>{t.errorTitle}</strong>
              <p>{failure.kind === 'api' ? failure.message : t.apiUnreachable}</p>
              <button
                type="button"
                className="ghost"
                onClick={() => void loadUser(recommendations?.userId ?? 1)}
              >
                {t.tryAgain}
              </button>
            </div>
          ) : null}

          {recommendations ? (
            <>
              <div className="results-head">
                <h2 className="results-title">{t.recommendationsTitle(recommendations.userId)}</h2>
                <p className="muted">
                  {t.ratedMovies(recommendations.ratedMovies)} · {t.likedMovies(recommendations.likedMovies)}
                </p>
                <p className="hint">{t.hint}</p>
              </div>

              {recommendations.recommendations.length === 0 ? (
                <p className="muted">{t.emptyRecommendations}</p>
              ) : (
                <div className="grid">
                  {recommendations.recommendations.map((movie) => (
                    <MovieCard
                      key={movie.movieId}
                      movie={movie}
                      t={t}
                      onOpen={(movieId, title) => void openMovie(movieId, title)}
                    />
                  ))}
                </div>
              )}
            </>
          ) : busy ? (
            <p className="muted">{t.loading}</p>
          ) : null}
        </section>
      </main>

      <footer className="footer">
        {health ? t.healthLine(health.users, health.movies, health.ratings) : t.loading}
      </footer>

      <SimilarDrawer
        t={t}
        selected={selected}
        response={similar}
        busy={similarBusy}
        onClose={() => setSelected(null)}
        onOpen={(movieId, title) => void openMovie(movieId, title)}
      />
    </div>
  );
}

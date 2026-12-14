interface PosterTileProps {
  movieId: number;
  rank?: number;
}

/**
 * There is no poster art in the data, so every movie gets a neutral tile that shows its id.
 * Nothing is drawn or invented here on purpose.
 */
export default function PosterTile({ movieId, rank }: PosterTileProps) {
  return (
    <span className="poster">
      {rank !== undefined ? <span className="poster-rank">{rank}</span> : null}
      <span className="poster-id">#{movieId}</span>
    </span>
  );
}

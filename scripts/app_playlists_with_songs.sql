-- One page of one user's playlists with their songs. Bind user_id, then limit, then offset.

-- Page the playlists first so LIMIT counts playlists, not joined rows.
SELECT p.playlist_id,
       p.user_id,
       p.name,
       p.created,
       s.song_id,
       s.title,
       IFNULL(sa.name, g.name) AS artist,
       s.genre,
       s.release,
       s.url
FROM (SELECT playlist_id, user_id, name, created
      FROM playlist
      WHERE user_id = ?
      ORDER BY playlist_id
      LIMIT ? OFFSET ?) p

LEFT JOIN playlist_contains pc ON pc.playlist_id = p.playlist_id
LEFT JOIN song s ON s.song_id = pc.song_id

-- An artist is either a solo artist or a group.
LEFT JOIN artist_has_song ahs ON ahs.song_id = s.song_id
LEFT JOIN solo_artist sa ON sa.artist_id = ahs.artist_id
LEFT JOIN `group` g ON g.artist_id = ahs.artist_id

ORDER BY p.playlist_id

-- A member's playlists and the songs in each. Empty playlists show a NULL song. Bind user_id.
SELECT p.playlist_id,
       p.name AS playlist,
       s.title,
       s.url
FROM playlist p
LEFT JOIN playlist_contains pc ON pc.playlist_id = p.playlist_id
LEFT JOIN song s ON s.song_id = pc.song_id
WHERE p.user_id = ?
ORDER BY p.created DESC, p.playlist_id, s.title;

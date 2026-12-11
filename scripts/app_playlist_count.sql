-- Number of playlists owned by one user. Bind user_id.
SELECT COUNT(*)
FROM playlist
WHERE user_id = ?

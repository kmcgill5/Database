-- Every song with its artist. The caller may append a WHERE clause.
SELECT s.song_id,
       s.title,
       IFNULL(sa.name, g.name) AS artist,
       s.genre,
       s.release,
       s.url
FROM song s
JOIN artist_has_song ahs ON ahs.song_id = s.song_id

LEFT JOIN solo_artist sa ON sa.artist_id = ahs.artist_id
LEFT JOIN `group` g ON g.artist_id = ahs.artist_id

-- Bind NULL to skip a filter. award_only is 0 or 1. not_streamed_by is a member user_id.
SELECT s.song_id,
       s.title,
       IFNULL(sa.name, g.name) AS artist,
       al.title AS album,
       s.genre,
       s.release,
       s.url
FROM song s
JOIN album al ON al.album_id = s.album_id
JOIN artist_has_song ahs ON ahs.song_id = s.song_id
LEFT JOIN solo_artist sa ON sa.artist_id = ahs.artist_id
LEFT JOIN `group` g ON g.artist_id = ahs.artist_id
WHERE (? IS NULL OR IFNULL(sa.name, g.name) = ?)
  AND (? IS NULL OR al.title = ?)
  AND (? IS NULL OR s.genre = ?)
  AND (? IS NULL OR s.release >= ?)
  AND (? IS NULL OR s.release <= ?)
  -- EXISTS keeps each song once; a join on award would repeat it per award.
  AND (? = 0 OR EXISTS (SELECT 1 FROM award aw WHERE aw.song_id = s.song_id))
  AND (? IS NULL OR NOT EXISTS (SELECT 1 FROM stream st
                                WHERE st.song_id = s.song_id AND st.user_id = ?))
  AND (? IS NULL OR s.title LIKE CONCAT('%', ?, '%')
       OR al.title LIKE CONCAT('%', ?, '%')
       OR IFNULL(sa.name, g.name) LIKE CONCAT('%', ?, '%'))
ORDER BY s.title, artist;

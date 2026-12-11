-- Top ten songs by streams in the last month.
SELECT s.title,
       GROUP_CONCAT(DISTINCT IFNULL(sa.name, g.name) SEPARATOR ', ') AS artist,
       COUNT(DISTINCT st.stream_id) AS plays
FROM stream st
JOIN song s ON s.song_id = st.song_id

JOIN artist_has_song ahs ON ahs.song_id = s.song_id
LEFT JOIN solo_artist sa ON sa.artist_id = ahs.artist_id
LEFT JOIN `group` g ON g.artist_id = ahs.artist_id

WHERE st.time >= NOW() - INTERVAL 1 MONTH
GROUP BY s.song_id, s.title
ORDER BY plays DESC, s.title
LIMIT 10

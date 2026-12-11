-- One user's streams, newest first. Bind user_id.
-- position_sec is seconds since the stream started, or -1 once that exceeds the song length.
SELECT DATE_FORMAT(st.time, '%Y-%m-%d %H:%i:%s') AS played_at,
       s.title,
       GROUP_CONCAT(DISTINCT IFNULL(sa.name, g.name) SEPARATOR ', ') AS artist,
       IF(TIMESTAMPDIFF(SECOND, st.time, NOW()) >= TIME_TO_SEC(s.duration),
          -1,
          TIMESTAMPDIFF(SECOND, st.time, NOW())) AS position_sec
FROM stream st
         JOIN song s ON s.song_id = st.song_id
         LEFT JOIN artist_has_song ahs ON ahs.song_id = s.song_id
         LEFT JOIN solo_artist sa ON sa.artist_id = ahs.artist_id
         LEFT JOIN `group` g ON g.artist_id = ahs.artist_id
WHERE st.user_id = ?
GROUP BY st.stream_id, st.time, s.title, s.duration
ORDER BY st.time DESC;
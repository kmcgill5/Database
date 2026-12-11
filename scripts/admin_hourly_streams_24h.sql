
-- Streams per hour and song over the last 24 hours. No bind parameters.
SELECT DATE_FORMAT(st.time, '%H:00') AS hour, s.title, COUNT(*) AS plays
FROM stream st
    JOIN song s ON s.song_id = st.song_id
WHERE st.time >= NOW() - INTERVAL 1 DAY
GROUP BY DATE_FORMAT(st.time, '%Y-%m-%d %H'), hour, s.song_id, s.title
ORDER BY DATE_FORMAT(st.time, '%Y-%m-%d %H'), plays DESC

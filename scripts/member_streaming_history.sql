-- A member's streams, newest first. Bind user_id.
SELECT st.time,
       s.title
FROM stream st
JOIN song s ON s.song_id = st.song_id
WHERE st.user_id = ?
ORDER BY st.time DESC;

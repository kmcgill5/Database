-- Members who streamed songs, with their stream count. Bind NULL to skip the title filter, or a title fragment twice.
SELECT s.title, u.username, COUNT(*) AS plays
FROM stream st
         JOIN song s   ON s.song_id = st.song_id
         JOIN `user` u ON u.user_id = st.user_id
WHERE (? IS NULL OR s.title LIKE CONCAT('%', ?, '%'))
GROUP BY s.song_id, u.user_id, s.title, u.username
ORDER BY s.title, plays DESC, u.username
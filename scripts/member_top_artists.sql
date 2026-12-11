-- Solo artists and groups a member streams most often. A multi-artist song counts for each. Bind user_id.
SELECT IFNULL(sa.name, g.name) AS artist,
       COUNT(*) AS streams
FROM stream st
JOIN artist_has_song ahs ON ahs.song_id = st.song_id
LEFT JOIN solo_artist sa ON sa.artist_id = ahs.artist_id
LEFT JOIN `group` g ON g.artist_id = ahs.artist_id
WHERE st.user_id = ?
GROUP BY ahs.artist_id, sa.name, g.name
ORDER BY streams DESC, artist;

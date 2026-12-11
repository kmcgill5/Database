-- Artists ranked by number of streams.
SELECT IFNULL(sa.name, g.name) AS artist,
       COUNT(*) AS plays
FROM stream st
JOIN artist_has_song ahs ON ahs.song_id = st.song_id

LEFT JOIN solo_artist sa ON sa.artist_id = ahs.artist_id
LEFT JOIN `group` g ON g.artist_id = ahs.artist_id

GROUP BY ahs.artist_id, artist
ORDER BY plays DESC, artist

-- Logs one play of a song by a user. Bind user_id, then song_id.
INSERT INTO stream (user_id, song_id)
VALUES (?, ?)

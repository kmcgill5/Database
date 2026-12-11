-- Adds one to a song's running stream total. Bind song_id.
UPDATE song
SET streams = streams + 1
WHERE song_id = ?

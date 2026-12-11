-- Fails with a foreign key error if a group still lists this name in group_has_artist.
UPDATE solo_artist
SET name = ?
WHERE artist_id = ?;

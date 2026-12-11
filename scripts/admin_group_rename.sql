-- Fails with a foreign key error if group_has_artist still references the old name.
UPDATE `group`
SET name = ?
WHERE artist_id = ?;

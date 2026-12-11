-- Finds the artist_id for an exact artist name, checking solo artists then groups. Bind the name twice.
SELECT artist_id FROM solo_artist WHERE name = ?
UNION
SELECT artist_id FROM `group` WHERE name = ?
LIMIT 1;

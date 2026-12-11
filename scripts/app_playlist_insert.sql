-- Creates an empty playlist for a user. Bind user_id, then name.
INSERT INTO playlist (user_id, name, created)
VALUES (?, ?, NOW())

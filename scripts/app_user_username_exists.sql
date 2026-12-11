-- Returns 1 if the username is already taken, otherwise 0. Bind username.
SELECT EXISTS (SELECT 1 FROM user WHERE username = ?)

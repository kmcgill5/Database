SELECT EXISTS (
SELECT 1
FROM `user`
WHERE username = ? AND user_id <> ?)

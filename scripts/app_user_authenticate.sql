-- Returns user_id and is_admin for a matching username and password. Bind username, then password.
SELECT u.user_id,
       a.user_id IS NOT NULL AS is_admin
FROM user u
LEFT JOIN administrator a ON a.user_id = u.user_id

WHERE u.username = ?
  AND u.password = ?

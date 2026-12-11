SELECT u.name, u.email, u.address, u.`phone#` AS phone, u.username, m.plan
FROM `user` u
         LEFT JOIN member m ON m.user_id = u.user_id
WHERE u.user_id = ?

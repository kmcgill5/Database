-- Adds a member account. Bind name, email, address, phone, username, then password.
INSERT INTO user (name, email, address, `phone#`, username, password)
VALUES (?, ?, ?, ?, ?, ?)

CREATE TABLE IF NOT EXISTS complaints 
(
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    category TEXT NOT NULL,
    location TEXT NOT NULL,
    description TEXT NOT NULL,
    status TEXT NOT NULL DEFAULT 'PENDING',
    created_at TEXT NOT NULL,
    resolved_at TEXT
);
CREATE TABLE IF NOT EXISTS complaint_renewals
(
    complaint_id INTEGER PRIMARY KEY,
    last_renewed_at TEXT NOT NULL,
    renewal_count INTEGER NOT NULL DEFAULT 0,
    FOREIGN KEY (complaint_id) REFERENCES complaints(id)
    ON DELETE CASCADE
);
CREATE TABLE IF NOT EXISTS complaint_tracking
(
    complaint_id INTEGER PRIMARY KEY,
    tracking_code TEXT NOT NULL UNIQUE,
    email TEXT,
    FOREIGN KEY (complaint_id) REFERENCES complaints(id)
    ON DELETE CASCADE
);
CREATE TABLE IF NOT EXISTS admins
(
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    username TEXT NOT NULL UNIQUE,
    password_hash TEXT NOT NULL,
    role TEXT NOT NULL DEFAULT 'ADMIN'
);
CREATE TABLE IF NOT EXISTS photos
(
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    complaint_id INTEGER NOT NULL,
    image_data BLOB NOT NULL,
    content_type TEXT NOT NULL,

    FOREIGN KEY (complaint_id)
    REFERENCES complaints(id)
    ON DELETE CASCADE
);
CREATE TABLE IF NOT EXISTS complaint_messages
(
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    complaint_id INTEGER NOT NULL,
    sender TEXT NOT NULL
        CHECK (sender IN ('ADMIN', 'RESIDENT')),
    message TEXT NOT NULL,
    created_at TEXT NOT NULL,

    FOREIGN KEY (complaint_id)
        REFERENCES complaints(id)
        ON DELETE CASCADE
);
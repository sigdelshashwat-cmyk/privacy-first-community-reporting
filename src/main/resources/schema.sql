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
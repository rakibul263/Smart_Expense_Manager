-- Create Users Table
CREATE TABLE IF NOT EXISTS users (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    name TEXT NOT NULL,
    email TEXT UNIQUE NOT NULL,
    password_hash TEXT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create Categories Table
CREATE TABLE IF NOT EXISTS categories (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    name TEXT NOT NULL,
    type TEXT CHECK(type IN ('EXPENSE', 'INCOME')) NOT NULL
);

-- Create Transactions Table
CREATE TABLE IF NOT EXISTS transactions (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id INTEGER NOT NULL,
    category_id INTEGER,
    amount REAL NOT NULL,
    type TEXT CHECK(type IN ('EXPENSE', 'INCOME')) NOT NULL,
    date TEXT NOT NULL, -- Stored as ISO8601 string (YYYY-MM-DD)
    note TEXT,
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (category_id) REFERENCES categories(id)
);

-- Insert Default Categories
INSERT OR IGNORE INTO categories (name, type) VALUES
('Food', 'EXPENSE'),
('Transport', 'EXPENSE'),
('Bills', 'EXPENSE'),
('Shopping', 'EXPENSE'),
('Health', 'EXPENSE'),
('Entertainment', 'EXPENSE'),
('Others', 'EXPENSE'),
('Salary', 'INCOME'),
('Freelancing', 'INCOME'),
('Business', 'INCOME'),
('Investments', 'INCOME');

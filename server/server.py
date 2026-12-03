"""Local GaameTime REST API for the Android emulator."""
import argparse
from datetime import datetime
import hashlib
import hmac
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
import json
from pathlib import Path
import re
import secrets
import sqlite3

EMAIL = re.compile(r"[a-z0-9]+@[a-z0-9]+\.ru")


def password_hash(password, salt):
    return hashlib.pbkdf2_hmac("sha256", password.encode(), salt, 200_000)


def open_database(path):
    connection = sqlite3.connect(path)
    connection.execute("PRAGMA foreign_keys=ON")
    return connection


def read_text(body, key):
    value = body.get(key, "")
    if not isinstance(value, str):
        raise ValueError(f"{key} must be a string")
    return value.strip()


def initialize(path):
    with open_database(path) as database:
        database.executescript("""
            CREATE TABLE IF NOT EXISTS users(
                email TEXT PRIMARY KEY, name TEXT NOT NULL, username TEXT NOT NULL,
                phone TEXT NOT NULL, salt BLOB NOT NULL, password_hash BLOB NOT NULL
            );
            CREATE TABLE IF NOT EXISTS sessions(
                token TEXT PRIMARY KEY, email TEXT NOT NULL REFERENCES users(email)
            );
            CREATE TABLE IF NOT EXISTS games(
                id INTEGER PRIMARY KEY, owner TEXT NOT NULL REFERENCES users(email),
                title TEXT NOT NULL, category TEXT NOT NULL, prize TEXT NOT NULL,
                starts_at TEXT NOT NULL, ends_at TEXT NOT NULL, description TEXT NOT NULL,
                reminder INTEGER NOT NULL
            );
        """)


class ApiHandler(BaseHTTPRequestHandler):
    """Validates requests and runs one SQLite transaction per operation."""

    def send_json(self, status, value):
        raw = json.dumps(value, ensure_ascii=False).encode()
        self.send_response(status)
        self.send_header("Content-Type", "application/json; charset=utf-8")
        self.send_header("Content-Length", str(len(raw)))
        self.end_headers()
        self.wfile.write(raw)

    def do_POST(self):
        try:
            size = int(self.headers.get("Content-Length", "0"))
            if not 0 < size <= 32_768:
                self.send_json(400, {"error": "Invalid request size."})
                return
            body = json.loads(self.rfile.read(size))
            if not isinstance(body, dict):
                raise ValueError
            with open_database(self.server.database_path) as database:
                if self.path in {"/api/register", "/api/login"}:
                    status, payload = self.authenticate(database, body)
                elif self.path == "/api/games":
                    status, payload = self.publish(database, body)
                else:
                    status, payload = 404, {"error": "Endpoint not found."}
            self.send_json(status, payload)
        except (KeyError, ValueError, TypeError):
            self.send_json(400, {"error": "Check the request fields."})
        except sqlite3.Error:
            self.send_json(500, {"error": "The database is temporarily unavailable."})

    def authenticate(self, database, body):
        email, password = body["email"], body["password"]
        if not isinstance(password, str) or not EMAIL.fullmatch(email) or not 1 <= len(password) <= 128:
            return 400, {"error": "Enter a valid email address and password."}

        if self.path == "/api/register":
            name, username, phone = (read_text(body, key) for key in ("name", "username", "phone"))
            if not name or not username or len(password) < 6:
                return 400, {"error": "Name, username and at least 6 password characters are required."}
            salt = secrets.token_bytes(16)
            try:
                database.execute(
                    "INSERT INTO users VALUES (?, ?, ?, ?, ?, ?)",
                    (email, name, username, phone, salt, password_hash(password, salt)),
                )
            except sqlite3.IntegrityError:
                return 409, {"error": "An account with this email already exists."}
        else:
            row = database.execute(
                "SELECT name, salt, password_hash FROM users WHERE email = ?", (email,),
            ).fetchone()
            if row is None or not hmac.compare_digest(password_hash(password, row[1]), row[2]):
                return 401, {"error": "Incorrect email or password."}
            name = row[0]

        token = secrets.token_urlsafe(32)
        database.execute("INSERT INTO sessions VALUES (?, ?)", (token, email))
        return 200, {"token": token, "name": name}

    def publish(self, database, body):
        authorization = self.headers.get("Authorization", "")
        if not authorization.startswith("Bearer "):
            return 401, {"error": "Sign in before publishing a game."}
        row = database.execute(
            "SELECT email FROM sessions WHERE token = ?", (authorization.removeprefix("Bearer "),),
        ).fetchone()
        if row is None:
            return 401, {"error": "The session is invalid. Sign in again."}

        title, category = (read_text(body, key) for key in ("title", "category"))
        starts_at, ends_at = (datetime.fromisoformat(body[key]) for key in ("from", "until"))
        if not title or not category or ends_at <= starts_at:
            return 400, {"error": "Enter the game details and choose an end time after the start."}
        cursor = database.execute(
            """INSERT INTO games(owner, title, category, prize, starts_at, ends_at, description, reminder)
               VALUES (?, ?, ?, ?, ?, ?, ?, ?)""",
            (row[0], title, category, read_text(body, "prize"), starts_at.isoformat(),
             ends_at.isoformat(), read_text(body, "description"), body.get("reminder") is True),
        )
        return 201, {"id": cursor.lastrowid}


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--port", type=int, default=8765)
    parser.add_argument("--database", type=Path, default=Path(__file__).with_name("gametime.sqlite3"))
    options = parser.parse_args()
    initialize(options.database)
    server = ThreadingHTTPServer(("127.0.0.1", options.port), ApiHandler)
    server.database_path = options.database
    print(f"GaameTime API: http://127.0.0.1:{options.port}/api", flush=True)
    server.serve_forever()


if __name__ == "__main__":
    main()

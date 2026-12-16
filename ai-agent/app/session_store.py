"""会话历史存储：SQLite 持久化（按用户隔离）"""
import sqlite3
import time
import uuid
from pathlib import Path

from .config import settings

DB_PATH = Path(settings.data_dir) / "sessions.db"


def _connect() -> sqlite3.Connection:
    DB_PATH.parent.mkdir(parents=True, exist_ok=True)
    conn = sqlite3.connect(str(DB_PATH))
    conn.row_factory = sqlite3.Row
    conn.execute("PRAGMA foreign_keys = ON")
    return conn


def _now() -> int:
    return int(time.time())


def init_db() -> None:
    conn = _connect()
    conn.execute(
        """
        CREATE TABLE IF NOT EXISTS sessions (
            id TEXT PRIMARY KEY,
            user_id INTEGER NOT NULL,
            title TEXT NOT NULL DEFAULT '新会话',
            created_at INTEGER NOT NULL,
            updated_at INTEGER NOT NULL
        )
        """
    )
    conn.execute(
        """
        CREATE TABLE IF NOT EXISTS messages (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            session_id TEXT NOT NULL,
            role TEXT NOT NULL,
            content TEXT NOT NULL,
            created_at INTEGER NOT NULL,
            FOREIGN KEY (session_id) REFERENCES sessions(id) ON DELETE CASCADE
        )
        """
    )
    conn.execute("CREATE INDEX IF NOT EXISTS idx_sessions_user ON sessions(user_id, updated_at)")
    conn.execute("CREATE INDEX IF NOT EXISTS idx_messages_session ON messages(session_id, id)")
    conn.commit()
    conn.close()


def create_session(user_id: int, first_message: str) -> str:
    session_id = uuid.uuid4().hex
    title = (first_message or "新会话").strip()[:20]
    now = _now()
    conn = _connect()
    conn.execute(
        "INSERT INTO sessions (id, user_id, title, created_at, updated_at) VALUES (?, ?, ?, ?, ?)",
        (session_id, user_id, title, now, now),
    )
    conn.commit()
    conn.close()
    return session_id


def session_exists(session_id: str, user_id: int) -> bool:
    conn = _connect()
    row = conn.execute(
        "SELECT 1 FROM sessions WHERE id = ? AND user_id = ?", (session_id, user_id)
    ).fetchone()
    conn.close()
    return row is not None


def get_messages(session_id: str, user_id: int) -> list[dict]:
    conn = _connect()
    rows = conn.execute(
        """
        SELECT m.role, m.content
        FROM messages m
        JOIN sessions s ON s.id = m.session_id
        WHERE m.session_id = ? AND s.user_id = ?
        ORDER BY m.id ASC
        """,
        (session_id, user_id),
    ).fetchall()
    conn.close()
    return [{"role": r["role"], "content": r["content"]} for r in rows]


def append_message(session_id: str, role: str, content: str) -> None:
    now = _now()
    conn = _connect()
    conn.execute(
        "INSERT INTO messages (session_id, role, content, created_at) VALUES (?, ?, ?, ?)",
        (session_id, role, content, now),
    )
    conn.execute("UPDATE sessions SET updated_at = ? WHERE id = ?", (now, session_id))
    conn.commit()
    conn.close()


def list_sessions(user_id: int) -> list[dict]:
    conn = _connect()
    rows = conn.execute(
        "SELECT id, title, updated_at FROM sessions WHERE user_id = ? ORDER BY updated_at DESC",
        (user_id,),
    ).fetchall()
    conn.close()
    return [{"id": r["id"], "title": r["title"], "updated_at": r["updated_at"]} for r in rows]


def delete_session(session_id: str, user_id: int) -> bool:
    conn = _connect()
    cur = conn.execute(
        "DELETE FROM sessions WHERE id = ? AND user_id = ?", (session_id, user_id)
    )
    conn.commit()
    deleted = cur.rowcount > 0
    conn.close()
    return deleted

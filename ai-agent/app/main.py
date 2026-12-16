"""FastAPI 入口"""
from contextlib import asynccontextmanager

from fastapi import FastAPI

from .chat import router as chat_router
from .session_store import init_db


@asynccontextmanager
async def lifespan(app: FastAPI):
    init_db()
    yield


app = FastAPI(title="Tomato AI Agent", lifespan=lifespan)

# Nginx 以 /ai 前缀转发，故聊天路由挂在 /ai 下
app.include_router(chat_router, prefix="/ai")


@app.get("/health")
async def health():
    return {"status": "ok"}

"""聊天 SSE 端点与 Agent 编排循环"""
import json
from typing import AsyncGenerator

from fastapi import APIRouter, Request
from langchain_core.messages import AIMessage, HumanMessage, SystemMessage, ToolMessage
from sse_starlette.sse import EventSourceResponse

from .agent import build_llm, build_system_prompt
from .auth import get_user_id_from_token
from .config import settings
from .session_store import (
    append_message,
    create_session,
    delete_session,
    get_messages,
    list_sessions,
    session_exists,
)
from .tools.read_tools import build_tools as build_read_tools
from .tools.write_tools import build_write_tools

router = APIRouter()


def _sse(event: str, data) -> dict:
    payload = data if isinstance(data, str) else json.dumps(data, ensure_ascii=False)
    return {"event": event, "data": payload}


def _build_history_messages(history: list[dict]) -> list:
    msgs = []
    for h in history:
        if h["role"] == "user":
            msgs.append(HumanMessage(content=h["content"]))
        elif h["role"] == "assistant":
            msgs.append(AIMessage(content=h["content"]))
    return msgs


async def _run_agent(
    message: str, token: str, user_id: int, session_id: str | None
) -> AsyncGenerator[dict, None]:
    llm = build_llm()
    tools = build_read_tools(token) + build_write_tools(token)
    tools_by_name = {t.name: t for t in tools}
    llm_with_tools = llm.bind_tools(tools)

    # 加载或新建会话
    if session_id and session_exists(session_id, user_id):
        history = get_messages(session_id, user_id)
    else:
        session_id = create_session(user_id, message)
        history = []
        yield _sse("session_id", {"session_id": session_id})

    messages = [SystemMessage(content=build_system_prompt())]
    messages.extend(_build_history_messages(history))
    messages.append(HumanMessage(content=message))

    # 记录用户消息
    append_message(session_id, "user", message)

    while True:
        # 非流式探测：判断是否需要工具调用
        resp = await llm_with_tools.ainvoke(messages)

        if resp.tool_calls:
            messages.append(resp)
            for tc in resp.tool_calls:
                tool_name = tc["name"]
                tool_args = tc["args"]
                tool = tools_by_name.get(tool_name)

                yield _sse("tool_call", {"name": tool_name, "args": tool_args})
                if tool:
                    result = await tool.ainvoke(tool_args)
                else:
                    result = json.dumps({"error": f"未知工具 {tool_name}"}, ensure_ascii=False)

                yield _sse("tool_result", {"name": tool_name, "result": result})
                messages.append(ToolMessage(content=result, tool_call_id=tc["id"]))
            continue

        # 无工具调用：流式输出最终回答
        full_text = ""
        async for chunk in llm_with_tools.astream(messages):
            if chunk.content:
                full_text += chunk.content
                yield _sse("text", chunk.content)

        # 保存 AI 回复
        if full_text:
            append_message(session_id, "assistant", full_text)
        yield _sse("done", {})
        break


@router.post("/chat")
async def chat(request: Request):
    token = request.headers.get("token")
    user_id = get_user_id_from_token(token)

    if not settings.deepseek_api_key:
        return EventSourceResponse(_error_stream("未配置 DEEPSEEK_API_KEY"))

    body = await request.json()
    message = body.get("message", "")
    if not message:
        return EventSourceResponse(_error_stream("缺少 message 参数"))

    session_id = body.get("session_id") or None
    return EventSourceResponse(_run_agent(message, token, user_id, session_id))


@router.get("/sessions")
async def sessions(request: Request):
    user_id = get_user_id_from_token(request.headers.get("token"))
    return {"code": 200, "message": "ok", "data": list_sessions(user_id)}


@router.get("/sessions/{session_id}/messages")
async def session_messages(session_id: str, request: Request):
    user_id = get_user_id_from_token(request.headers.get("token"))
    return {"code": 200, "message": "ok", "data": get_messages(session_id, user_id)}


@router.delete("/sessions/{session_id}")
async def remove_session(session_id: str, request: Request):
    user_id = get_user_id_from_token(request.headers.get("token"))
    ok = delete_session(session_id, user_id)
    return {"code": 200 if ok else 404, "message": "ok" if ok else "会话不存在", "data": None}


async def _error_stream(msg: str):
    yield _sse("error", msg)
    yield _sse("done", {})

"""LLM 与系统提示词"""
from datetime import datetime, timedelta, timezone

from langchain_openai import ChatOpenAI

from .config import settings

SYSTEM_PROMPT = (
    "你是番茄时钟应用的智能助手，可以通过工具查询和操作用户的专注数据。"
    "你可以：查询专注统计、待办、标签、时长预设；创建、更新、归档待办。"
    "写操作执行前会请求用户确认。"
    "请用简洁的中文回答用户。"
)

# 中国标准时间（固定 UTC+8，无夏令时）
_CST = timezone(timedelta(hours=8))


def build_system_prompt() -> str:
    now = datetime.now(_CST)
    weekday = "一二三四五六日"[now.weekday()]
    return (
        SYSTEM_PROMPT
        + f"\n当前系统时间：{now.strftime('%Y-%m-%d %H:%M')}（星期{weekday}，中国标准时间）。"
        + "用户提到的时间（今天/明天/本周/周几等）请以该时间为准。"
    )


def build_llm() -> ChatOpenAI:
    return ChatOpenAI(
        api_key=settings.deepseek_api_key,
        base_url=settings.deepseek_base_url,
        model=settings.deepseek_model,
        temperature=0,
    )

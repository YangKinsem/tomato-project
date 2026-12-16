"""只读工具：通过 httpx 调用 Java 后端 REST 接口（工具不得直连数据库）"""
import json

import httpx
from langchain_core.tools import tool

from ..config import settings


def _call_get(token: str, path: str, params: dict | None = None) -> str:
    url = f"{settings.java_base_url}{path}"
    try:
        resp = httpx.get(url, params=params, headers={"token": token}, timeout=10)
        data = resp.json()
        # Java 后端业务错误也返回 HTTP 200，需先判断 body.code
        if resp.status_code == 200 and data.get("code") == 200:
            return json.dumps(data.get("data"), ensure_ascii=False)
        return json.dumps({"error": data.get("message", f"调用失败: {resp.status_code}")}, ensure_ascii=False)
    except Exception as e:
        return json.dumps({"error": str(e)}, ensure_ascii=False)


def build_tools(token: str) -> list:
    """根据当前请求的 token 构建工具，token 通过闭包注入，LLM 不可见"""

    @tool
    def get_focus_stats(type: str, startDate: str = "", endDate: str = "") -> str:
        """查询用户在某时间段内的专注统计数据。

        参数:
        - type: 统计粒度，取值 daily/weekly/monthly
        - startDate: 起始日期，格式 yyyy-MM-dd，可空
        - endDate: 结束日期，格式 yyyy-MM-dd，可空
        """
        params = {"type": type}
        if startDate:
            params["startDate"] = startDate
        if endDate:
            params["endDate"] = endDate
        return _call_get(token, "/records/stats", params)

    @tool
    def list_tasks(status: str = "", tagId: int = 0, page: int = 1, limit: int = 20) -> str:
        """查询用户的待办事项列表。

        参数:
        - status: 状态筛选，可选 pending/in_progress/completed/archived，空表示全部
        - tagId: 标签ID筛选，0 表示不筛选
        - page: 页码，默认 1
        - limit: 每页条数，默认 20
        """
        params = {"page": page, "limit": limit}
        if status:
            params["status"] = status
        if tagId:
            params["tagId"] = tagId
        return _call_get(token, "/tasks", params)

    @tool
    def list_tags() -> str:
        """查询用户的标签列表（含系统预设标签）。"""
        return _call_get(token, "/tags")

    @tool
    def list_durations() -> str:
        """查询用户的专注时长预设列表（即专注页面可选的时间选项，单位分钟）。"""
        return _call_get(token, "/durations")

    return [get_focus_stats, list_tasks, list_tags, list_durations]

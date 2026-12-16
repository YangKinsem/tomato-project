"""写工具：通过 httpx 调用 Java 后端 REST 写接口（工具不得直连数据库）"""
import json

import httpx
from langchain_core.tools import tool

from ..config import settings


def _call_json(token: str, method: str, path: str, body: dict | None = None) -> str:
    url = f"{settings.java_base_url}{path}"
    headers = {"token": token, "Content-Type": "application/json"}
    try:
        resp = httpx.request(method, url, json=body, headers=headers, timeout=10)
        data = resp.json()
        # Java 后端业务错误也返回 HTTP 200，需先判断 body.code
        if resp.status_code == 200 and data.get("code") == 200:
            return json.dumps(data.get("data"), ensure_ascii=False)
        return json.dumps({"error": data.get("message", f"调用失败: {resp.status_code}")}, ensure_ascii=False)
    except Exception as e:
        return json.dumps({"error": str(e)}, ensure_ascii=False)


def build_write_tools(token: str) -> list:
    """根据当前请求的 token 构建写工具，token 通过闭包注入，LLM 不可见"""

    @tool
    def create_task(title: str, tagId: int = 0, description: str = "", targetDuration: int = 0, dueDate: str = "") -> str:
        """创建待办事项。

        参数:
        - title: 标题，必填
        - tagId: 标签ID，0 表示不关联标签
        - description: 描述，可空
        - targetDuration: 目标专注时长（分钟），0 表示不设置
        - dueDate: 截止日期，格式 yyyy-MM-dd，可空
        """
        body = {"title": title}
        if tagId:
            body["tagId"] = tagId
        if description:
            body["description"] = description
        if targetDuration:
            body["targetDuration"] = targetDuration
        if dueDate:
            body["dueDate"] = dueDate
        return _call_json(token, "POST", "/tasks", body)

    @tool
    def update_task(id: int, title: str = "", description: str = "", tagId: int = 0, targetDuration: int = 0, status: str = "") -> str:
        """更新待办事项。

        参数:
        - id: 待办ID，必填
        - title: 新标题，空表示不修改
        - description: 新描述，空表示不修改
        - tagId: 新标签ID，0 表示不修改
        - targetDuration: 新目标专注时长（分钟），0 表示不修改
        - status: 新状态，可选 pending/in_progress/completed，空表示不修改
        """
        body = {}
        if title:
            body["title"] = title
        if description:
            body["description"] = description
        if tagId:
            body["tagId"] = tagId
        if targetDuration:
            body["targetDuration"] = targetDuration
        if status:
            body["status"] = status
        return _call_json(token, "PUT", f"/tasks/{id}", body)

    @tool
    def archive_task(id: int) -> str:
        """归档（删除）待办事项。归档后可恢复，属于可撤销的删除。

        参数:
        - id: 待办ID，必填
        """
        return _call_json(token, "PUT", f"/tasks/{id}/archive", {})

    return [create_task, update_task, archive_task]

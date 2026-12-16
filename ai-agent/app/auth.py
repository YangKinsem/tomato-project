"""JWT 校验：与 Java 后端共享密钥，提取 userId"""
import jwt
from fastapi import HTTPException

from .config import settings


def get_user_id_from_token(token: str | None) -> int:
    if not token:
        raise HTTPException(status_code=401, detail="未登录，缺少 token")
    try:
        payload = jwt.decode(token, settings.jwt_secret, algorithms=[settings.jwt_algorithm])
        return int(payload["sub"])
    except jwt.ExpiredSignatureError:
        raise HTTPException(status_code=401, detail="token 已过期")
    except Exception:
        raise HTTPException(status_code=401, detail="token 无效")

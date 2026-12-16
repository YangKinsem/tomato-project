"""应用配置：从环境变量读取，兼容 .env 文件"""
from pydantic_settings import BaseSettings, SettingsConfigDict


class Settings(BaseSettings):
    model_config = SettingsConfigDict(env_file=".env", env_file_encoding="utf-8", extra="ignore")

    # DeepSeek（OpenAI 兼容接口），真实密钥通过环境变量或 .env 注入，勿写入代码
    deepseek_api_key: str = ""
    deepseek_base_url: str = "https://api.deepseek.com"
    deepseek_model: str = "deepseek-chat"

    # Java 后端基础地址
    java_base_url: str = "http://java:8088/v1"

    # 会话数据存储目录（SQLite）
    data_dir: str = "/data"

    # JWT（与 Java 后端共享同一密钥，用于校验前端 token），必须由环境变量或 .env 注入
    jwt_secret: str = ""
    jwt_algorithm: str = "HS256"


settings = Settings()

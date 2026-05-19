# 音乐 App API 自动化测试

基于 Python + requests 的 API 自动化测试框架。

## 功能

- ✅ 自动登录获取 Token
- ✅ 获取歌曲列表
- ✅ 获取歌曲详情
- ✅ 验证音频可访问性

## 环境要求

- Python 3.8+
- 后端服务运行在 `http://localhost:8080`

## 安装

```bash
cd automation/api-test
pip install -r requirements.txt
```

## 配置

编辑 `.env` 文件：

```env
BASE_URL=http://localhost:8080
PHONE=13800138000
PASSWORD=123456
```

## 运行测试

```bash
# 方式 1: 直接运行
python -m src.test_login_and_play

# 方式 2: 作为模块运行
cd automation/api-test
python -c "from src.test_login_and_play import main; main()"
```

## 项目结构

```
api-test/
├── .env                    # 环境变量配置
├── requirements.txt        # Python 依赖
├── README.md              # 说明文档
└── src/
    ├── __init__.py
    ├── config.py          # 配置管理
    ├── client.py          # API 客户端封装
    └── test_login_and_play.py  # 主测试脚本
```

## 扩展

可以添加更多测试场景：
- 搜索歌曲测试
- 收藏/取消收藏测试
- 播放历史记录测试
- 订单创建和支付测试

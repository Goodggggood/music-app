import os
from dotenv import load_dotenv

load_dotenv()

class Config:
    BASE_URL = os.getenv('BASE_URL', 'http://localhost:8080')
    PHONE = os.getenv('PHONE', '13800138000')
    PASSWORD = os.getenv('PASSWORD', '123456')
    
    @property
    def api_url(self):
        return f"{self.BASE_URL}/api"

config = Config()

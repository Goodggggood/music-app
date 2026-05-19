import requests
from typing import Optional, Dict, Any
from .config import config

class ApiClient:
    def __init__(self):
        self.session = requests.Session()
        self.base_url = config.api_url
        self.access_token: Optional[str] = None
        
    def _headers(self) -> Dict[str, str]:
        headers = {
            'Content-Type': 'application/json',
            'Accept': 'application/json'
        }
        if self.access_token:
            headers['Authorization'] = f'Bearer {self.access_token}'
        return headers
    
    def login(self, phone: str, password: str) -> Dict[str, Any]:
        url = f"{self.base_url}/auth/login"
        payload = {
            'phone': phone,
            'password': password
        }
        
        response = self.session.post(
            url,
            json=payload,
            headers=self._headers()
        )
        response.raise_for_status()
        
        data = response.json()
        if data.get('code') == 200:
            self.access_token = data['data']['accessToken']
            print(f"✅ 登录成功: {data['data']['user']['nickname']}")
        else:
            raise Exception(f"登录失败: {data.get('message')}")
            
        return data['data']
    
    def get_song_list(self, page: int = 0, size: int = 10) -> Dict[str, Any]:
        url = f"{self.base_url}/song/list"
        params = {'page': page, 'size': size}
        
        response = self.session.get(
            url,
            params=params,
            headers=self._headers()
        )
        response.raise_for_status()
        
        data = response.json()
        if data.get('code') == 200:
            songs = data['data']['list']
            print(f"✅ 获取歌曲列表成功: 共 {len(songs)} 首")
            return data['data']
        else:
            raise Exception(f"获取歌曲列表失败: {data.get('message')}")
    
    def get_song_detail(self, song_id: int) -> Dict[str, Any]:
        url = f"{self.base_url}/song/{song_id}"
        
        response = self.session.get(
            url,
            headers=self._headers()
        )
        response.raise_for_status()
        
        data = response.json()
        if data.get('code') == 200:
            song = data['data']
            print(f"✅ 获取歌曲详情: {song['title']} - {song['artist']}")
            return song
        else:
            raise Exception(f"获取歌曲详情失败: {data.get('message')}")
    
    def check_audio_accessible(self, audio_url: str) -> bool:
        try:
            response = self.session.head(audio_url, timeout=5)
            if response.status_code == 200:
                print(f"✅ 音频可访问: {audio_url}")
                return True
            else:
                print(f"❌ 音频不可访问: HTTP {response.status_code}")
                return False
        except Exception as e:
            print(f"❌ 音频访问失败: {e}")
            return False

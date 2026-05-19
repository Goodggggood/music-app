# -*- coding: utf-8 -*-
"""
Music App API Automation Test - Single File Version
Login and play first song
"""
import requests
import os
from dotenv import load_dotenv

load_dotenv()

BASE_URL = os.getenv('BASE_URL', 'http://localhost:8080')
PHONE = os.getenv('PHONE', '13800138001')
PASSWORD = os.getenv('PASSWORD', '123456')
API_URL = BASE_URL + '/api'


class ApiClient:
    def __init__(self):
        self.session = requests.Session()
        self.access_token = None

    def _headers(self):
        headers = {
            'Content-Type': 'application/json',
            'Accept': 'application/json'
        }
        if self.access_token:
            headers['Authorization'] = 'Bearer ' + self.access_token
        return headers

    def login(self, phone, password):
        url = API_URL + '/auth/login'
        payload = {'phone': phone, 'password': password}
        response = self.session.post(url, json=payload, headers=self._headers())
        
        # Print response for debugging
        print('[DEBUG] Response status:', response.status_code)
        print('[DEBUG] Response body:', response.text)
        
        response.raise_for_status()
        data = response.json()
        if data.get('code') == 200:
            self.access_token = data['data']['accessToken']
            print('[OK] Login success: ' + data['data']['user']['nickname'])
        else:
            raise Exception('Login failed: ' + data.get('message', ''))
        return data['data']

    def get_song_list(self, page=0, size=10):
        url = API_URL + '/song/list'
        params = {'page': page, 'size': size}
        response = self.session.get(url, params=params, headers=self._headers())
        response.raise_for_status()
        data = response.json()
        if data.get('code') == 200:
            songs = data['data']['list']
            print('[OK] Get song list: ' + str(len(songs)) + ' songs')
            return data['data']
        else:
            raise Exception('Get song list failed: ' + data.get('message', ''))

    def get_song_detail(self, song_id):
        url = API_URL + '/song/' + str(song_id)
        response = self.session.get(url, headers=self._headers())
        response.raise_for_status()
        data = response.json()
        if data.get('code') == 200:
            song = data['data']
            print('[OK] Get song detail: ' + song['title'] + ' - ' + song['artist'])
            return song
        else:
            raise Exception('Get song detail failed: ' + data.get('message', ''))

    def check_audio(self, audio_url):
        try:
            response = self.session.head(audio_url, timeout=5)
            if response.status_code == 200:
                print('[OK] Audio accessible: ' + audio_url)
                return True
            else:
                print('[FAIL] Audio not accessible: HTTP ' + str(response.status_code))
                return False
        except Exception as e:
            print('[FAIL] Audio access failed: ' + str(e))
            return False


def main():
    print('=' * 50)
    print('Music App API Test - Login and Play')
    print('=' * 50)

    client = ApiClient()

    try:
        # Step 1: Login
        print('\n[Step 1] Login...')
        login_data = client.login(PHONE, PASSWORD)
        user = login_data['user']
        print('   User: ' + user['nickname'] + ' (VIP Level: ' + str(user['vipLevel']) + ')')

        # Step 2: Get song list
        print('\n[Step 2] Get song list...')
        song_list = client.get_song_list(page=0, size=10)
        songs = song_list['list']

        if not songs:
            print('[FAIL] Song list is empty')
            return

        # Step 3: Get first song detail
        print('\n[Step 3] Get first song detail...')
        first_song = songs[0]
        song_id = first_song['id']
        song_detail = client.get_song_detail(song_id)

        print('\n   Song Info:')
        print('   - Title: ' + song_detail['title'])
        print('   - Artist: ' + song_detail['artist'])
        print('   - Album: ' + song_detail['album'])
        print('   - Duration: ' + str(song_detail['duration']) + ' seconds')
        print('   - VIP Only: ' + ('Yes' if song_detail['isVipOnly'] else 'No'))

        # Step 4: Check audio accessibility
        print('\n[Step 4] Check audio accessibility...')
        audio_url = song_detail['audioUrl']
        is_accessible = client.check_audio(audio_url)

        # Summary
        print('\n' + '=' * 50)
        print('[DONE] Test completed!')
        print('=' * 50)
        print('\nTest Summary:')
        print('  - Login: OK')
        print('  - Get song list: OK (' + str(len(songs)) + ' songs)')
        print('  - Get song detail: OK (' + song_detail['title'] + ')')
        print('  - Audio accessible: ' + ('OK' if is_accessible else 'FAIL'))

        if is_accessible:
            print('\n[SUCCESS] Play simulation successful!')
            print('   Audio URL: ' + audio_url)

    except Exception as e:
        print('\n[ERROR] Test failed: ' + str(e))
        import traceback
        traceback.print_exc()
        raise


if __name__ == '__main__':
    main()

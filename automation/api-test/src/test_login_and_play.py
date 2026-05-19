#!/usr/bin/env python3
"""
自动化测试脚本：登录并播放第一首歌曲
流程：
1. 登录获取 Token
2. 获取歌曲列表
3. 获取第一首歌曲详情
4. 验证音频可访问性
"""

from .client import ApiClient
from .config import config


def main():
    print("=" * 50)
    print("🎵 音乐 App 自动化测试 - 登录并播放")
    print("=" * 50)
    
    client = ApiClient()
    
    try:
        # 步骤 1: 登录
        print("\n📱 步骤 1: 登录...")
        login_data = client.login(config.PHONE, config.PASSWORD)
        user = login_data['user']
        print(f"   用户: {user['nickname']} (VIP等级: {user['vipLevel']})")
        
        # 步骤 2: 获取歌曲列表
        print("\n🎶 步骤 2: 获取歌曲列表...")
        song_list = client.get_song_list(page=0, size=10)
        songs = song_list['list']
        
        if not songs:
            print("❌ 歌曲列表为空，无法继续测试")
            return
        
        # 步骤 3: 获取第一首歌曲详情
        print("\n🎵 步骤 3: 获取第一首歌曲详情...")
        first_song = songs[0]
        song_id = first_song['id']
        song_detail = client.get_song_detail(song_id)
        
        print(f"\n   歌曲信息:")
        print(f"   - 标题: {song_detail['title']}")
        print(f"   - 歌手: {song_detail['artist']}")
        print(f"   - 专辑: {song_detail['album']}")
        print(f"   - 时长: {song_detail['duration']} 秒")
        print(f"   - VIP专享: {'是' if song_detail['isVipOnly'] else '否'}")
        
        # 步骤 4: 验证音频可访问性
        print("\n🔊 步骤 4: 验证音频可访问性...")
        audio_url = song_detail['audioUrl']
        is_accessible = client.check_audio_accessible(audio_url)
        
        # 汇总
        print("\n" + "=" * 50)
        print("✅ 测试完成!")
        print("=" * 50)
        print(f"\n测试摘要:")
        print(f"  - 登录: ✅ 成功")
        print(f"  - 获取歌曲列表: ✅ {len(songs)} 首歌曲")
        print(f"  - 获取歌曲详情: ✅ {song_detail['title']}")
        print(f"  - 音频可访问: {'✅ 是' if is_accessible else '❌ 否'}")
        
        if is_accessible:
            print(f"\n🎉 模拟播放成功! 音频地址:")
            print(f"   {audio_url}")
        
    except Exception as e:
        print(f"\n❌ 测试失败: {e}")
        raise


if __name__ == '__main__':
    main()

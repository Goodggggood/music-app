export interface Song {
  id: number
  title: string
  artist: string
  album: string
  coverUrl: string
  audioUrl: string
  lyrics: string
  duration: number
  price: number
  isVipOnly: boolean
  playCount: number
}

export interface Playlist {
  id: number
  name: string
  coverUrl: string
  songs: Song[]
  songCount: number
}

export interface LyricLine {
  time: number
  text: string
}

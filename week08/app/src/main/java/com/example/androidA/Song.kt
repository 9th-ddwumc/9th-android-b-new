package com.example.androidA

import java.io.Serializable
import androidx.room.Entity
import androidx.room.PrimaryKey

//제목, 가수, 사진,재생시간,현재 재생시간, isplaying(재생 되고 있는지)
@Entity(tableName = "SongTable")
data class Song(
    var title: String = "",
    var singer: String = "",
    val rank: Int? = null,
    var coverImg: Int? = null,
    var second: Int = 0,
    var playTime: Int = 0,
    var isPlaying: Boolean = false,
    var isLike: Boolean = false,
    var albumIdx: Int = 0
//    var music: String = ""
) : Serializable {
    @PrimaryKey(autoGenerate = true) var id: Int = 0
}
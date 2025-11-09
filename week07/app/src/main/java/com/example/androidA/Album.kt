package com.example.androidA

import java.util.*
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "AlbumTable")
data class Album(
    var title: String? = "",
    var singer: String? = "",
    var coverImg: Int? = null,
    var detail: String? = null,
    var isPlaying: Boolean = false
    // var songs: ArrayList<Song>? = null
) {
    @PrimaryKey(autoGenerate = false) var id: Int = 0 // album의 pk는 임의로 지정해주기 위해 autogenerate 안씁니다.
}

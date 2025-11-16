package ddwu.com.mobile.flo_week2.data.Entity

import java.io.Serializable

data class Song (
    var id: Int?  = null,
    var title: String = "",
    var singer: String = "",
    var second: Int = 0,
    var playTime: Int = 0,
    var isPlaying: Boolean = false,
    var music: String = "",
    var coverImg: String? = null,
    var isLike: Boolean = false,
    var albumIdx: Int = 0
) : Serializable
package ddwu.com.mobile.flo_week2.data.init

import java.io.Serializable

class SavedSongDto(
    val title: String,
    val singer: String,
    val coverImg: Int,
    val releaseDt: String,
    val albumType: String,
    val category: String,
    var isPlaying: Boolean = false
) : Serializable
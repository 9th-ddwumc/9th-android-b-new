package ddwu.com.mobile.flo_week2.data.Entity


import com.google.firebase.database.Exclude
import ddwu.com.mobile.flo_week2.data.init.TrackDto
import java.io.Serializable

data class Album (
    var id: Int?  = null,
    var title: String = "",
    var singer: String = "",
    var coverImg: String? = null,
    var tracks: List<TrackDto> = listOf()
) : Serializable{
    @get:Exclude
    var key: String? = null
}

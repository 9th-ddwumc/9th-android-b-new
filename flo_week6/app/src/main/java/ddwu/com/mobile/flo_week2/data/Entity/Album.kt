package ddwu.com.mobile.flo_week2.data.Entity


import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity(tableName = "AlbumTable")
data class Album (
    @PrimaryKey(autoGenerate = true)
    var id: Int?  = null,
    var title: String = "",
    var singer: String = "",
    var isLike: Boolean = false,
    var coverImg: String? = null,
) : Serializable

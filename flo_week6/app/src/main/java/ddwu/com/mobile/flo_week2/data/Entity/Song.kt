package ddwu.com.mobile.flo_week2.data.Entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity(
    foreignKeys = [
        ForeignKey(
            entity = Album::class,
            parentColumns = ["id"],
            childColumns = ["albumIdx"],
            onDelete = ForeignKey.CASCADE
        )],
    tableName = "SongTable")
data class Song (
    @PrimaryKey(autoGenerate = true)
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
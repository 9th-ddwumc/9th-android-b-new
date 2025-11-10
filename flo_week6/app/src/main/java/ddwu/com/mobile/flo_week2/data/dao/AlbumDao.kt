package ddwu.com.mobile.flo_week2.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import ddwu.com.mobile.flo_week2.data.Entity.Album
import kotlinx.coroutines.flow.Flow

@Dao
interface AlbumDao {
    @Insert
    suspend fun insert(vararg album: Album) : LongArray

    @Update
    suspend fun update(album: Album)

    @Delete
    suspend fun delete(album: Album)

    @Query("SELECT * FROM AlbumTable")
    suspend fun getAllAlbums(): List<Album>
}
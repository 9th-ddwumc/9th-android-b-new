package dduw.com.mobile.week7_gini.roomDB

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AlbumDao {
    @Insert
    suspend fun insertAlbum(album: Album)

    @Update
    suspend fun updateAlbum(album: Album)

    @Delete
    suspend fun deleteAlbum(album: Album)

    @Query("SELECT * FROM AlbumTable")
    fun getAlbums(): Flow<List<Album>>

    // isLike가 true인 앨범만 가져오기
    @Query("SELECT * FROM AlbumTable WHERE isLike = 1")
    fun getLikedAlbums(): Flow<List<Album>>
}
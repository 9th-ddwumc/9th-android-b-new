package ddwu.com.mobile.flo_week2.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import ddwu.com.mobile.flo_week2.data.Entity.Song

@Dao
interface SongDao {
    @Insert
    suspend fun insert(vararg song: Song) : LongArray

    @Update
    suspend fun update(song: Song)

    @Delete
    suspend fun delete(song: Song)

    @Query("SELECT * FROM SongTable WHERE id = :id")
    suspend fun getSong(id: Int) : Song

    @Query("SELECT * FROM SongTable")
    suspend fun getAllSongs(): List<Song>

    @Query("UPDATE SongTable SET isLike = :isLike WHERE id = :id")
    suspend fun updateIsLikeById(isLike: Boolean, id: Int?)

    @Query("SELECT * FROM SongTable WHERE isLike = :isLike")
    suspend fun getLikedSongs(isLike: Boolean): List<Song>
}
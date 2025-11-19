package dduw.com.mobile.week7_gini.roomDB

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface SongDao {
    @Insert
    suspend fun insertSong(song: Song)

    @Update
    suspend fun updateSong(song: Song)

    @Delete
    suspend fun deleteSong(song: Song)

    @Query("SELECT * FROM SongTable")
    suspend fun getSongs(): List<Song>

    @Query("SELECT * FROM SongTable")
    suspend fun getAllSongs(): List<Song>

    @Query("SELECT * FROM SongTable WHERE id = :id LIMIT 1")
    suspend fun getSongById(id: Int): Song?

    @Query("UPDATE SongTable SET isLike = :isLike WHERE id = :songId")
    suspend fun updateIsLikeById(songId: Int, isLike: Boolean): Int

    @Query("SELECT * FROM SongTable WHERE isLike = 1")
    suspend fun getLikedSongs(): List<Song>

}
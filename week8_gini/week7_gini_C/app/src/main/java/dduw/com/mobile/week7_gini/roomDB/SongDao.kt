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
    fun getSongs(): Flow<List<Song>>

    @Query("SELECT * FROM SongTable")
    suspend fun getAllSongs(): List<Song>
}
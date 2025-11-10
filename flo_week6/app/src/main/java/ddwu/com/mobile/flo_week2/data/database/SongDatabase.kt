package ddwu.com.mobile.flo_week2.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import ddwu.com.mobile.flo_week2.data.Entity.Album
import ddwu.com.mobile.flo_week2.data.Entity.Song
import ddwu.com.mobile.flo_week2.data.dao.AlbumDao
import ddwu.com.mobile.flo_week2.data.dao.SongDao

@Database([Song::class, Album::class], version = 1)
abstract class SongDatabase : RoomDatabase() {
    abstract fun songDao(): SongDao
    abstract fun albumDao(): AlbumDao

    companion object{
        @Volatile private var INSTANSE : SongDatabase? = null

        fun getDatabase(context: Context) : SongDatabase{
            return INSTANSE ?: synchronized(this){
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    SongDatabase::class.java,
                    "song_database"
                ).build()
                INSTANSE = instance
                instance
            }
        }
    }
}
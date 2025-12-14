package com.example.androidA

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [Song::class, User::class, Like::class, Album::class], version = 2)
abstract class SongDatabase: RoomDatabase() {
    abstract fun albumDao(): AlbumDao
    abstract fun songDao(): SongDao
    abstract fun userDao(): UserDao

    companion object {
        private var instance: com.example.androidA.SongDatabase? = null

        @Synchronized
        fun getInstance(context: Context): com.example.androidA.SongDatabase? {
            if (instance == null) {
                synchronized(com.example.androidA.SongDatabase::class){
                    instance = Room.databaseBuilder(
                        context.applicationContext,
                        com.example.androidA.SongDatabase::class.java,
                        "song-database"//다른 데이터 베이스랑 이름겹치면 꼬임
                    ).allowMainThreadQueries().build()
                }
            }

            return instance
        }
    }
}
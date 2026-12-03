package com.sharmadhiraj.cinema.data

import androidx.room.Database
import androidx.room.RoomDatabase
import com.sharmadhiraj.cinema.model.Movie

@Database(entities = [Movie::class], version = 1)
abstract class CinemaDatabase : RoomDatabase() {
    abstract fun favoriteDao(): FavoriteDao
}

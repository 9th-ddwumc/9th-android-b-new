package dduw.com.mobile.week10_gini.roomDB

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
@Dao
interface UserDao {
    @Insert
    suspend fun insertUser(user: User)

    @Update
    suspend fun updateUser(user: User)

    @Delete
    suspend fun deleteUser(user: User)

    @Query("SELECT * FROM UserTable")
    suspend fun getUsers(): List<User>

    @Query("SELECT * FROM UserTable WHERE user_name = :userId AND user_password = :password LIMIT 1")
    suspend fun getLoginUser(userId: String, password: String): User?
}
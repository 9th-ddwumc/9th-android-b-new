package dduw.com.mobile.week8_gini.roomDB

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "UserTable")
data class User(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "user_id") val id: Int? = null,

    @ColumnInfo(name = "user_name") var name: String = "",
    var email: String = "",
    var password: String = ""
)
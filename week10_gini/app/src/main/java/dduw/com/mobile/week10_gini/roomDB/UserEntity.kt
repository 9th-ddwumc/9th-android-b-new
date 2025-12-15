package dduw.com.mobile.week10_gini.roomDB

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName

@Entity(tableName = "UserTable")
data class User(
    @PrimaryKey(autoGenerate = true)
    val userIdx: Int = 0,

    @ColumnInfo(name = "user_name")
    @SerializedName(value = "user_name")
    var name: String = "",

    @ColumnInfo(name = "user_email")
    @SerializedName(value = "user_email")
    var email: String = "",

    @ColumnInfo(name = "user_password")
    @SerializedName(value = "user_password")
    var password: String = "",

    @ColumnInfo(name = "user_nickname")
    @SerializedName(value = "user_nickname")
    var nickname: String = ""
)
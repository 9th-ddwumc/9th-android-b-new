package ddwu.com.mobile.flo_week2.data.dto

import java.io.Serializable

data class User(
    val id: Int,
    val email: String,
    val name: String,
    val accessToken: String? = null
) : Serializable


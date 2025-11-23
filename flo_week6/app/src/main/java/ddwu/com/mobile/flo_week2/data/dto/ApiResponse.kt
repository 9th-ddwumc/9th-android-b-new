package ddwu.com.mobile.flo_week2.data.dto

data class ApiResponse<T>(
    val status : String,
    val code : String,
    val message : String,
    val data : T? = null
)

// 실제 data
data class LoginData(
    val name: String,
    val memberId: Int,
    var accessToken : String
)

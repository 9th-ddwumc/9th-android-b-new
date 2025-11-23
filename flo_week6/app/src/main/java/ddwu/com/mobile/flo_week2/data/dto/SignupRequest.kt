package ddwu.com.mobile.flo_week2.data.dto

import java.io.Serializable

data class SignupRequest(
    var email: String? = null,
    var password: String? = null,
    var name: String? = null,
) : Serializable
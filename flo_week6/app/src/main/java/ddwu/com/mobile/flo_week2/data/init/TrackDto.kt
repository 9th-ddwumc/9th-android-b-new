package ddwu.com.mobile.flo_week2.data.init

import java.io.Serializable

class TrackDto(
    var id: String?,
    var title: String?,
    var singer: String?,
) : Serializable{
    constructor() : this(null, null, null)
}

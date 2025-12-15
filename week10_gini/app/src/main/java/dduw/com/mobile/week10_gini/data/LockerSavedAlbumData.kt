package dduw.com.mobile.week10_gini.data

import dduw.com.mobile.week10_gini.R

data class LockerSavedAlbumData(
    val albumId: Int?,
    val album: String = "", //앨범제목
    val singer: String? = "", //가수
    val albumInfo: String? = "댄스|정규|팝", //앨범 정보명
    val image : Int = R.drawable.img_album_exp2
)

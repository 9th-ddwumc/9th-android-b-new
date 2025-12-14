package dduw.com.mobile.week10_gini

import android.app.Application
import com.kakao.sdk.common.KakaoSdk

class CustomApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // 다른 초기화 코드들

        // Kakao SDK 초기화
        KakaoSdk.init(this, "529e3ace509edecef43fcd89d53fd440")
    }
}
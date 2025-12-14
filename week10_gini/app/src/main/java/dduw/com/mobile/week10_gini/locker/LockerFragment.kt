package dduw.com.mobile.week10_gini.locker

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import dduw.com.mobile.week10_gini.databinding.FragmentLockerBinding
import com.google.android.material.tabs.TabLayoutMediator
import com.kakao.sdk.user.UserApiClient
import dduw.com.mobile.week10_gini.loginSignup.LoginActivity

class LockerFragment : Fragment() {

    lateinit var binding: FragmentLockerBinding

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentLockerBinding.inflate(inflater, container, false)

        return binding.root
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        //ViewPager2에 어댑터 연결
        //Adaptor는 아까 작성한 LockerViewApadtor
        binding.vpLockerLockerFragment.adapter = LockerViewAdaptor(this)

        // TabLayout과 ViewPager2 연결
        TabLayoutMediator(binding.tblStorelayLockerFragment, binding.vpLockerLockerFragment) { tab, position ->
            tab.text = when (position) {
                0 -> "저장한 곡"
                1 -> "음악파일"
                2 -> "저장앨범"
                else -> ""
            }
        }.attach()

        setAuthButtonState()
    }

    private fun setAuthButtonState() {
        // 1. 현재 로그인 토큰 상태 확인 (카카오 SDK 기능)
        UserApiClient.instance.accessTokenInfo { tokenInfo, error ->
            if (error != null) {
                // 토큰 정보가 없거나 에러 발생: 로그인이 필요함
                binding.txtLogin.text = "로그인"
                binding.txtLogin.setOnClickListener {
                    // 로그인 버튼 클릭 시: LoginActivity로 이동
                    val intent = Intent(context, LoginActivity::class.java)
                    startActivity(intent)
                }
            } else {
                // 토큰 정보가 유효함: 로그아웃 가능
                binding.txtLogin.text = "로그아웃"
                binding.txtLogin.setOnClickListener {
                    UserApiClient.instance.logout { error ->
                        if (error != null) {
                            Log.e("kakao", "로그아웃 실패. SDK에서 토큰 폐기됨", error)
                        }
                        else {
                            Log.i("kakao", "로그아웃 성공. SDK에서 토큰 폐기됨")
                            setAuthButtonState()
                        }
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // Fragment가 다시 화면에 나타날 때마다 상태 확인 (로그인 성공 후 돌아왔을 경우 대비)
        setAuthButtonState()
    }
}

package dduw.com.mobile.week10_gini.home

import android.content.Context
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import dduw.com.mobile.week10_gini.MainActivity
import dduw.com.mobile.week10_gini.MiniPlayerUpdater
import dduw.com.mobile.week10_gini.R
import dduw.com.mobile.week10_gini.album.AlbumFragment
import dduw.com.mobile.week10_gini.data.TodayMusicData
import dduw.com.mobile.week10_gini.databinding.FragmentHomeBinding
import dduw.com.mobile.week10_gini.roomDB.Album
import dduw.com.mobile.week10_gini.roomDB.AlbumDao
import dduw.com.mobile.week10_gini.roomDB.AlbumDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import me.relex.circleindicator.CircleIndicator3
import java.util.Timer
import kotlin.concurrent.timer

class HomeFragment : Fragment() {

    lateinit var binding: FragmentHomeBinding

    private lateinit var miniPlayerUpdater: MiniPlayerUpdater

    private val handler = Handler(Looper.getMainLooper())
    private var timerTask: Timer? = null

    override fun onAttach(context: Context) {
        super.onAttach(context)
        if (context is MiniPlayerUpdater) {
            miniPlayerUpdater = context
        } else {
            // 오류 처리
            throw RuntimeException("$context must implement MiniPlayerUpdater")
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentHomeBinding.inflate(inflater, container, false)

        //ViewPager2 참조
        val homeViewPager = binding.homePannelViewpager2
        val indicator: CircleIndicator3 = binding.indicator

        //어댑터 연결
        val bannerAdapter = BannerVPAdapter(this)
        homeViewPager.adapter = bannerAdapter

        //인디케이터 연결
        indicator.setViewPager(homeViewPager)

        // 자동슬라이드 함수
        startAutoSlide(bannerAdapter)

        return binding.root
    }


    private fun startAutoSlide(adpater : BannerVPAdapter) {
        val delay = 3000L // 3초 후에 시작
        val period = 3000L // 3초 간격

        timerTask = timer(period = period) {
            handler.post {
                // ViewPager2 ID를 homePannelViewpager2로 통일하여 사용
                val viewPager = binding.homePannelViewpager2

                // 다음 페이지 인덱스 계산
                val nextItem = viewPager.currentItem + 1

                if (nextItem < adpater.itemCount) {
                    viewPager.currentItem = nextItem
                } else {
                    viewPager.currentItem = 0 // 마지막 페이지에서 첫 페이지로 순환
                }
            }
        }
    }

    override fun onPause() {
        super.onPause()
        // 타이머의 모든 예약된 작업을 중지+타이머 종료
        timerTask?.cancel()
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val db = AlbumDatabase.Companion.getInstance(requireContext())
        val albumDao = db!!.albumDao()

        CoroutineScope(Dispatchers.IO).launch {
            val allAlbum = albumDao.getAlbums()

            if (allAlbum.isEmpty()) {
                setAlbumData(albumDao)
            }

            val albumsFromDb = albumDao.getAlbums()

            val todayMusicDataList = albumsFromDb.map { album ->
                TodayMusicData(
                    albumId = album.id,
                    albumImg = album.coverImg,
                    title = album.title,
                    singer = album.singer,
                    firstSongTitle = album.firstSongTitle
                )
            }


            withContext(Dispatchers.Main) {
                val adapter = TodayMusicAdapter(todayMusicDataList)

                val sharedPreferences =
                    requireContext().getSharedPreferences("album", Context.MODE_PRIVATE)

                adapter.onAlbumItemClicked = { clickedItem ->   //아이템이 클릭되면 해당 앨범의 id가
                    //sharedPreference에 저장되고 앨범프레그먼트로 그 값을 넘김

                    with(sharedPreferences.edit()) {
                        putInt(
                            "albumId",
                            clickedItem.albumId
                        ) // clickedItem.id는 TodayMusicData에 있어야 합니다.
                        apply()
                    }

                    (context as MainActivity).supportFragmentManager.beginTransaction()
                        .replace(R.id.main_frm, AlbumFragment())   //AlbumFragment로 이동
                        .commitAllowingStateLoss()
                }

                adapter.onPlayButtonClicked = { item ->
                    // MiniPlayerUpdater 인터페이스를 통해 Activity의 함수를 호출합니다.
                    miniPlayerUpdater.updateMiniPlayer(item.firstSongTitle, item.singer)
                }

                binding.homeTodayMusicRecyclerview.layoutManager =
                    LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
                binding.homeTodayMusicRecyclerview.adapter = adapter
            }

        }
    }

    private suspend fun setAlbumData(albumDao: AlbumDao){
        albumDao.insertAlbum(
            Album(
                1,
                title = "IU 5th Album 'LILAC'",
                singer = "아이유(IU)",
                coverImg = R.drawable.img_album_exp2,
                firstSongTitle = "Liac"
            )
        )
        albumDao.insertAlbum(
            Album(
                2,
                title = "Butter",
                singer = "방탄소년단(BTS)",
                coverImg = R.drawable.img_album_exp,
                firstSongTitle = "Liac"
            )
        )
        albumDao.insertAlbum(
            Album(
                3,
                title = "iScreaM Vol.10: Next Level Remixes",
                singer = "에스파(aespa)",
                coverImg = R.drawable.img_album_exp3,
                firstSongTitle = "Next Level"
            )
        )
        albumDao.insertAlbum(
            Album(
                4,
                title = "자몽살구클럽",
                singer = "한로로",
                coverImg = R.drawable.img_album_exp4,
                firstSongTitle = "내일에서 온 티켓"
            )
        )
    }
}
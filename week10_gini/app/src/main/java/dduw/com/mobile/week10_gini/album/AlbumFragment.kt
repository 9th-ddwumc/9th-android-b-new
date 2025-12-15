package dduw.com.mobile.week10_gini.album

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.google.android.material.tabs.TabLayoutMediator
import dduw.com.mobile.week10_gini.home.HomeFragment
import dduw.com.mobile.week10_gini.R
import dduw.com.mobile.week10_gini.databinding.FragmentAlbumBinding
import dduw.com.mobile.week10_gini.roomDB.Album
import dduw.com.mobile.week10_gini.roomDB.AlbumDao
import dduw.com.mobile.week10_gini.roomDB.AlbumDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AlbumFragment : Fragment() {

    lateinit var binding: FragmentAlbumBinding
    private lateinit var album: Album // 앨범 데이터를 저장할 변수
    private val albumDao: AlbumDao by lazy { AlbumDatabase.getInstance(requireContext())!!.albumDao() }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentAlbumBinding.inflate(inflater,container,false)

        binding.albumBackIv.setOnClickListener {
            parentFragmentManager.beginTransaction()    //액티비티 <-> 프레그먼트 (supportFrangmentManager)
                                                        //액티비티들의 자식 프레그먼트 <-> 프레그먼트 이동 (parentFramgnetMangerb         )
                .replace(R.id.main_frm, HomeFragment())
                .commitAllowingStateLoss()
        }

        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // SharedPreferences에서 albumId를 가져오기
        val sharedPreferences = requireContext().getSharedPreferences("album", Context.MODE_PRIVATE)
        val albumId = sharedPreferences.getInt("albumId", 0)

        // DB에서 앨범 데이터 로드
        loadAlbumData(albumId)

        //ViewPager2에 어댑터 연결
        binding.vpAlbumAlbumFragment.adapter = AlbumViewAdaptor(this)

        // TabLayout과 ViewPager2 연결
        TabLayoutMediator(binding.tablAlbumAlbumFragment, binding.vpAlbumAlbumFragment) { tab, position ->
            tab.text = when (position) {
                0 -> "수록곡"
                1 -> "상세정보"
                2 -> "영상"
                else -> ""
            }
        }.attach()


        binding.albumLikeIv.setOnClickListener {
            toggleLike(album)
        }
    }

    private fun setLikeStatus(isLike: Boolean) {
        if (isLike) {
            binding.albumLikeIv.setImageResource(R.drawable.ic_my_like_on)
        } else {
            binding.albumLikeIv.setImageResource(R.drawable.ic_my_like_off)
        }
    }

    private fun toggleLike(album: Album) {
        album.isLike = !album.isLike // 좋아요 상태를 반전
        setLikeStatus(album.isLike)

        // DB에 업데이트 반영
        CoroutineScope(Dispatchers.IO).launch {
            albumDao.updateAlbum(album)
        }
    }
    private fun loadAlbumData(albumId: Int) {
        CoroutineScope(Dispatchers.IO).launch {
            // DB에서 해당 ID의 앨범 데이터를 가져옵니다. (RoomDB는 DAO 메소드를 suspend로 선언해야 합니다.)
            val fetchedAlbum = albumDao.getAlbumById(albumId)

            if (fetchedAlbum != null) {
                album = fetchedAlbum // 클래스 멤버 변수에 저장

                // UI 업데이트는 Main 스레드에서 수행합니다.
                withContext(Dispatchers.Main) {
                    setUi(album)
                }
            } else {
                withContext(Dispatchers.Main) {
                    Toast.makeText(requireContext(), "앨범 정보를 찾을 수 없습니다. ID: $albumId", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun setUi(album: Album) {
        binding.albumMusicTitleTv.text = album.title
        binding.albumSingerNameTv.text = album.singer
        binding.albumAlbumIv.setImageResource(album.coverImg)

        // 좋아요 상태 초기 반영
        setLikeStatus(album.isLike)
    }
}


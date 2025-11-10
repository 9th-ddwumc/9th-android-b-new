package ddwu.com.mobile.flo_week2.fragment

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.viewpager2.widget.ViewPager2
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import ddwu.com.mobile.flo_week2.MainActivity
import ddwu.com.mobile.flo_week2.adapter.BannerVPAdapter
import ddwu.com.mobile.flo_week2.R
import ddwu.com.mobile.flo_week2.adapter.AlbumAdapter
import ddwu.com.mobile.flo_week2.data.AlbumDto
import ddwu.com.mobile.flo_week2.data.AlbumDao
import ddwu.com.mobile.flo_week2.data.Entity.Album
import ddwu.com.mobile.flo_week2.data.Entity.Song
import ddwu.com.mobile.flo_week2.databinding.FragmentHomeBinding
import ddwu.com.mobile.flo_week2.fragment.banner.BannerFragment
import java.util.Timer
import kotlin.concurrent.scheduleAtFixedRate
class HomeFragment : Fragment() {
    private val timer = Timer()
    private val handler = Handler(Looper.getMainLooper())
    lateinit var homeBinding: FragmentHomeBinding
    lateinit var bannerAdapter: BannerVPAdapter

    // Firebase
    private lateinit var uid: String
    private lateinit var database: FirebaseDatabase
    private lateinit var albums: ArrayList<Song>


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        homeBinding = FragmentHomeBinding.inflate(inflater, container, false)

        // ViewPager2 설정
        val imageList = listOf(
            R.drawable.img_first_album_default,
            R.drawable.discovery_banner_aos,
            R.drawable.img_potcast_exp
        )
        bannerAdapter = BannerVPAdapter(this, imageList)
        homeBinding.homeViewPager.adapter = bannerAdapter
        homeBinding.homeViewPager.orientation = ViewPager2.ORIENTATION_HORIZONTAL

        homeBinding.homePannelIndicator.setViewPager(homeBinding.homeViewPager)

        // 자동 슬라이드
        startAutoSlide(bannerAdapter)

        // Album RecyclerView 설정
        uid = "riKIA0JW6tXsLTC05pUgXzpX9NU2"
        database = FirebaseDatabase.getInstance()
        val userRef = database.getReference("users").child(uid)
        val albumsRef = userRef.child("songList")
        albumsRef.addValueEventListener(object : com.google.firebase.database.ValueEventListener {
            override fun onDataChange(snapshot: com.google.firebase.database.DataSnapshot) {
                val albums = ArrayList<Song>()
                for (albumSnapshot in snapshot.children) {
                    albumSnapshot.getValue(Song::class.java)?.let {
                        albums.add(it)
                    }
                }

                // 어댑터 생성 및 RecyclerView에 연결
                val adapter = AlbumAdapter(albums)
                val layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)

                homeBinding.homeRecyclerView.layoutManager = layoutManager
                homeBinding.homeRecyclerView.adapter = adapter

                // 클릭 리스너 설정
                adapter.setOnItemClickListener(object : AlbumAdapter.OnItemClickListener {
                    override fun onItemClick(album: Song) {
                        val bundle = Bundle().apply {
                            putSerializable("album", album)
                        }

                        val albumFragment = AlbumFragment().apply {
                            arguments = bundle
                        }

                        parentFragmentManager.beginTransaction()
                            .replace(R.id.main_fragmentContainer, albumFragment)
                            .addToBackStack(null)
                            .commit()
                    }
                })

                adapter.setOnPlayButtonClickListener(object : AlbumAdapter.OnPlayButtonClickListener {
                    override fun onPlayButtonClick(album: Song) {
                        (requireActivity() as MainActivity).onPlayButtonClicked(album)
                    }
                })
            }

            override fun onCancelled(error: com.google.firebase.database.DatabaseError) {
                // 데이터 로딩 실패 시 처리 (예: 로그 출력)
                android.util.Log.w("HomeFragment", "Failed to read albums.", error.toException())
            }
        })

        return homeBinding.root
    }

    companion object {
        /**
         * Use this factory method to create a new instance of
         * this fragment using the provided parameters.
         *
         * @param param1 Parameter 1.
         * @param param2 Parameter 2.
         * @return A new instance of fragment HomeFragment.
         */
        // TODO: Rename and change types and number of parameters
        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            HomeFragment().apply {
                arguments = Bundle().apply {
                }
            }
    }
    /*
    override fun onPause() {
        super.onPause()
        timer.cancel() // 타이머 중지
    }

    override fun onResume() {
        super.onResume()
        startAutoSlide(bannerAdapter) // 타이머 재시작
    }

    override fun onDestroyView() {
        timer.cancel()
        super.onDestroyView()
    }


     */
    private fun startAutoSlide(adapter: BannerVPAdapter) {
        timer.scheduleAtFixedRate(3000, 3000){
            handler.post{
                val nextItem = homeBinding.homeViewPager.currentItem + 1
                if(nextItem < adapter.itemCount){
                    homeBinding.homeViewPager.currentItem = nextItem
                }
                else{
                    homeBinding.homeViewPager.currentItem = 0
                }
            }
        }
    }
}
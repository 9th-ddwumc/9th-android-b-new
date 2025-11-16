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
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import ddwu.com.mobile.flo_week2.activity.MainActivity
import ddwu.com.mobile.flo_week2.adapter.BannerVPAdapter
import ddwu.com.mobile.flo_week2.R
import ddwu.com.mobile.flo_week2.adapter.AlbumAdapter
import ddwu.com.mobile.flo_week2.data.Entity.Album
import ddwu.com.mobile.flo_week2.databinding.FragmentHomeBinding
class HomeFragment : Fragment() {
    private val handler = Handler(Looper.getMainLooper())
    lateinit var homeBinding: FragmentHomeBinding
    lateinit var bannerAdapter: BannerVPAdapter

    // Firebase
    private lateinit var uid: String
    private lateinit var database: FirebaseDatabase
    private var slideRunnable: Runnable? = null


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
        database = FirebaseDatabase.getInstance()
        val albumsRef = database.getReference("albums")

        albumsRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if(!isAdded)
                    return
                android.util.Log.d("HomeFragment_Debug", "onDataChange 호출됨! DB 스냅샷 존재 여부: ${snapshot.exists()}")
                android.util.Log.d("HomeFragment_Debug", "가져온 자식 노드 개수: ${snapshot.childrenCount} 개")

                val albums = ArrayList<Album>()
                for(albumSnapshot in snapshot.children){
                    albumSnapshot.getValue(Album::class.java)?.let { album ->
                        album.key = albumSnapshot.key
                        albums.add(album)
                    }
                }

                android.util.Log.d("HomeFragment_Debug", "ArrayList에 담긴 앨범 개수: ${albums.size} 개")

                val adapter = AlbumAdapter(albums)
                val layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
                homeBinding.homeRecyclerView.layoutManager = layoutManager
                homeBinding.homeRecyclerView.adapter = adapter

                android.util.Log.d("HomeFragment_Debug", "Adapter에 설정된 아이템 개수: ${adapter.itemCount} 개")


                adapter.setOnItemClickListener(object : AlbumAdapter.OnItemClickListener {
                    override fun onItemClick(album: Album) {
                        val bundle = Bundle().apply{
                            putString("album_key", album.key)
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
                    override fun onPlayButtonClick(album: Album) {
                        (requireActivity() as MainActivity).onPlayButtonClicked(album)
                    }
                })
            }

            override fun onCancelled(error: DatabaseError) {
                android.util.Log.e("HomeFragment", "Firebase DB 로딩 실패: ${error.message}")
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

    override fun onPause() {
        super.onPause()
        stopAutoSlide()
    }

    override fun onResume() {
        super.onResume()
        startAutoSlide(bannerAdapter) // 타이머 재시작
    }

    override fun onDestroyView() {
        stopAutoSlide()
        super.onDestroyView()
    }

    private fun startAutoSlide(adapter: BannerVPAdapter) {
        stopAutoSlide()
        slideRunnable = object : Runnable {
            override fun run() {
                val nextItem = (homeBinding.homeViewPager.currentItem + 1) % bannerAdapter.itemCount
                homeBinding.homeViewPager.currentItem = nextItem
                handler.postDelayed(this, 3000) // 3초마다 반복
            }
        }
        handler.postDelayed(slideRunnable!!, 3000)
    }

    private fun stopAutoSlide() {
        slideRunnable?.let { handler.removeCallbacks(it)
        }
    }
}

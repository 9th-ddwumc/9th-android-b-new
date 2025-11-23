package com.example.androidA

import android.os.Bundle
import android.os.Looper
import android.os.Handler
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.androidA.databinding.FragmentHomeBinding
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.viewpager2.widget.ViewPager2
import com.google.gson.Gson
import kotlinx.coroutines.*


class HomeFragment : Fragment() {
    lateinit var binding: FragmentHomeBinding

    private var albumDatas = ArrayList<Album>()
    private lateinit var songDB: SongDatabase

    private val slideHandler = Handler(Looper.getMainLooper())
    private var slideRunnable: Runnable? = null   // <-- 여기서 Fragment 레벨로 선언
    private val slideInterval = 3000L

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentHomeBinding.inflate(inflater, container, false)

        return binding.root  // 최상위 뷰를 반환
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        songDB = SongDatabase.getInstance(requireContext())!!
        albumDatas.addAll(songDB.albumDao().getAlbums())

        val albumRVAdapter = AlbumRVAdapter(albumDatas)
        binding.homeTodayMusicAlbumRv.adapter = albumRVAdapter
        binding.homeTodayMusicAlbumRv.layoutManager = LinearLayoutManager(context,
            LinearLayoutManager.HORIZONTAL, false)

        albumRVAdapter.setMyItemClickListener(object: AlbumRVAdapter.MyItemClickListener{
            override fun onItemClick(album: Album) {
                changeAlbumFragment(album)
            }

            override fun onRemoveAlbum(position: Int) {
                albumRVAdapter.removeItem(position)
            }

        })

        val bannerAdapter = BannerVPAdapter(this)
        bannerAdapter.addFragment(BannerFragment.newInstance("달밤의 감성 산책", "총 10곡 2025.03.30", R.drawable.img_album_1,
            "Lady", "Kenshi Yonezu", R.drawable.img_album_2, "Spinning Globe", "Kenshi Yonezu"))
        bannerAdapter.addFragment(BannerFragment.newInstance("오늘의 추천 노래", "총 17곡 2025.03.01", R.drawable.img_album_exp,
            "Butter", "방탄소년단 (BTS)", R.drawable.img_album_exp2, "Lilac", "아이유 (IU)"))
        bannerAdapter.addFragment(BannerFragment.newInstance("가을의 인기 노래", "총 15곡 2025.11.02", R.drawable.img_album_exp4,
            "Boy with Luv", "방탄소년단 (BTS)", R.drawable.img_album_exp6, "Weekend", "태연 (Tae Yeon)"))
        binding.homePannelBackgroundTv.adapter = bannerAdapter
        binding.homePannelBackgroundTv.orientation = ViewPager2.ORIENTATION_HORIZONTAL
        binding.bannerIndicator.setViewPager(binding.homePannelBackgroundTv)

        // 자동 슬라이드 Runnable
        slideRunnable = object : Runnable {
            var page = 0
            override fun run() {
                page = (binding.homePannelBackgroundTv.currentItem + 1) % bannerAdapter.itemCount
                binding.homePannelBackgroundTv.setCurrentItem(page, true)
                slideHandler.postDelayed(this, slideInterval)
            }
        }

        // 시작
        slideHandler.postDelayed(slideRunnable!!, slideInterval)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        slideHandler.removeCallbacks(slideRunnable!!)
    }

    private fun changeAlbumFragment(album: Album) {
        val album_info = Bundle().apply {
            val gson = Gson()
            val albumJson = gson.toJson(album)
            putString("album", albumJson) // "album"이 키, albumJson이 값.
        }

        findNavController().navigate(
            R.id.action_homeFragment_to_albumFragment,
            album_info
        )
        /*
        parentFragmentManager.beginTransaction()
        .replace(R.id.main_fragmentContainer, album_info)
        .addToBackStack(null)
        .commit()
        */
    }

}
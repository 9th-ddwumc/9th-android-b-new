package com.example.androidA

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.androidA.databinding.FragmentBannerBinding

class BannerFragment : Fragment() {
    lateinit var binding : FragmentBannerBinding

    private var title: String? = null
    private var info: String? = null
    private var album1_img: Int = 0
    private var album1_title: String? = null
    private var album1_singer: String? = null
    private var album2_img: Int = 0
    private var album2_title: String? = null
    private var album2_singer: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            title = it.getString("title")
            info = it.getString("info")
            album1_img = it.getInt("album1_img")
            album1_title = it.getString("album1_title")
            album1_singer = it.getString("album1_singer")
            album2_img = it.getInt("album2_img")
            album2_title = it.getString("album2_title")
            album2_singer = it.getString("album2_singer")
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentBannerBinding.inflate(inflater, container, false)

        binding.homePannelTitleTv.text = title
        binding.homePannelAlbumInfoTv.text = info
        binding.homePannelAlbumImg1Iv.setImageResource(album1_img)
        binding.homePannelAlbum1TitleTv.text = album1_title
        binding.homePannelAlbum1SingerTv.text = album1_singer
        binding.homePannelAlbumImg2Iv.setImageResource(album2_img)
        binding.homePannelAlbum2TitleTv.text = album2_title
        binding.homePannelAlbum2SingerTv.text = album2_singer

        return binding.root
    }

    companion object {
        fun newInstance(
            title: String, info: String,
            album1_img: Int, album1_title: String, album1_singer: String,
            album2_img: Int, album2_title: String, album2_singer: String
        ) = BannerFragment().apply {
            arguments = Bundle().apply {
                putString("title", title)
                putString("info", info)
                putInt("album1_img", album1_img)
                putString("album1_title", album1_title)
                putString("album1_singer", album1_singer)
                putInt("album2_img", album2_img)
                putString("album2_title", album2_title)
                putString("album2_singer", album2_singer)
            }
        }
    }
}
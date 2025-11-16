package ddwu.com.mobile.flo_week2.fragment

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import ddwu.com.mobile.flo_week2.R
import ddwu.com.mobile.flo_week2.adapter.AlbumVPAdapter
import ddwu.com.mobile.flo_week2.data.Entity.Album
import ddwu.com.mobile.flo_week2.databinding.FragmentAlbumBinding
class AlbumFragment : Fragment() {
    private val information = arrayListOf("수록곡", "상세정보", "영상")
    lateinit var albumBinding: FragmentAlbumBinding
    lateinit var database: FirebaseDatabase
    private var isLiked = false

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
        albumBinding = FragmentAlbumBinding.inflate(inflater, container, false)

        albumBinding.btnAlbumQuit.setOnClickListener {
            requireActivity().supportFragmentManager.popBackStack()
        }

        // Firebase
        database = FirebaseDatabase.getInstance()
        val albumKey = arguments?.getString("album_key")
        if (albumKey == null) {
            Log.e("AlbumFragment", "CRITICAL: albumKey가 null입니다. 프래그먼트를 종료합니다.")
            parentFragmentManager.popBackStack()
            return albumBinding.root
        }
        val albumRef = database.getReference("albums").child(albumKey)

        albumRef.get().addOnSuccessListener { dataSnapshot ->
            if (!isAdded) return@addOnSuccessListener

            val album = dataSnapshot.getValue(Album::class.java)
            if (album == null) {
                Log.e("AlbumFragment", "앨범 데이터를 찾을 수 없습니다.")
                parentFragmentManager.popBackStack()
                return@addOnSuccessListener
            }
            album.key = dataSnapshot.key

            albumBinding.albumTitleTv.text = album.title
            albumBinding.albumSingerTv.text = album.singer
            albumBinding.coverImgIv.setImageResource(
                resources.getIdentifier(
                    album.coverImg,
                    "drawable",
                    requireContext().packageName
                )
            )

            val albumAdapter = AlbumVPAdapter(this, album)
            albumBinding.albumVp.adapter = albumAdapter
            TabLayoutMediator(albumBinding.albumContentTb, albumBinding.albumVp) { tab, position ->
                tab.text = information[position]
            }.attach()

            // 좋아요 버튼 설정
            val currentUser = FirebaseAuth.getInstance().currentUser
            if (currentUser != null) {
                val userLikedAlbumRef =
                    database.getReference("users").child(currentUser.uid).child("albums")
                        .child(albumKey)
                userLikedAlbumRef.get().addOnSuccessListener { userAlbumSnapshot ->
                    if (isAdded) {
                        isLiked = userAlbumSnapshot.exists()
                        if (isLiked) {
                            albumBinding.btnAlbumLike.setImageResource(R.drawable.ic_my_like_on)
                        } else {
                            albumBinding.btnAlbumLike.setImageResource(R.drawable.ic_my_like_off)
                        }
                    }
                }
            } else {
                // 로그아웃 상태일 때
                isLiked = false
                albumBinding.btnAlbumLike.setImageResource(R.drawable.ic_my_like_off)
            }

            albumBinding.btnAlbumLike.setOnClickListener {
                if (currentUser == null) {
                    Toast.makeText(requireContext(), "로그인이 필요한 기능입니다.", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                isLiked = !isLiked
                val userAlbumsRef =
                    database.getReference("users").child(currentUser.uid).child("albums")
                if (isLiked) {
                    userAlbumsRef.child(albumKey).setValue(true)
                    albumBinding.btnAlbumLike.setImageResource(R.drawable.ic_my_like_on)
                } else {
                    userAlbumsRef.child(albumKey).removeValue()
                    albumBinding.btnAlbumLike.setImageResource(R.drawable.ic_my_like_off)
                }
            }

            // AlbumFragment.kt
            albumBinding.albumContentTb.addOnTabSelectedListener(object :
                TabLayout.OnTabSelectedListener {
                override fun onTabSelected(tab: TabLayout.Tab?) {
                    tab?.let {
                        Log.d("AlbumFragment", "탭 선택됨 - 위치: ${it.position}, 제목: ${it.text}")
                    }
                }

                override fun onTabUnselected(tab: TabLayout.Tab?) {
                    Log.d("AlbumFragment", "탭 선택 해제됨: ${tab?.text}")
                }

                override fun onTabReselected(tab: TabLayout.Tab?) {
                    Log.d("AlbumFragment", "탭 다시 선택됨: ${tab?.text}")
                }
            })
        }
        return albumBinding.root
    }


        companion object {
            /**
             * Use this factory method to create a new instance of
             * this fragment using the provided parameters.
             *
             * @param param1 Parameter 1.
             * @param param2 Parameter 2.
             * @return A new instance of fragment AlbumFragment.
             */
            // TODO: Rename and change types and number of parameters
            @JvmStatic
            fun newInstance(param1: String, param2: String) =
                AlbumFragment().apply {
                    arguments = Bundle().apply {
                    }
                }
        }
    }


package com.example.androidA

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.androidA.databinding.FragmentSongBinding
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.*

class SongFragment : Fragment() {
    lateinit var binding: FragmentSongBinding

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentSongBinding.inflate(inflater,container,false)

        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val uid = "asdfqwer1234"

        val newSong = Song(
            title = "Pop Song",
            singer = "Kenshi Yonezu",
            rank = 1,
            coverImg = R.drawable.img_main_album,
            albumIdx = 1
        )

        val newSong2 = Song(
            title = "Butter",
            singer = "방탄소년단 (BTS)",
            rank = 2,
            coverImg = R.drawable.img_album_exp,
            albumIdx = 2
        )

        val newSong3 = Song(
            title = "Lilac",
            singer = "아이유 (IU)",
            rank = 3,
            coverImg = R.drawable.img_album_exp2,
            albumIdx = 3
        )

        val newSong4 = Song(
            title = "Next Level",
            singer = "에스파 (AESPA)",
            rank = 4,
            coverImg = R.drawable.img_album_exp3,
            albumIdx = 4
        )

        val newSong5 = Song(
            title = "Boy with Luv",
            singer = "방탄소년단 (BTS)",
            rank = 5,
            coverImg = R.drawable.img_album_exp4,
            albumIdx = 5
        )

        val newSong6 = Song(
            title = "BBoom BBoom",
            singer = "모모랜드 (MOMOLAND)",
            rank = 6,
            coverImg = R.drawable.img_album_exp5,
            albumIdx = 6
        )

        val newSong7 = Song(
            title = "Weekend",
            singer = "태연 (Tae Yeon)",
            rank = 7,
            coverImg = R.drawable.img_album_exp6,
            albumIdx = 7
        )

        //songs에 접근하는 Reference
        val songRef = FirebaseDatabase.getInstance().getReference("songs")
        // "songs/asdfqwer1234/1"에 newSong 추가
        songRef.child(uid).child("1").setValue(newSong)
        songRef.child(uid).child("2").setValue(newSong2)
        songRef.child(uid).child("3").setValue(newSong3)
        songRef.child(uid).child("4").setValue(newSong4)
        songRef.child(uid).child("5").setValue(newSong5)
        songRef.child(uid).child("6").setValue(newSong6)
        songRef.child(uid).child("7").setValue(newSong7)

        val userSongsRef = FirebaseDatabase.getInstance().getReference("songs").child(uid)
        userSongsRef.get().addOnSuccessListener { dataSnapshot ->
            val songList = arrayListOf<Song>()

            val songRVAdapter = SongRVAdapter(songList)
            binding.songRv.adapter = songRVAdapter
            binding.songRv.layoutManager = LinearLayoutManager(context,
                LinearLayoutManager.VERTICAL, false)

            songRVAdapter.setMyItemClickListener(object: SongRVAdapter.MyItemClickListener {
                override fun onRemoveSong(position: Int) {
                    songRVAdapter.removeItem(position)
                }
            })

            //dataSnapshot.children을 통해 "1", "2"와 같은 자식 노드들을 순회
            for (childSnapshot in dataSnapshot.children) {
                //값을 Song 클래스로 매핑
                val song = childSnapshot.getValue(Song::class.java)
                if (song != null) {
                    songList.add(song)
                }
            }
        }

//        //DB 인스턴스 가져오기
//        val db = SongDatabase.getInstance(requireContext())
//        if (db != null) {
//            val songDao = db.songDao()
//            val albumDao = db.albumDao()
//
//            //코루틴을 사용하여 백그라운드에서 DB 작업 수행
//            CoroutineScope(Dispatchers.IO).launch {
//
//                songDao.insertAll(listOf(
//                    Song("Pop Song", "Kenshi Yonezu", 1, R.drawable.img_main_album, albumIdx = 1),
//                    Song("Butter", "방탄소년단 (BTS)", 2, R.drawable.img_album_exp, albumIdx = 2),
//                    Song("Lilac", "아이유 (IU)", 3, R.drawable.img_album_exp2, albumIdx = 3),
//                    Song("Next Level", "에스파 (AESPA)", 4, R.drawable.img_album_exp3, albumIdx = 4),
//                    Song("Boy with Luv", "방탄소년단 (BTS)", 5, R.drawable.img_album_exp4, albumIdx = 5),
//                    Song("BBoom BBoom", "모모랜드 (MOMOLAND)", 6, R.drawable.img_album_exp5, albumIdx = 6),
//                    Song("Weekend", "태연 (Tae Yeon)", 7, R.drawable.img_album_exp6, albumIdx = 7)
//                ))
//
//                val songList = songDao.getSongs()
//
//                withContext(Dispatchers.Main) {
//                    val songDatas = ArrayList(songList)
//                    val songRVAdapter = SongRVAdapter(songDatas)
//                    binding.songRv.adapter = songRVAdapter
//                    binding.songRv.layoutManager = LinearLayoutManager(context,
//                        LinearLayoutManager.VERTICAL, false)
//
//                    songRVAdapter.setMyItemClickListener(object: SongRVAdapter.MyItemClickListener {
//                        override fun onRemoveSong(position: Int) {
//                            songRVAdapter.removeItem(position)
//                        }
//                    })
//                }
//            }
//        }

        binding.songMixoffTg.setOnClickListener {
            setPlayerStatus(false)
        }
        binding.songMixonTg.setOnClickListener {
            setPlayerStatus(true)
        }
    }

    fun setPlayerStatus(isPlaying : Boolean) {
        if(isPlaying) {
            binding.songMixoffTg.visibility = View.VISIBLE
            binding.songMixonTg.visibility = View.GONE
        }
        else {
            binding.songMixoffTg.visibility = View.GONE
            binding.songMixonTg.visibility = View.VISIBLE
        }
    }
}
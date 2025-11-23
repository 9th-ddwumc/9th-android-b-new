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

        //DB 인스턴스 가져오기
        val db = SongDatabase.getInstance(requireContext())
        if (db != null) {
            val songDao = db.songDao()
            val albumDao = db.albumDao()

            //코루틴을 사용하여 백그라운드에서 DB 작업 수행
            CoroutineScope(Dispatchers.IO).launch {

                val songList = songDao.getSongs()

                withContext(Dispatchers.Main) {
                    val songDatas = ArrayList(songList)
                    val songRVAdapter = SongRVAdapter(songDatas)
                    binding.songRv.adapter = songRVAdapter
                    binding.songRv.layoutManager = LinearLayoutManager(context,
                        LinearLayoutManager.VERTICAL, false)

                    songRVAdapter.setMyItemClickListener(object: SongRVAdapter.MyItemClickListener {
                        override fun onRemoveSong(position: Int) {
                            songRVAdapter.removeItem(position)
                        }
                    })
                }
            }
        }

//    val uid = "asdfqwer1234"
//
//        CoroutineScope(Dispatchers.IO).launch {
//            val userSongsRef = FirebaseDatabase.getInstance().getReference("songs").child(uid)
//            val songList = arrayListOf<Song>()
//
//            userSongsRef.get().addOnSuccessListener { dataSnapshot ->
//                //dataSnapshot.children을 통해 "1", "2"와 같은 자식 노드들을 순회
//                for (childSnapshot in dataSnapshot.children) {
//                    //값을 Song 클래스로 매핑
//                    val song = childSnapshot.getValue(Song::class.java)
//                    if (song != null) {
//                        songList.add(song)
//                    }
//                }
//            }
//
//            withContext(Dispatchers.Main) {
//                val songRVAdapter = SongRVAdapter(songList)
//                binding.songRv.adapter = songRVAdapter
//                binding.songRv.layoutManager = LinearLayoutManager(context,
//                    LinearLayoutManager.VERTICAL, false)
//
//                songRVAdapter.setMyItemClickListener(object: SongRVAdapter.MyItemClickListener {
//                    override fun onRemoveSong(position: Int) {
//                        songRVAdapter.removeItem(position)
//                    }
//                })
//            }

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
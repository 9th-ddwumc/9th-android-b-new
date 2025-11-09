package com.example.androidA

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.androidA.databinding.FragmentSaveSongBinding
import kotlinx.coroutines.*

class SaveSongFragment : Fragment() {
    lateinit var binding: FragmentSaveSongBinding

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentSaveSongBinding.inflate(inflater,container,false)

        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val db = SongDatabase.getInstance(requireContext())
        if (db != null) {
            val songDao = db.songDao()
            val albumDao = db.albumDao()

            CoroutineScope(Dispatchers.IO).launch {

                val saveSongList = songDao.getLikedSongs(true)

                withContext(Dispatchers.Main) {
                    val saveSongDatas = ArrayList(saveSongList)
                    val saveSongRVAdapter = SaveSongRVAdapter(saveSongDatas)
                    binding.saveSongRv.adapter = saveSongRVAdapter
                    binding.saveSongRv.layoutManager = LinearLayoutManager(
                        context,
                        LinearLayoutManager.VERTICAL, false
                    )

                    saveSongRVAdapter.setMyItemClickListener(object :
                        SaveSongRVAdapter.MyItemClickListener {
                        override fun onRemoveSaveSong(position: Int) {
                            saveSongRVAdapter.removeSong(position)
                        }
                    })
                }
            }
        }
    }
}
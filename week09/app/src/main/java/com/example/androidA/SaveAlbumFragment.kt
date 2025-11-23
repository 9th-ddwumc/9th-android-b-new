package com.example.androidA

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.androidA.databinding.FragmentSaveAlbumBinding
import kotlinx.coroutines.*

class SaveAlbumFragment : Fragment() {
    lateinit var binding: FragmentSaveAlbumBinding

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentSaveAlbumBinding.inflate(inflater,container,false)

        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val db = SongDatabase.getInstance(requireContext())!!
        val albumDao = db.albumDao()

        CoroutineScope(Dispatchers.IO).launch {

            val saveAlbumList = albumDao.getLikedAlbums(getJwt())

            withContext(Dispatchers.Main) {
                val saveAlbumDatas = ArrayList(saveAlbumList)
                val saveAlbumRVAdapter = SaveAlbumRVAdapter(saveAlbumDatas)
                binding.saveAlbumRv.adapter = saveAlbumRVAdapter
                binding.saveAlbumRv.layoutManager = LinearLayoutManager(context,
                    LinearLayoutManager.VERTICAL, false)

                saveAlbumRVAdapter.setMyItemClickListener(object: SaveAlbumRVAdapter.MyItemClickListener {
                    override fun onRemoveSaveAlbum(albumId: Int, position: Int) {
                        CoroutineScope(Dispatchers.IO).launch {
                            albumDao.disLikeAlbum(getJwt(), albumId)

                            val updatedAlbumList = db.albumDao().getLikedAlbums(getJwt())

                            withContext(Dispatchers.Main) {
                                saveAlbumRVAdapter.addAlbums(ArrayList(updatedAlbumList))
                            }
                        }
                    }
                })
            }
        }
    }

    private fun getJwt() : Int {
        val spf = activity?.getSharedPreferences("auth" , AppCompatActivity.MODE_PRIVATE)
        val jwt = spf!!.getInt("jwt", 0)
        Log.d("MAIN_ACT/GET_JWT", "jwt_token: $jwt")

        return jwt
    }
}
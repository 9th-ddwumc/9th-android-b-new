package dduw.com.mobile.week10_gini.locker

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import dduw.com.mobile.week10_gini.R
import dduw.com.mobile.week10_gini.data.LockerSavedAlbumData
import dduw.com.mobile.week10_gini.databinding.FragmentSaveAlbumBinding
import dduw.com.mobile.week10_gini.roomDB.AlbumDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// TODO: Rename parameter arguments, choose names that match
// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

/**
 * A simple [Fragment] subclass.
 * Use the [SaveAlbumFragment.newInstance] factory method to
 * create an instance of this fragment.
 */
class SaveAlbumFragment : Fragment() {
    // TODO: Rename and change types of parameters
    private var param1: String? = null
    private var param2: String? = null

    private var _binding: FragmentSaveAlbumBinding? = null
    // View Binding에 안전하게 접근하는 속성. null이 아님을 보장 (onViewCreated와 onDestroyView 사이에서만 유효)
    private val binding get() = _binding!!

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            param1 = it.getString(ARG_PARAM1)
            param2 = it.getString(ARG_PARAM2)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentSaveAlbumBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val recyclerView: RecyclerView = binding.saveSongRecyclerview
        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        val albumDao = AlbumDatabase.getInstance(requireContext()).albumDao()
        val albumAdapter = LockerSavedAlbumRecycleAdapter(mutableListOf()) { position ->

            CoroutineScope(Dispatchers.IO).launch{

                val adapter = (recyclerView.adapter as? LockerSavedAlbumRecycleAdapter)
                val albumToDelete = adapter?.albumList?.getOrNull(position)

                // 1. 삭제할 앨범의 ID를 추출합니다.
                val albumId = albumToDelete?.albumId

                if (albumId != null) {
                    albumDao.updateIsLikeStatusToFalseById(albumId)

                    withContext(Dispatchers.Main) {
                        adapter?.deleteItem(position)

                        Toast.makeText(requireContext(),
                            "${albumToDelete.album}이(가) 보관함에서 삭제되었습니다.",
                            Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }

        recyclerView.adapter = albumAdapter
        CoroutineScope(Dispatchers.IO).launch {
            val likedAlums = withContext(Dispatchers.IO) {
                AlbumDatabase.getInstance(requireContext())
                    .albumDao()
                    .getLikedAlbums()
            }

            val savedAlbumDataList = likedAlums.map { album ->
                val imageResource = album.coverImg ?: R.drawable.img_album_exp2
                LockerSavedAlbumData(
                    albumId = album.id,
                    album = album.title,
                    singer = album.singer ?: "Unknown Artist",
                    albumInfo = "",
                    image = imageResource
                )
            }.toMutableList()

            withContext(Dispatchers.Main) {
                if (isAdded) {
                    albumAdapter.updateData(savedAlbumDataList)
                }
            }
        }
    }


    companion object {
        /**
         * Use this factory method to create a new instance of
         * this fragment using the provided parameters.
         *
         * @param param1 Parameter 1.
         * @param param2 Parameter 2.
         * @return A new instance of fragment SaveAlbumFragment.
         */
        // TODO: Rename and change types and number of parameters
        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            SaveAlbumFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
            }
    }
}
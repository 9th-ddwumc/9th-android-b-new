package ddwu.com.mobile.flo_week2.fragment.locker

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.database
import ddwu.com.mobile.flo_week2.R
import ddwu.com.mobile.flo_week2.adapter.SavedAlbumsAdapter
import ddwu.com.mobile.flo_week2.adapter.SavedSongAdapter
import ddwu.com.mobile.flo_week2.data.Entity.Album
import ddwu.com.mobile.flo_week2.databinding.FragmentSavedAlbumBinding

class SavedAlbumFragment : Fragment() {
    private lateinit var binding: FragmentSavedAlbumBinding
    private lateinit var savedAlbumsAdapter: SavedAlbumsAdapter
    private val likedAlbums = ArrayList<Album>()

    private var uid: String? = null
    private var userLikedAlbumsRef: DatabaseReference? = null
    private lateinit var likedKeysListener: ValueEventListener



    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentSavedAlbumBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        savedAlbumsAdapter = SavedAlbumsAdapter(likedAlbums) // 어댑터 이름 확인!
        binding.savedAlbumRecyclerView.adapter = savedAlbumsAdapter
        binding.savedAlbumRecyclerView.layoutManager = LinearLayoutManager(requireContext())

        uid = FirebaseAuth.getInstance().currentUser?.uid

        if (uid == null) {
            Log.w("SavedAlbumFragment", "사용자가 로그인하지 않았습니다.")
            return
        }

        userLikedAlbumsRef = Firebase.database.getReference("users").child(uid!!).child("albums")
        likedKeysListener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val likedAlbumKeys = snapshot.children.mapNotNull { it.key }
                Log.d("SavedAlbumFragment", "가져온 키 목록: $likedAlbumKeys") // 로그로 확인
                fetchAlbumDetails(likedAlbumKeys)
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e("SavedAlbumFragment", "키 목록 로드 실패", error.toException())
            }
        }
        userLikedAlbumsRef?.addValueEventListener(likedKeysListener)
    }

    private fun fetchAlbumDetails(keys: List<String>) {
        val albumsRef = Firebase.database.getReference("albums")
        likedAlbums.clear()

        if (keys.isEmpty()) {
            savedAlbumsAdapter.notifyDataSetChanged()
            Log.d("SavedAlbumFragment", "'좋아요'한 앨범이 없습니다.")
            return
        }

        keys.forEach { key ->
            albumsRef.child(key).get().addOnSuccessListener { albumSnapshot ->
                if (!isAdded) return@addOnSuccessListener

                val album = albumSnapshot.getValue(Album::class.java)
                album?.let {
                    it.key = albumSnapshot.key
                    if (!likedAlbums.any { a -> a.key == it.key }) {
                        likedAlbums.add(it)
                    }
                }
                savedAlbumsAdapter.notifyDataSetChanged()
            }.addOnFailureListener {
                Log.e("SavedAlbumFragment", "앨범 상세 정보($key) 로드 실패", it)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        if (this::likedKeysListener.isInitialized) {
            userLikedAlbumsRef?.removeEventListener(likedKeysListener)
        }
    }

    companion object {
        /**
         * Use this factory method to create a new instance of
         * this fragment using the provided parameters.
         *
         * @param param1 Parameter 1.
         * @param param2 Parameter 2.
         * @return A new instance of fragment SavedAlbumFragment.
         */
        // TODO: Rename and change types and number of parameters
        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            SavedAlbumFragment().apply {
                arguments = Bundle().apply {
                }
            }
    }
}
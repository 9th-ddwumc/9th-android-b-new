package ddwu.com.mobile.flo_week2.fragment.locker

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import ddwu.com.mobile.flo_week2.adapter.SavedSongAdapter
import ddwu.com.mobile.flo_week2.data.Entity.Song
import ddwu.com.mobile.flo_week2.databinding.FragmentSavedSongBinding

class SavedSongFragment : Fragment() {
    lateinit var binding : FragmentSavedSongBinding
    //private lateinit var songDatabase: SongDatabase
    private lateinit var savedSongAdapter: SavedSongAdapter

    //Firebase
    private lateinit var database: FirebaseDatabase
    private lateinit var userRef: DatabaseReference
    private lateinit var songListRef: DatabaseReference
    private lateinit var likedSongsRef: DatabaseReference

    private lateinit var uid: String
    private var savedSongsListener: com.google.firebase.database.ValueEventListener? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentSavedSongBinding.inflate(inflater, container, false)

        //songDatabase = SongDatabase.getDatabase(requireContext())

        database = FirebaseDatabase.getInstance()
        uid = FirebaseAuth.getInstance().currentUser?.uid ?: return null
        userRef = database.getReference("users").child(uid)
        songListRef = database.getReference("users").child(uid).child("songList")
        likedSongsRef = userRef.child("likedSongs")

        savedSongAdapter = SavedSongAdapter(ArrayList())
        binding.savedSongRecyclerView.adapter = savedSongAdapter
        binding.savedSongRecyclerView.layoutManager = LinearLayoutManager(context)

        val query = songListRef.orderByChild("like").equalTo(true)

        savedSongsListener = object : com.google.firebase.database.ValueEventListener {
            override fun onDataChange(dataSnapshot: com.google.firebase.database.DataSnapshot) {
                val likedSongsIds = dataSnapshot.children.map{ it.key!! }
                val likedSongs = ArrayList<Song>()

                songListRef.get().addOnSuccessListener { snapshot ->
                    for(songChild in snapshot.children){
                        val song = songChild.getValue(Song::class.java)
                        if(song != null && likedSongsIds.contains(song.id.toString())){
                            likedSongs.add(song)
                        }
                    }
                    savedSongAdapter.updateSongs(likedSongs)
                }
            }

            override fun onCancelled(databaseError: com.google.firebase.database.DatabaseError) {
                Toast.makeText(context, "데이터를 불러오는 데 실패했습니다.", Toast.LENGTH_SHORT).show()
            }
        }
        likedSongsRef.addValueEventListener(savedSongsListener!!)

        query.addValueEventListener(savedSongsListener!!)

        return binding.root
    }
    override fun onStart() {
        super.onStart()
        //initSavedSongRecyclerView()
    }



    /*
private fun initSavedSongRecyclerView() {
    CoroutineScope(Dispatchers.IO).launch {
        val likedSongs = songDatabase.songDao().getLikedSongs(true)
        withContext(Dispatchers.Main) {
            savedSongAdapter.updateSongs(likedSongs as ArrayList<Song>)
        }
    }


}

     */


    companion object {
        /**
         * Use this factory method to create a new instance of
         * this fragment using the provided parameters.
         *
         * @param param1 Parameter 1.
         * @param param2 Parameter 2.
         * @return A new instance of fragment SavedSongFragment.
         */
        // TODO: Rename and change types and number of parameters
        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            SavedSongFragment().apply {
                arguments = Bundle().apply {
                }
            }
    }
}
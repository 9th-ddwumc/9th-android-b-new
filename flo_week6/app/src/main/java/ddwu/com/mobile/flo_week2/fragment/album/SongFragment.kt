package ddwu.com.mobile.flo_week2.fragment.album

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.Firebase
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.database
import ddwu.com.mobile.flo_week2.R
import ddwu.com.mobile.flo_week2.adapter.TrackAdapter
import ddwu.com.mobile.flo_week2.data.TrackDao
import ddwu.com.mobile.flo_week2.data.TrackDto
import ddwu.com.mobile.flo_week2.databinding.FragmentSongBinding
class SongFragment : Fragment() {
    lateinit var binding: FragmentSongBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentSongBinding.inflate(inflater, container, false)

        val albumKey = arguments?.getString("album_key")

        if(albumKey == null){
            Log.e("SongFragment", "albumKey가 null입니다.")
            return binding.root
        }

        // Track RecyclerView 설정
        val songsRef = Firebase.database.getReference("albums").child(albumKey).child("tracks")

        songsRef.addValueEventListener(object: ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val tracks = ArrayList<TrackDto>()
                for (songSnapshot in snapshot.children) {
                    songSnapshot.getValue(TrackDto::class.java)?.let {
                        tracks.add(it)
                    }
                }

                if(isAdded){
                    val adapter = TrackAdapter(tracks)
                    val layoutManager = LinearLayoutManager(context, LinearLayoutManager.VERTICAL, false)

                    binding.trackRecyclerView.layoutManager = layoutManager
                    binding.trackRecyclerView.adapter = adapter
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Log.w("SongFragment", "loadSongs:onCancelled", error.toException())
            }
        })

        binding.songMixoffTg.setOnClickListener {
            setMixStatus(true)
        }

        binding.songMixonTg.setOnClickListener {
            setMixStatus(false)
        }
        return binding.root
    }

    fun setMixStatus(isMix: Boolean) {
        if(isMix) {
            binding.songMixonTg.visibility = View.VISIBLE
            binding.songMixoffTg.visibility = View.GONE
        }
        else {
            binding.songMixonTg.visibility = View.GONE
            binding.songMixoffTg.visibility = View.VISIBLE
        }
    }

    companion object {
        /**
         * Use this factory method to create a new instance of
         * this fragment using the provided parameters.
         *
         * @param param1 Parameter 1.
         * @param param2 Parameter 2.
         * @return A new instance of fragment SongFragment.
         */
        // TODO: Rename and change types and number of parameters
        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            SongFragment().apply {
                arguments = Bundle().apply {
                }
            }
    }
}
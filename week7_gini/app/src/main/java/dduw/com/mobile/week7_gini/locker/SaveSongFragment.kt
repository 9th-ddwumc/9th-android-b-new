package dduw.com.mobile.week7_gini.locker

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import dduw.com.mobile.week7_gini.R
import dduw.com.mobile.week7_gini.data.LockerSavedSongData
import dduw.com.mobile.week7_gini.roomDB.Song

// TODO: Rename parameter arguments, choose names that match
// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

/**
 * A simple [Fragment] subclass.
 * Use the [SaveSongFragment.newInstance] factory method to
 * create an instance of this fragment.
 */
class SaveSongFragment : Fragment() {
    // TODO: Rename and change types of parameters
    private var param1: String? = null
    private var param2: String? = null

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
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_save_song, container, false)
    }

    companion object {
        /**
         * Use this factory method to create a new instance of
         * this fragment using the provided parameters.
         *
         * @param param1 Parameter 1.
         * @param param2 Parameter 2.
         * @return A new instance of fragment SaveSongFragment.
         */
        // TODO: Rename and change types and number of parameters
        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            SaveSongFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
            }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val recyclerView: RecyclerView = view.findViewById(R.id.save_song_recyclerview)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        val albumAdapter = LockerSavedSongRecycleAdapter(mutableListOf()) { position ->
            (recyclerView.adapter as? LockerSavedSongRecycleAdapter)?.deleteItem(position)
        }
        recyclerView.adapter = albumAdapter

        loadLikedSongsFromFirebase(albumAdapter)

     /*   //isLike이 true인 데이터만 받아서 SongList에 데이터 삽입
        CoroutineScope(Dispatchers.IO).launch {
            val likedSongs = withContext(Dispatchers.IO) {
                SongDatabase.getInstance(requireContext())
                    .songDao()
                    .getLikedSongs()  // 이 함수는 아래에 추가해야 해요!
            }

            val savedSongDataList = likedSongs.map { song ->
                val imageResource = song.coverImg ?: R.drawable.img_album_exp2
                LockerSavedSongData(
                    song = song.title,
                    singer = song.singer ?: "Unknown Artist",
                    albumImage = imageResource
                )
            }.toMutableList()
            albumAdapter.updateData(savedSongDataList)
        }*/
    }

    private fun loadLikedSongsFromFirebase(adapter: LockerSavedSongRecycleAdapter) {
        val uid = "Gini20220760"

        // DB 규칙에 따라 isLike 필드에 인덱스가 설정되어 있어야 쿼리 가능
        val songsRef = FirebaseDatabase.getInstance().getReference("songs").child(uid)

        songsRef.orderByChild("isLike").equalTo(true)
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val savedSongDataList = mutableListOf<LockerSavedSongData>()

                    Log.d("FirebaseLoad", "Snapshot received. Children count: ${snapshot.childrenCount}")

                    for (songSnapshot in snapshot.children) {
                        // Song.kt 클래스가 Firebase의 요구사항을 충족해야 함 (기본 생성자, var 필드)
                        val song = songSnapshot.getValue(Song::class.java)

                        if (song != null) {
                            // Null Safety를 강화하여 Crash 방지 및 기본값 설정
                            val title = song.title ?: "제목 없음"
                            val singerName = song.singer ?: "가수 없음"
                            // coverImg는 Int 타입이므로 0 또는 기본 리소스로 대체
                            val imageResource = if (song.coverImg != 0) song.coverImg else R.drawable.img_album_exp2

                            Log.d("FirebaseLoad", "Loaded liked song: $title by $singerName")

                            savedSongDataList.add(
                                LockerSavedSongData(
                                    song = title,
                                    singer = singerName,
                                    albumImage = imageResource
                                )
                            )
                        } else {
                            Log.e("FirebaseLoad", "Failed to parse Song object from snapshot.")
                        }
                    }

                    // 데이터가 로드된 후 메인 스레드에서 어댑터 업데이트
                    adapter.updateData(savedSongDataList)
                    Log.d("FirebaseLoad", "Adapter updated with ${savedSongDataList.size} items.")
                }

                override fun onCancelled(error: DatabaseError) {
                    // 실제 앱에서는 사용자에게 오류를 알리거나 UI를 업데이트해야 합니다.
                    Log.e("FirebaseLoad", "Database Error: ${error.message}")
                }
            })
    }
}
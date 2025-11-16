package ddwu.com.mobile.flo_week2.activity

import android.content.Intent
import android.media.MediaPlayer
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.playintegrity.PlayIntegrityAppCheckProviderFactory
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import ddwu.com.mobile.flo_week2.R
import ddwu.com.mobile.flo_week2.data.Entity.Album
import ddwu.com.mobile.flo_week2.data.Entity.Song
import ddwu.com.mobile.flo_week2.data.TrackDto
import ddwu.com.mobile.flo_week2.databinding.ActivityMainBinding
import ddwu.com.mobile.flo_week2.fragment.HomeFragment
import ddwu.com.mobile.flo_week2.fragment.LockerFragment
import ddwu.com.mobile.flo_week2.fragment.LookFragment

class MainActivity : AppCompatActivity() {
    lateinit var binding: ActivityMainBinding
    private var songs: ArrayList<Song> = ArrayList()
    private lateinit var timer: Timer
    private var nowPos = 0;

    // Firebase
    private lateinit var uid: String
    private lateinit var database: FirebaseDatabase
    private lateinit var nowPlayingRef: DatabaseReference
    private lateinit var nowPlayingListener: ValueEventListener
    private lateinit var userRef: DatabaseReference
    private lateinit var songsRef: DatabaseReference
    private var isLogin = false


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        database = FirebaseDatabase.getInstance()
        inputDummyAlbums()

        val currentUser = FirebaseAuth.getInstance().currentUser
        isLogin = currentUser != null
        if (isLogin) {
            uid = currentUser!!.uid
            userRef = database.getReference("users").child(uid)
            songsRef = userRef.child("songList")
            nowPlayingRef = userRef.child("nowPlaying")

            initializeUserNode(uid) {
                loadAllSongs {
                    initClickListener()
                }
            }
        } else {
            songs = arrayListOf(
                Song(0, "Lilac", "아이유", 0, 214, false, "music_lilac", "img_album_exp2", false, 0),
                Song(1, "Butter", "방탄소년단", 0, 164, false, "music_butter", "img_album_exp", false, 1)
            )
            initClickListener()
        }


        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // 네비게이션
        binding.mainBnv.setOnItemSelectedListener { item ->
            when (item.itemId){

                //매인 화면
                R.id.homeFragment -> {
                    supportFragmentManager.beginTransaction()
                        .replace(R.id.main_fragmentContainer, HomeFragment())
                        .commit()
                    true
                }

                //둘러보기 화면
                R.id.lookFragment -> {
                    supportFragmentManager.beginTransaction()
                        .replace(R.id.main_fragmentContainer, LookFragment())
                        .commit()
                    true
                }

//                //검색 화면
//                R.id.searchFragment -> {
//                    supportFragmentManager.beginTransaction()
//                        .replace(R.id.main_fragmentContainer, SearchFragment())
//                        .commit()
//                    true
//                }
//
                //보관함 화면
                R.id.lockerFragment -> {
                    supportFragmentManager.beginTransaction()
                        .replace(R.id.main_fragmentContainer, LockerFragment())
                        .commit()
                    true
                }
                else -> false
            }
        }
        // HomeFragment 기본으로 띄우기
        if (savedInstanceState == null) {
            binding.mainBnv.selectedItemId = R.id.homeFragment
        }
    }


    private fun initializeUserNode(userId: String, onComplete: () -> Unit) {
        userRef.get().addOnSuccessListener { userSnapshot ->
            if (!userSnapshot.child("songList").exists()) {
                val dummySongs = arrayListOf(
                    Song(0, "Lilac", "아이유", 0, 214, false, "music_lilac", "img_album_exp2", false, 0),
                    Song(1, "Butter", "방탄소년단", 0, 164, false, "music_butter", "img_album_exp", false, 1)
                )
                songsRef.setValue(dummySongs)
                nowPlayingRef.setValue(dummySongs[0])
            }

            if (!userSnapshot.child("albums").exists()) {
                userRef.child("albums").setValue("")
            }

            if (!userSnapshot.child("likedSongs").exists()) {
                userRef.child("likedSongs").setValue("")
            }

        }
    }
    private fun inputDummyAlbums(){
        val publicAlbumsRef = database.getReference("albums")

        publicAlbumsRef.get().addOnSuccessListener { dataSnapshot ->
            if (!dataSnapshot.exists()) {
                Log.d("Firebase", "공용 앨범 데이터 없음. 더미 데이터를 Firebase에 저장합니다.")

                val dummyAlbums = arrayListOf(
                    Album(
                        0, "LILAC", "아이유",  "img_album_exp2",
                        tracks = listOf(
                            TrackDto("01", "LILAC", "아이유"),
                            TrackDto("02", "Lady", "Kenshi Yonezu")
                        )
                    ),
                    Album(
                        1, "Butter", "방탄소년단", "img_album_exp",
                        tracks = listOf(
                            TrackDto("03", "Butter", "BTS"),
                            TrackDto("04", "사랑은 늘 도망가", "아이유")
                        )
                    )
                )

                dummyAlbums.forEach { album ->
                    publicAlbumsRef.push().setValue(album)
                }
            } else {
                Log.d("Firebase", "공용 앨범 데이터가 이미 존재합니다.")
            }
        }
    }
    private fun inputDummySongs() {
        if (!isLogin) return

        userRef.child("songList").get().addOnSuccessListener { songSnapshot ->
            if (!songSnapshot.exists()){
                Log.d("Firebase", "사용자 노래 목록 없음. 더미 데이터를 생성합니다.")
                val dummySongs = arrayListOf(
                    Song(0, "Lilac", "아이유", 0, 214, false, "music_lilac", "img_album_exp2", false, 0),
                    Song(1, "Butter", "방탄소년단", 0, 164, false, "music_butter", "img_album_exp", false, 1)
                )
                val dummyNowPlaying = dummySongs[0]

                userRef.child("songList").setValue(dummySongs)
                userRef.child("nowPlaying").setValue(dummyNowPlaying)
            } else {
                Log.d("Firebase", "사용자 노래 목록이 이미 존재합니다.")
            }
        }
    }

    private fun loadAllSongs(onComplete: () -> Unit) {
        if (!isLogin) {
            onComplete()
            return
        }
        songsRef.get().addOnSuccessListener { dataSnapshot ->
            songs.clear()
            for (child in dataSnapshot.children) {
                child.getValue(Song::class.java)?.let { songs.add(it) }
            }
            Log.d("MainActivity", "전체 노래 목록(${songs.size}곡) 로딩 성공")
            onComplete()
        }.addOnFailureListener {
            Log.e("MainActivity", "전체 노래 목록 로딩 실패", it)
            onComplete()
        }
    }

    private val songActivityLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val data = result.data
            val returnedSongs = data?.getSerializableExtra("songs") as? ArrayList<Song>
            val returnedNowPos = data?.getIntExtra("nowPos", -1)

            if (returnedSongs != null && returnedNowPos != -1) {
                Log.d("MainActivity", "SongActivity로부터 최신 데이터를 받았습니다. 리스트를 업데이트합니다.")
                // MainActivity가 가진 songs 리스트와 nowPos를 최신 데이터로 교체합니다.
                this.songs = returnedSongs
                this.nowPos = returnedNowPos!!
            }
        }
    }

    private fun initClickListener(){
        // 미니플레이어 클릭 -> SongActivity로 이동
        binding.player.setOnClickListener {
            songs[nowPos].second = binding.mainSongProgressSb.progress / 1000

            val intent = Intent(this, SongActivity::class.java)

            intent.putExtra("songs", songs)
            intent.putExtra("nowPos", nowPos)
            songActivityLauncher.launch(intent)
        }

        binding.miniplayerIv.setOnClickListener {
            setPlayerStatus(true)
        }
        binding.pauseIv.setOnClickListener {
            setPlayerStatus(false)
        }
        binding.btnPrevious.setOnClickListener {
            moveSong(-1)
        }
        binding.btnNext.setOnClickListener {
            moveSong(1)
        }
    }

    override fun onResume() {
        super.onResume()
        if (isLogin && ::nowPlayingRef.isInitialized) {
            nowPlayingRef.get().addOnSuccessListener { snapshot ->
                snapshot.getValue(Song::class.java)?.let { nowPlayingSong ->
                    Log.d("onResume", "DB에서 최신 상태 가져오기 성공: ${nowPlayingSong.title}")
                    nowPos = songs.indexOfFirst { it.id == nowPlayingSong.id }.takeIf { it != -1 } ?: 0
                    setPlayer(nowPlayingSong)

                    if (nowPos in songs.indices) {
                        songs[nowPos] = nowPlayingSong
                    }
                }
            }
        } else if (!isLogin) {
            if (songs.isNotEmpty()) {
                setPlayer(songs[nowPos])
            }
        }
    }

    private fun setPlayer(song: Song){
        if (::timer.isInitialized) {
            timer?.interrupt()
        }
        timer = Timer(song)
        timer.start()

        binding.songTitle.text = song.title
        binding.songSinger.text = song.singer
        binding.mainSongProgressSb.max = song.playTime * 1000
        binding.mainSongProgressSb.progress = song.second * 1000


        if (song.isPlaying) {
            binding.miniplayerIv.visibility = View.GONE
            binding.pauseIv.visibility = View.VISIBLE
        } else {
            binding.miniplayerIv.visibility = View.VISIBLE
            binding.pauseIv.visibility = View.GONE
        }
    }

    inner class Timer(private val song: Song) : Thread() {
        private var isPlaying = song.isPlaying
        private var mills: Int = song.second * 1000

        fun setPlaying(status: Boolean) {
            this.isPlaying = status
        }

        override fun run() {
            try {
                while (!isInterrupted) {
                    if (this.isPlaying) {
                        sleep(50)
                        mills += 50

                        runOnUiThread {
                            binding.mainSongProgressSb.progress = mills
                            songs[nowPos].second = mills / 1000
                        }

                        if(isLogin && mills % 1000 < 50) {
                            if (::nowPlayingRef.isInitialized) {
                                nowPlayingRef.child("second").setValue(mills / 1000)
                            }
                        }

                        if (mills >= song.playTime * 1000) {
                            runOnUiThread { setPlayerStatus(false) }
                            break
                        }
                    }
                }
            } catch (e: InterruptedException) {
                Log.d("Main-Timer", "Timer가 중단되었습니다: ${song.title}")
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::timer.isInitialized) {
            timer.interrupt()
        }
    }

    fun setPlayerStatus(isPlaying: Boolean) {
        if (songs.isEmpty() || nowPos !in songs.indices) return
        val currentSecond = binding.mainSongProgressSb.progress / 1000
        songs[nowPos].isPlaying = isPlaying
        songs[nowPos].second = currentSecond

        if (::timer.isInitialized) timer.setPlaying(isPlaying)

        if (!isFinishing && !isDestroyed) {  // <-- 안전하게 UI 업데이트
            binding.miniplayerIv.visibility = if (isPlaying) View.GONE else View.VISIBLE
            binding.pauseIv.visibility = if (isPlaying) View.VISIBLE else View.GONE
        }

        if (isLogin) nowPlayingRef.setValue(songs[nowPos])
    }

    private fun moveSong(direction: Int){
        if (songs.isEmpty()) return

        if (nowPos + direction in 0 until songs.size) {
            nowPos += direction
        } else if (nowPos + direction < 0) {
            nowPos = songs.size - 1
        } else {
            nowPos = 0
        }

        songs[nowPos].isPlaying = true
        songs[nowPos].second = 0

        setPlayer(songs[nowPos])
        if (isLogin) nowPlayingRef.setValue(songs[nowPos])
    }

    // 앨범 play 버튼 클릭 시
    fun onPlayButtonClicked(album: Album) {
        var newPos = songs.indexOfFirst { it.title == album.title && it.singer == album.singer }

        if (newPos != -1) {
            nowPos = newPos
            val newSong = songs[nowPos].copy(isPlaying = true, second = 0)
            nowPlayingRef.setValue(newSong)
        }
    }

    override fun onStart() {
        super.onStart()
        initClickListener()
    }
}







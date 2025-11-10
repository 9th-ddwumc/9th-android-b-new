package ddwu.com.mobile.flo_week2

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.FirebaseApp
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import ddwu.com.mobile.flo_week2.data.Entity.Album
import ddwu.com.mobile.flo_week2.data.Entity.Song
import ddwu.com.mobile.flo_week2.data.database.SongDatabase
import ddwu.com.mobile.flo_week2.databinding.ActivityMainBinding
import ddwu.com.mobile.flo_week2.fragment.HomeFragment
import ddwu.com.mobile.flo_week2.fragment.LockerFragment
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

val SONGACTIVITY_CODE = 100
class MainActivity : AppCompatActivity() {
    lateinit var binding: ActivityMainBinding
    private var songs: ArrayList<Song> = ArrayList()
    //private lateinit var songDatabase: SongDatabase
    lateinit var timer: Timer
    var nowPos = 0;

    // Firebase
    private lateinit var uid: String
    private lateinit var database: FirebaseDatabase
    private lateinit var nowPlayingRef: DatabaseReference
    private lateinit var nowPlayingListener: ValueEventListener
    private lateinit var userRef: DatabaseReference
    private lateinit var songsRef: DatabaseReference


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        FirebaseApp.initializeApp(this)
        enableEdgeToEdge()

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        /*
        songDatabase = SongDatabase.getDatabase(this)!!
        CoroutineScope(Dispatchers.Main).launch {
            val loadedSongs = withContext(Dispatchers.IO) {
                inputDummyAlbumsAndSongs()
                songDatabase.songDao().getAllSongs()
            }
            songs = loadedSongs as ArrayList<Song>

            initClickListener()
            initSong(false)
        }
         */

        uid = "riKIA0JW6tXsLTC05pUgXzpX9NU2"
        database = FirebaseDatabase.getInstance()
        userRef = database.getReference("users").child(uid)
        songsRef = userRef.child("songList")
        nowPlayingRef = userRef.child("nowPlaying")

        inputDummyAlbumsAndSongsToFirebase()
        loadAllSongs()
        //initClickListener()

        // HomeFragment 기본으로 띄우기
        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.main_fragmentContainer, HomeFragment())
                .commit()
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
//                R.id.lookFragment -> {
//                    supportFragmentManager.beginTransaction()
//                        .replace(R.id.main_fragmentContainer, LookFragment())
//                        .commit()
//                    true
//                }
//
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
        /*
        // 미니 플레이어 -> SongActivity
        songsRef.get().addOnSuccessListener { snapshot ->
            val tempSongs = mutableListOf<Song>()
            for (child in snapshot.children) {
                val song = child.getValue(Song::class.java)
                song?.let { tempSongs.add(it) }
            }

            songs = tempSongs as ArrayList<Song>
            nowPos = 0

            binding.player.setOnClickListener {
                if (songs.isNotEmpty()) {
                    userRef.child("nowPlaying").setValue(songs[nowPos])
                    startActivity(Intent(this, SongActivity::class.java))
                } else {
                    Toast.makeText(this, "노래 목록을 불러오는 중입니다.", Toast.LENGTH_SHORT).show()
                }
            }

        }

         */
    }

    private fun inputDummyAlbumsAndSongsToFirebase() {
        database = FirebaseDatabase.getInstance()

        userRef.get().addOnSuccessListener { dataSnapshot ->
            if (!dataSnapshot.exists()) {
                Log.d("Firebase", "기존 데이터 없음. 더미 데이터를 Firebase에 저장합니다.")

                val dummyAlbums = arrayListOf(
                    Album(0, "IU 5th Album 'LILAC'", "아이유", false, "img_album_exp2"),
                    Album(1, "Butter", "방탄소년단", false, "img_album_exp")
                )
                userRef.child("albums").setValue(dummyAlbums)

                val dummySongs = arrayListOf(
                    Song(0, "Lilac", "아이유", 0, 214, false, "music_lilac", "img_album_exp2", false, 0),
                    Song(1, "Butter", "방탄소년단", 0, 164, false, "music_butter", "img_album_exp", false, 1)
                )
                val dummyNowPlaying = dummySongs[0]

                userRef.child("songList").setValue(dummySongs)
                userRef.child("nowPlaying").setValue(dummyNowPlaying)
            } else {
                Log.d("Firebase", "기존 데이터가 존재하여 더미 데이터를 생성하지 않습니다.")
            }
        }
    }

    private fun loadAllSongs() {
        songsRef.get().addOnSuccessListener { dataSnapshot ->
            songs.clear()
            for (child in dataSnapshot.children) {
                child.getValue(Song::class.java)?.let { songs.add(it) }
            }
            Log.d("MainActivity", "전체 노래 목록(${songs.size}곡) 로딩 성공")
        }.addOnFailureListener {
            Log.e("MainActivity", "전체 노래 목록 로딩 실패", it)
        }
    }

    private fun initSong(isPlaying: Boolean = true){
        val preferences = getSharedPreferences("currentSong", MODE_PRIVATE)
        val songId = preferences.getInt("songId", 0)
        nowPos = if (songId == 0) 0 else getPlayingSongPosition(songId)

        songs[nowPos].second = preferences.getInt("second", 0)
        songs[nowPos].isPlaying = isPlaying

        setPlayer(songs[nowPos])
    }

    private fun getPlayingSongPosition(songId: Int): Int{
        for (i in 0 until songs.size) {
            if (songs[i].id == songId)
                return i
        }
        return 0
    }

    private fun initClickListener(){
        // 미니플레이어 클릭 -> SongActivity로 이동
        binding.player.setOnClickListener {
            nowPlayingRef.get().addOnSuccessListener { snapshot ->
                if (snapshot.exists()) {
                    val intent = Intent(this, SongActivity::class.java)
                    startActivity(intent)
                } else {
                    Toast.makeText(this, "재생 정보가 없습니다.", Toast.LENGTH_SHORT).show()
                }
            }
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

    private fun setPlayer(song: Song){
        if(::timer.isInitialized) {
            timer.interrupt()
        }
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
        /*
        val preferences = getSharedPreferences("currentSong", MODE_PRIVATE).edit()
        preferences.putInt("songId", song.id ?: 0)
        preferences.putInt("second", song.second)
        preferences.putBoolean("isPlaying", song.isPlaying)
        preferences.apply()
         */
        timer = Timer(song)
        timer.start()
    }
    inner class Timer(private val song: Song) : Thread() {
        private var isPlaying = song.isPlaying
        private var mills: Int = song.second * 1000

        fun setPlaying(status: Boolean) {
            this.isPlaying = status
        }

        override fun run() {
            try {
                while (true) {
                    if (this.isPlaying) {
                        sleep(50)
                        mills += 50

                        runOnUiThread {
                            binding.mainSongProgressSb.progress = mills
                        }

                        if (mills % 1000 == 0) {
                            nowPlayingRef.child("second").setValue(mills / 1000)
                        }
                    }

                    if (mills >= song.playTime * 1000) {
                        runOnUiThread {
                            setPlayerStatus(false)
                        }
                        break
                    }
                }
            } catch (e: InterruptedException) {
                Log.d("Main-Timer", "Timer가 중단되었습니다: ${song.title}")
            }
        }
    }

    fun setPlayerStatus(isPlaying: Boolean) {
        if (songs.isEmpty() || nowPos < 0 || nowPos >= songs.size) return

        val currentSecond = binding.mainSongProgressSb.progress / 1000
        val currentSong = songs[nowPos].copy(isPlaying = isPlaying, second = currentSecond)

        if (::timer.isInitialized) {
            timer.setPlaying(isPlaying)
        }

        nowPlayingRef.setValue(currentSong)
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

        val nextSong = songs[nowPos].copy(isPlaying = true, second = 0)

        nowPlayingRef.setValue(nextSong)
    }

    // 앨범 play 버튼 클릭 시
    fun onPlayButtonClicked(song: Song) {
        var newPos = songs.indexOfFirst { it.title == song.title && it.singer == song.singer }

        if (newPos != -1) {
            nowPos = newPos
            val newSong = songs[nowPos].copy(isPlaying = true, second = 0)
            nowPlayingRef.setValue(newSong)
        }
        /*
        if (newPos == -1) {
            songs.add(song.copy())
            newPos = songs.size - 1
        }

        nowPos = newPos

        songs[nowPos].second = 0
        songs[nowPos].isPlaying = true

        setPlayer(songs[nowPos])

         */
    }

    /* 더미 데이터 삽입
    private fun inputDummyAlbumsAndSongs(){
        val songDatabase = SongDatabase.getDatabase(this)

        CoroutineScope(Dispatchers.IO).launch {
            val albumDao = songDatabase.albumDao()
            val songDao = songDatabase.songDao()

            val albums = albumDao.getAllAlbums()
            val ids = if (albums.isEmpty()) {
                albumDao.insert(
                    Album(null, "IU 5th Album 'LILAC'", "아이유", false, R.drawable.img_album_exp2),
                    Album(null, "Butter", "방탄소년단", false, R.drawable.img_album_exp)
                )
            } else {
                albums.map { it.id!!.toLong() }.toLongArray()
            }

            if (songDao.getAllSongs().isEmpty()) {
                songDao.insert(
                    Song(null, "Lilac", "아이유", 0, 60, false, "music_lilac", R.drawable.img_album_exp2, false, ids[0].toInt()),
                    Song(null, "Butter", "방탄소년단", 0, 80, false, "music_butter", R.drawable.img_album_exp, false, ids[1].toInt())
                )
            }
        }
    }

     */

    override fun onStart() {
        super.onStart()
        initClickListener()

        /*

        if (::songs.isInitialized) {
            val preferences = getSharedPreferences("currentSong", MODE_PRIVATE)
            val isPlaying = preferences.getBoolean("isPlaying", false) // 기본값은 false

            initSong(isPlaying)
        }

         */
        nowPlayingRef = database.getReference("users").child(uid).child("nowPlaying")

        nowPlayingListener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val nowPlayingSong = snapshot.getValue(Song::class.java)

                if (nowPlayingSong != null) {
                    binding.player.visibility = View.VISIBLE
                    nowPos =
                        songs.indexOfFirst { it.id == nowPlayingSong.id }.takeIf { it != -1 } ?: 0
                    setPlayer(nowPlayingSong)
                } else {
                    binding.player.visibility = View.GONE
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Log.w("MainActivity", "nowPlayingListener:onCancelled", error.toException())
            }
        }
        nowPlayingRef.addValueEventListener(nowPlayingListener)


        // 액티비티로부터 응답 받기
        /*
    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == SONGACTIVITY_CODE && resultCode == RESULT_OK) {
            val returnedSong = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                data?.getSerializableExtra("result_data", Song::class.java)
            } else {
                data?.getSerializableExtra("result_data") as Song?
            }

            if (returnedSong != null) {
                nowPos = getPlayingSongPosition(returnedSong.id ?: 0)
                songs[nowPos].second = returnedSong.second
                songs[nowPos].isPlaying = returnedSong.isPlaying
                setPlayer(songs[nowPos])
            }
        }
    }

     */
    }
}







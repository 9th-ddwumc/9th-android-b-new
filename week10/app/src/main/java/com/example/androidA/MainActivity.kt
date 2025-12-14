package com.example.androidA

import android.content.Intent
import android.os.Bundle
import com.example.androidA.databinding.ActivityMainBinding
import androidx.appcompat.app.AppCompatActivity
import android.widget.*
import android.app.Activity
import android.util.Log
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.add
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.google.gson.Gson
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {
    lateinit var binding: ActivityMainBinding

    private var song: Song = Song()
    private var gson: Gson = Gson()

    private var songs: List<Song> = emptyList()
    private var nowPos = 0

    companion object {
        const val ALBUM_TITLE = "album_title"  // album_title은 Key 값
    }

    private val getResultText = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ){ result ->
        if (result.resultCode == Activity.RESULT_OK){
            val songJson = result.data?.getStringExtra("songData")  // 여기서 Key 값에 value 값을 넣음

            if (songJson != null) {
                song = gson.fromJson(songJson, Song::class.java)
                setMiniPlayer(this.song)
                Toast.makeText(this, "${song.title}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        inputDummySongs()
        inputDummyAlbums()

        val keyHash = com.kakao.sdk.common.util.Utility.getKeyHash(this)
        Log.d("KeyHash", keyHash)

        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.main_fragmentContainer) as NavHostFragment
        val navController = navHostFragment.navController

        // BottomNavigationView를 NavController와 연결
        binding.mainBnv.setupWithNavController(navController)

        binding.mainPlayerCl.setOnClickListener {
            val intent = Intent(this, SongActivity::class.java).apply {
                putExtra("title", song.title)
                putExtra("singer", song.singer)
                putExtra("rank", song.rank)
                putExtra("coverImg", song.coverImg ?: R.drawable.img_main_album)
                putExtra("second", song.second)
                putExtra("playTime", song.playTime)
                putExtra("isPlaying", song.isPlaying)
            }
            getResultText.launch(intent)
        }

        val songDao = SongDatabase.getInstance(this)!!.songDao()
        val sharedPreferences = getSharedPreferences("song", MODE_PRIVATE)
        val savedSongId = sharedPreferences.getInt("songId", 0)

        CoroutineScope(Dispatchers.IO).launch {
            songs = songDao.getSongs()

            val nowPos = songs.indexOfFirst { it.id == savedSongId }

            if (nowPos != -1) {
                // 유효한 노래를 찾았으면 클래스 멤버인 this.song을 업데이트합니다.
                song = songs[nowPos]
            } else {
                // 저장된 ID의 노래를 DB에서 찾지 못한 경우, DB의 첫 번째 노래를 기본값으로 사용합니다.
                if (songs.isNotEmpty()) {
                    song = songs[0]
                }
                // DB가 비어있다면, 클래스 멤버 song은 초기의 기본값(빈 Song 객체)을 그대로 가집니다.
            }

            withContext(Dispatchers.Main) {
                setMiniPlayer(song)
            }
        }

        binding.mainPreviousBtn.setOnClickListener {
            if(nowPos > 0){
                nowPos--
            } else {
                nowPos = 0
            }

            song = songs[nowPos]
            setMiniPlayer(song)
        }

        binding.mainNextBtn.setOnClickListener {
            if(nowPos < songs.size - 1){
                nowPos++
            } else {
                nowPos = 0
            }

            song = songs[nowPos]
            setMiniPlayer(song)
        }

    }

    private fun inputDummyAlbums() {
        CoroutineScope(Dispatchers.IO).launch {
            val songDB = SongDatabase.getInstance(this@MainActivity)!!
            val albumDao = songDB.albumDao()

            albumDao.insertAll(listOf(
                Album("Pop Song", "Kenshi Yonezu", R.drawable.img_main_album, "2021.03.27 | 정규 | 댄스 팝", id = 1),
                Album("Butter", "방탄소년단 (BTS)", R.drawable.img_album_exp, "2021.03.25 | 정규 | 댄스 팝", id = 2),
                Album("Lilac", "아이유 (IU)", R.drawable.img_album_exp2, "2021.04.26 | 정규 | 댄스 팝", id = 3),
                Album("Next Level", "에스파 (AESPA)", R.drawable.img_album_exp3, "2022.05.17 | 정규 | 댄스 팝", id = 4),
                Album("Boy with Luv", "방탄소년단 (BTS)", R.drawable.img_album_exp4, "2023.07.06 | 정규 | 댄스 팝", id = 5),
                Album("BBoom BBoom", "모모랜드 (MOMOLAND)", R.drawable.img_album_exp5, "2025.09.11 | 정규 | 댄스 팝", id = 6),
                Album("Weekend", "태연 (Tae Yeon)", R.drawable.img_album_exp6, "2024.12.31 | 정규 | 댄스 팝", id = 7)
            ))
        }
    }

    private fun inputDummySongs() {
        CoroutineScope(Dispatchers.IO).launch {
            val songDB = SongDatabase.getInstance(this@MainActivity)!!
            val songDao = songDB.songDao()

            songDao.insertAll(listOf(
                Song("Pop Song", "Kenshi Yonezu", 1, R.drawable.img_main_album, albumIdx = 1),
                Song("Butter", "방탄소년단 (BTS)", 2, R.drawable.img_album_exp, albumIdx = 2),
                Song("Lilac", "아이유 (IU)", 3, R.drawable.img_album_exp2, albumIdx = 3),
                Song("Next Level", "에스파 (AESPA)", 4, R.drawable.img_album_exp3, albumIdx = 4),
                Song("Boy with Luv", "방탄소년단 (BTS)", 5, R.drawable.img_album_exp4, albumIdx = 5),
                Song("BBoom BBoom", "모모랜드 (MOMOLAND)", 6, R.drawable.img_album_exp5, albumIdx = 6),
                Song("Weekend", "태연 (Tae Yeon)", 7, R.drawable.img_album_exp6, albumIdx = 7)
            ))
        }
    }

//    private fun setDummyData() {
//        val uid = "asdfqwer1234"
//
//        val newSong = Song(
//            title = "Pop Song",
//            singer = "Kenshi Yonezu",
//            rank = 1,
//            coverImg = R.drawable.img_main_album,
//            albumIdx = 1
//        )
//
//        val newSong2 = Song(
//            title = "Butter",
//            singer = "방탄소년단 (BTS)",
//            rank = 2,
//            coverImg = R.drawable.img_album_exp,
//            albumIdx = 2
//        )
//
//        val newSong3 = Song(
//            title = "Lilac",
//            singer = "아이유 (IU)",
//            rank = 3,
//            coverImg = R.drawable.img_album_exp2,
//            albumIdx = 3
//        )
//
//        val newSong4 = Song(
//            title = "Next Level",
//            singer = "에스파 (AESPA)",
//            rank = 4,
//            coverImg = R.drawable.img_album_exp3,
//            albumIdx = 4
//        )
//
//        val newSong5 = Song(
//            title = "Boy with Luv",
//            singer = "방탄소년단 (BTS)",
//            rank = 5,
//            coverImg = R.drawable.img_album_exp4,
//            albumIdx = 5
//        )
//
//        val newSong6 = Song(
//            title = "BBoom BBoom",
//            singer = "모모랜드 (MOMOLAND)",
//            rank = 6,
//            coverImg = R.drawable.img_album_exp5,
//            albumIdx = 6
//        )
//
//        val newSong7 = Song(
//            title = "Weekend",
//            singer = "태연 (Tae Yeon)",
//            rank = 7,
//            coverImg = R.drawable.img_album_exp6,
//            albumIdx = 7
//        )
//
//        //songs에 접근하는 Reference
//        val songRef = FirebaseDatabase.getInstance().getReference("songs")
//        // "songs/asdfqwer1234/1"에 newSong 추가
//        songRef.child(uid).child("1").setValue(newSong)
//        songRef.child(uid).child("2").setValue(newSong2)
//        songRef.child(uid).child("3").setValue(newSong3)
//        songRef.child(uid).child("4").setValue(newSong4)
//        songRef.child(uid).child("5").setValue(newSong5)
//        songRef.child(uid).child("6").setValue(newSong6)
//        songRef.child(uid).child("7").setValue(newSong7)
//    }

    private fun getJwt(): String? {
        val spf = this.getSharedPreferences("auth2" , AppCompatActivity.MODE_PRIVATE)

        return spf!!.getString("jwt", "")
    }

    override fun onPause() {
        super.onPause()
        val sharedPreferences = getSharedPreferences("song", MODE_PRIVATE)
        val editor = sharedPreferences.edit()
        editor.putInt("songId", song.id)
        editor.apply()
    }

    private fun setMiniPlayer(song : Song){
        binding.text1.text = song.title
        binding.text2.text = song.singer
        if (song.playTime > 0) {
            binding.mainMiniplayerProgressSb.progress = (song.second*100000)/song.playTime
        } else {
            binding.mainMiniplayerProgressSb.progress = 0
        }
    }

    fun updateMiniPlayer(title: String, singer: String, isPlaying: Boolean) {
        binding.text1.text = title
        binding.text2.text = singer

        if (isPlaying) {
            binding.mainMiniplayerBtn.setImageResource(R.drawable.btn_miniplay_pause)
        } else {
            binding.mainMiniplayerBtn.setImageResource(R.drawable.btn_player_play)
        }
    }
}
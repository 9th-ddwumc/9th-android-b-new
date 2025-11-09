package com.example.androidA

import android.content.Intent
import android.os.Bundle
import com.example.androidA.databinding.ActivityMainBinding
import androidx.appcompat.app.AppCompatActivity
import android.widget.*
import android.app.Activity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.google.gson.Gson
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext


class MainActivity : AppCompatActivity() {
    lateinit var binding: ActivityMainBinding

    private var song: Song = Song()
    private var gson: Gson = Gson()

    private lateinit var songs: List<Song>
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

        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.main_fragmentContainer) as NavHostFragment
        val navController = navHostFragment.navController

        // BottomNavigationView를 NavController와 연결
        binding.mainBnv.setupWithNavController(navController)

        // val song = Song(binding.text1.text.toString(), binding.text2.text.toString(),null, null, 0,60,false)

        binding.mainPlayerCl.setOnClickListener {
            val intent = Intent(this, SongActivity::class.java).apply {
                putExtra("title", song.title)
                putExtra("singer", song.singer)
                putExtra("rank", song.rank)
                putExtra("coverImg", song.coverImg ?: R.drawable.img_main_album)
                putExtra("second", song.second)
                putExtra("playTime", song.playTime)
                putExtra("isPlaying", song.isPlaying)
                intent.putExtra("songId", song.id)
            }
            getResultText.launch(intent)
        }

        val songDao = SongDatabase.getInstance(this)!!.songDao()
        val sharedPreferences = getSharedPreferences("song", MODE_PRIVATE)
        val savedSongId = sharedPreferences.getInt("songId", 0)

        CoroutineScope(Dispatchers.IO).launch {
            val songs = songDao.getSongs()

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

    override fun onPause() {
        super.onPause()
        val sharedPreferences = getSharedPreferences("song", MODE_PRIVATE)
        val editor = sharedPreferences.edit()
        editor.putInt("songId", song.id)
        editor.apply()
    }

//    override fun onStart() {
//        super.onStart()
//
//        val songJson = result.data?.getStringExtra("songData")
//        if (songJson != null) {
//            val gson = Gson()
//            song = gson.fromJson(songJson, Song::class.java)
//            setMiniPlayer(song) // UI 갱신
//        }
//    }

    private fun setMiniPlayer(song : Song){
        binding.text1.text = song.title
        binding.text2.text = song.singer
        binding.mainMiniplayerProgressSb.progress = (song.second*100000)/song.playTime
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
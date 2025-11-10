package ddwu.com.mobile.flo_week2

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.SeekBar
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import ddwu.com.mobile.flo_week2.data.Entity.Song
import ddwu.com.mobile.flo_week2.data.dao.SongDao
import ddwu.com.mobile.flo_week2.data.database.SongDatabase
import ddwu.com.mobile.flo_week2.databinding.ActivitySongBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SongActivity : AppCompatActivity() {
    lateinit var binding: ActivitySongBinding
    lateinit var timer: Timer
    //lateinit var songDao: SongDao

    // Firebase
    private lateinit var uid: String
    private lateinit var database: FirebaseDatabase
    private lateinit var nowPlayingRef: DatabaseReference
    private lateinit var userRef: DatabaseReference
    private lateinit var songListRef: DatabaseReference

    // 재생 목록
    var songs = ArrayList<Song>()
    var nowPos = 0 // 현재 재생 중인 곡의 인덱스
    lateinit var song: Song

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivitySongBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // 초기화
        /*
        songDao = SongDatabase.getDatabase(this)!!.songDao()
        val receivedSong = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getSerializableExtra("data", Song::class.java) as Song?
        } else {
            intent.getSerializableExtra("data") as Song?
        }

         */

        // Firebase
        database = FirebaseDatabase.getInstance()
        uid = "riKIA0JW6tXsLTC05pUgXzpX9NU2"
        userRef = database.getReference("users").child(uid)
        nowPlayingRef = userRef.child("nowPlaying")
        songListRef = userRef.child("songList")

        songListRef.get().addOnSuccessListener { songListSnapshot ->
            songs.clear() // 기존 목록 초기화
            for (child in songListSnapshot.children) {
                child.getValue(Song::class.java)?.let { songs.add(it) }
            }
            Log.d("SongActivity", "전체 노래 목록(${songs.size}곡) 로딩 성공")

            nowPlayingRef.get().addOnSuccessListener { nowPlayingSnapshot ->
                val nowPlayingSong = nowPlayingSnapshot.getValue(Song::class.java)

                if (nowPlayingSong != null) {
                    nowPos = songs.indexOfFirst { it.id == nowPlayingSong.id }.takeIf { it != -1 } ?: 0
                    setPlayer(nowPlayingSong)
                    initClickListener()

                } else {
                    Toast.makeText(this, "재생 정보가 없습니다.", Toast.LENGTH_SHORT).show()
                    finish()
                }
            }.addOnFailureListener {
                Toast.makeText(this, "현재 재생 정보 로딩 실패", Toast.LENGTH_SHORT).show()
                finish()
            }

        }.addOnFailureListener {
            Toast.makeText(this, "전체 노래 목록 로딩 실패", Toast.LENGTH_SHORT).show()
            finish()
        }



        /*
        CoroutineScope(Dispatchers.Main).launch {
            val loadedSongs = withContext(Dispatchers.IO) {
                songDao.getAllSongs()
            }
            songs.clear()
            songs.addAll(loadedSongs)

            if (receivedSong != null) {
                nowPos = getPlayingSongPosition(receivedSong.id ?: 0)
                songs[nowPos].second = receivedSong.second
                songs[nowPos].isPlaying = receivedSong.isPlaying
            } else {
                val preferences = getSharedPreferences("currentSong", MODE_PRIVATE)
                val songId = preferences.getInt("songId", 0)
                nowPos = if (songId == 0) 0 else getPlayingSongPosition(songId)

                songs[nowPos].second = preferences.getInt("second", 0)
                songs[nowPos].isPlaying = preferences.getBoolean("isPlaying", false)
            }

            initSong(songs[nowPos])
            initClickListener()
        }

         */

        // previous
        binding.songPreviousIv.setOnClickListener {
            moveSong(-1)
        }

        // next
        binding.songNextIv.setOnClickListener {
            moveSong(+1)
        }
    }

    private fun updateLikeIcon() {
        if (song.isLike) {
            binding.songLikeIv.setImageResource(R.drawable.ic_my_like_on)
        } else {
            binding.songLikeIv.setImageResource(R.drawable.ic_my_like_off)
        }
    }

    private fun updateSongInFirebase() {
        if (nowPos in 0 until songs.size) {
            songs[nowPos].isLike = song.isLike
        }

        songListRef.child(song.id.toString()).setValue(song)
            .addOnSuccessListener {
                Log.d("SongActivity", "Firebase 'songList' 업데이트 성공: ${song.title}")
            }

        nowPlayingRef.setValue(song)
    }

    override fun onPause() {
        super.onPause()

        if (::timer.isInitialized) {
            timer.interrupt()
        }

        if (songs.isEmpty()) {
            return
        }
        /*
         getSharedPreferences("currentSong", MODE_PRIVATE).edit().run {
            val currentSong = songs[nowPos]
            putInt("songId", currentSong.id ?: 0)
            putInt("second", currentSong.second)
            putBoolean("isPlaying", currentSong.isPlaying)
            commit()
        }

         */
    }

    private fun moveSong(direction: Int) {
        if (nowPos + direction in 0 until songs.size) {
            nowPos += direction
        } else if (nowPos + direction < 0) {
            nowPos = songs.size - 1
        } else {
            nowPos = 0
        }

        val nextSong = songs[nowPos]
        nextSong.second = 0
        nextSong.isPlaying = true

        /*
        val preferences = getSharedPreferences("currentSong", MODE_PRIVATE).edit()
        preferences.putInt("songId", nextSong.id ?: 0)
        preferences.putInt("second", 0)
        preferences.putBoolean("isPlaying", true)
        preferences.apply()

         */
        nowPlayingRef.setValue(nextSong)
        setPlayer(nextSong)
    }

    private fun initClickListener(){
        binding.songDownIb.setOnClickListener {
            val resultIntent = Intent()
            resultIntent.putExtra("result", "song")
            setResult(RESULT_OK, resultIntent)
            finish()
        }

        // Play
        binding.songMiniplayerIv.setOnClickListener {
            setPlayerStatus(true)
        }

        binding.songPauseIv.setOnClickListener {
            setPlayerStatus(false)
        }

        // Repeat
        binding.songRepeatIv.setOnClickListener {
            setRepeatStatus(true)
        }

        binding.songRepeatActiveIv.setOnClickListener {
            setRepeatStatus(false)
        }

        // Random
        binding.songRandomIv.setOnClickListener {
            setRandomStatus(true)
        }

        binding.songRandomActiveIv.setOnClickListener {
            setRandomStatus(false)
        }

        binding.songLikeIv.setOnClickListener {
            song.isLike = !song.isLike
            updateSongInFirebase()
            updateLikeIcon()
        }
    }


    private fun initSong(song: Song) {
        setPlayer(song)
    }

    /*
    private fun getPlayingSongPosition(songId: Int): Int{
        for (i in 0 until songs.size){
            if (songs[i].id == songId){
                return i
            }
        }
        return 0
    }

     */

    private fun setPlayer(song: Song) {
        this.song = song
        if (::timer.isInitialized) {
            timer.interrupt()
        }

        binding.songMusicTitleTv.text = song.title
        binding.songSingerNameTv.text = song.singer
        val resId = resources.getIdentifier(song.coverImg, "drawable", packageName)
        binding.songAlbumIv.setImageResource(resId)
        binding.songStartTimeTv.text = String.format("%02d:%02d", song.second / 60, song.second % 60)
        binding.songEndTimeTv.text = String.format("%02d:%02d", song.playTime / 60, song.playTime % 60)
        binding.songProgressSb.max = song.playTime * 1000
        binding.songProgressSb.progress = song.second * 1000

        setPlayerStatus(song.isPlaying)

        if (song.isLike) {
            binding.songLikeIv.setImageResource(R.drawable.ic_my_like_on)
        } else {
            binding.songLikeIv.setImageResource(R.drawable.ic_my_like_off)
        }

        timer = Timer(song)
        timer.start()
    }
    fun setPlayerStatus(isPlaying: Boolean) {
        song.isPlaying = isPlaying
        songs[nowPos].isPlaying = isPlaying
        if (::timer.isInitialized) {
            timer.setPlaying(isPlaying)
        }


        if (isPlaying) {
            binding.songMiniplayerIv.visibility = View.GONE
            binding.songPauseIv.visibility = View.VISIBLE
        } else {
            binding.songMiniplayerIv.visibility = View.VISIBLE
            binding.songPauseIv.visibility = View.GONE
        }

        // 4. 변경된 상태를 Firebase에 업데이트합니다.
        //    전체 song 객체를 보내서 second, isPlaying 등 모든 상태를 동기화합니다.
        nowPlayingRef.setValue(song)
            .addOnSuccessListener {
                Log.d("SongActivity", "Firebase nowPlaying 상태 업데이트 성공: isPlaying = $isPlaying")
            }
    }


    fun setRepeatStatus(isRepeat: Boolean) {
        if(isRepeat){
            binding.songRepeatActiveIv.visibility = View.VISIBLE
            binding.songRepeatIv.visibility = View.GONE
        }
        else{
            binding.songRepeatActiveIv.visibility = View.GONE
            binding.songRepeatIv.visibility = View.VISIBLE
        }
    }

    fun setRandomStatus(isRandom: Boolean) {
        if(isRandom){
            binding.songRandomActiveIv.visibility = View.VISIBLE
            binding.songRandomIv.visibility = View.GONE
        }
        else{
            binding.songRandomActiveIv.visibility = View.GONE
            binding.songRandomIv.visibility = View.VISIBLE
        }
    }
    inner class Timer(private val song: Song) : Thread() {
        private var isPlaying = song.isPlaying
        private var mills: Int = song.second * 1000

        fun setPlaying(status: Boolean) {
            this.isPlaying = status
        }

        fun updateMills(progress: Int) {
            this.mills = progress
            song.second = mills / 1000 // song 객체의 second도 함께 업데이트
        }

        override fun run() {
            try {
                while (true) {
                    if (mills >= song.playTime * 1000) {
                        runOnUiThread {
                            setPlayerStatus(false)
                            mills = 0
                            song.second = 0
                            binding.songProgressSb.progress = 0
                            binding.songStartTimeTv.text = "00:00"
                            nowPlayingRef.child("second").setValue(0)
                            nowPlayingRef.child("isPlaying").setValue(false)
                        }
                        break
                    }

                    if (this.isPlaying) {
                        sleep(50)
                        mills += 50

                        runOnUiThread {
                            // UI 업데이트
                            binding.songProgressSb.progress = mills
                            val currentSecond = mills / 1000

                            // 초 단위가 변경될 때만 텍스트 및 Firebase 업데이트
                            if (song.second != currentSecond) {
                                song.second = currentSecond
                                binding.songStartTimeTv.text = String.format("%02d:%02d", currentSecond / 60, currentSecond % 60)

                                nowPlayingRef.child("second").setValue(currentSecond)
                            }
                        }
                    } else {
                        sleep(50)
                    }
                }
            } catch (e: InterruptedException) {
                Log.d("SongActivity", "Timer가 interrupt되었습니다.")
            }
        }
    }

}
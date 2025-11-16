package ddwu.com.mobile.flo_week2.activity

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import ddwu.com.mobile.flo_week2.R
import ddwu.com.mobile.flo_week2.data.Entity.Song
import ddwu.com.mobile.flo_week2.databinding.ActivitySongBinding

class SongActivity : AppCompatActivity() {
    lateinit var binding: ActivitySongBinding
    lateinit var timer: Timer

    // Firebase
    private lateinit var uid: String
    private lateinit var database: FirebaseDatabase
    private lateinit var nowPlayingRef: DatabaseReference
    private lateinit var userRef: DatabaseReference
    private lateinit var songListRef: DatabaseReference
    private var isLogin = false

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

        val receivedSongs = intent.getSerializableExtra("songs") as? ArrayList<Song>
        val receivedNowPos = intent.getIntExtra("nowPos", 0)

        if (receivedSongs.isNullOrEmpty()) {
            Toast.makeText(this, "재생 목록을 불러오는 데 실패했습니다.", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        val songToDebug = receivedSongs[receivedNowPos]
        Log.d("SONG_DEBUG", "--- SongActivity가 받은 데이터 ---")
        Log.d("SONG_DEBUG", "Title: ${songToDebug.title}")
        Log.d("SONG_DEBUG", "Singer: ${songToDebug.singer}")
        Log.d("SONG_DEBUG", "isPlaying: ${songToDebug.isPlaying}") // <<< 가장 중요한 값!
        Log.d("SONG_DEBUG", "second: ${songToDebug.second}")
        Log.d("SONG_DEBUG", "playTime: ${songToDebug.playTime}")
        Log.d("SONG_DEBUG", "isLike: ${songToDebug.isLike}")
        Log.d("SONG_DEBUG", "---------------------------------")


        this.songs = receivedSongs
        this.nowPos = receivedNowPos
        this.song = songs[nowPos]

        val currentUser = FirebaseAuth.getInstance().currentUser
        isLogin = currentUser != null
        if(isLogin) {
            uid = currentUser!!.uid
            database = FirebaseDatabase.getInstance()
            userRef = database.getReference("users").child(uid)
            songListRef = userRef.child("songList")
            nowPlayingRef = userRef.child("nowPlaying")
        }

        setPlayer(this.song)
        initClickListener()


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
        if (!isLogin) return

        val songId = song.id.toString()

        songListRef.child(songId).child("isLike").setValue(song.isLike)
            .addOnSuccessListener {
                Log.d("SongActivity", "Firebase 'songList' isLike 업데이트 성공: ${song.title}")
            }

        val likedRef = userRef.child("likedSongs")
        if(song.isLike){
            likedRef.child(songId).setValue(true)
        }else{
            likedRef.child(songId).removeValue()
        }

        nowPlayingRef.setValue(song)
    }

    override fun onResume() {
        super.onResume()
    }

    override fun onPause() {
        super.onPause()
        if (::timer.isInitialized) timer.interrupt()
    }

    private fun moveSong(direction: Int) {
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

    private fun initClickListener(){
        binding.songDownIb.setOnClickListener {
            val resultIntent = Intent()
            resultIntent.putExtra("songs", songs)
            resultIntent.putExtra("nowPos", nowPos)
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

        if (song.isPlaying) {
            binding.songMiniplayerIv.visibility = View.GONE
            binding.songPauseIv.visibility = View.VISIBLE
        } else {
            binding.songMiniplayerIv.visibility = View.VISIBLE
            binding.songPauseIv.visibility = View.GONE
        }

        if (song.isLike) {
            binding.songLikeIv.setImageResource(R.drawable.ic_my_like_on)
        } else {
            binding.songLikeIv.setImageResource(R.drawable.ic_my_like_off)
        }

        timer = Timer(song)
        timer.start()
    }

    fun setPlayerStatus(isPlaying: Boolean) {
        if (songs.isEmpty() || nowPos !in songs.indices) return
        val currentSecond = binding.songProgressSb.progress / 1000
        this.song.isPlaying = isPlaying
        this.song.second = currentSecond
        songs[nowPos].isPlaying = isPlaying
        songs[nowPos].second = currentSecond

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

        if (isLogin) {
            nowPlayingRef.setValue(song)
                .addOnSuccessListener { Log.d("SongActivity", "Firebase nowPlaying 상태 업데이트 성공: isPlaying=$isPlaying") }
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
                            if (isLogin) {
                                nowPlayingRef.child("second").setValue(0)
                                nowPlayingRef.child("isPlaying").setValue(false)
                            }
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

                                if (isLogin) nowPlayingRef.child("second").setValue(currentSecond)                            }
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
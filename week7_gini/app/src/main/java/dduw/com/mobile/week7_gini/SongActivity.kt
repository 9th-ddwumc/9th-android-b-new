package dduw.com.mobile.week7_gini

import android.content.ComponentName
import android.content.Intent
import android.content.ServiceConnection
import android.os.Bundle
import android.os.IBinder
import android.view.View
import android.widget.SeekBar
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import dduw.com.mobile.week7_gini.databinding.ActivitySongBinding
import kotlinx.coroutines.Job
import androidx.core.content.ContextCompat
import android.content.Context
import android.util.Log
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import dduw.com.mobile.week7_gini.roomDB.Song
import dduw.com.mobile.week7_gini.roomDB.SongDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

class SongActivity : AppCompatActivity() {
    lateinit var binding: ActivitySongBinding

    var isRepeating = false
    var isRandomPlaying = false

    private var musicService: MyMusicService? = null
    private var isBound = false
    private var updateJob: Job? = null

    private var currentSong: Song? = null


    lateinit var song: Song
    private lateinit var songs: List<Song>
    private var nowPos = 0

    //음악 서비스에 연결
    private val connection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            val binder = service as MyMusicService.MusicBinder
            musicService = binder.getService()
            isBound = true
            updateUI()
            updateSeekbar()
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            isBound = false
        }
    }

    private fun startMusicService(songToPlay: Song) {
        val musicServiceIntent = Intent(this, MyMusicService::class.java).apply {
            putExtra("songTitle", songToPlay.title)
            putExtra("songArtist", songToPlay.singer)
            putExtra("musicFileResId", songToPlay.id)
            putExtra("isPlaying", true)
        }
        ContextCompat.startForegroundService(this, musicServiceIntent)
        bindService(musicServiceIntent, connection, Context.BIND_AUTO_CREATE)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySongBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initPlayList()
        initClickListener() //클릭 리스너 초기화
    }

    private fun initPlayList() {
        val sharedPreferences = getSharedPreferences("song", MODE_PRIVATE)
        val currentSongId = sharedPreferences.getInt("songId", 0)
        val uid = "Gini20220760" // setDummyData에서 사용한 UID

        val songRef = FirebaseDatabase.getInstance().getReference("songs").child(uid)

        songRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val fetchedSongs = mutableListOf<Song>()
                for (songSnapshot in snapshot.children) {
                    val songItem = songSnapshot.getValue(Song::class.java)
                    songItem?.let {
                        fetchedSongs.add(it)
                    }
                }

                songs = fetchedSongs.sortedBy { it.id }

                if (songs.isNotEmpty()) {
                    initSong(currentSongId) // 1. 데이터 초기화
                    startMusicService(song) // 2. 서비스 시작 (song 객체 사용)
                    setPlayer(song) // 3. UI 업데이트
                } else {
                    song = Song(0, "DB Error", "No Songs", 0, coverImg = 0)
                    startMusicService(song)
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e("SongActivity", "Firebase Song Load Failed: ${error.message}")
                song = Song(0, "DB Error", "No Songs", 0, coverImg = 0)
                startMusicService(song)
            }
        })
    }

    /*private fun initPlayList() {
        val sharedPreferences = getSharedPreferences("song", MODE_PRIVATE)
        val currentSongId = sharedPreferences.getInt("songId", 0)

       CoroutineScope(Dispatchers.IO).launch {
           val songDao = SongDatabase.getInstance(this@SongActivity)!!.songDao()
           songs = songDao.getSongs()

           val tempNowPos = songs.indexOfFirst { it.id == currentSongId }

           if (tempNowPos != -1) {
               song = songs[tempNowPos]
               nowPos = tempNowPos
           } else {
               if (songs.isNotEmpty()) {
                   song = songs[0]
                   nowPos = 0
               }
           }

           if (songs.isNotEmpty()) {
               initSong(currentSongId) // 1. 데이터 초기화
               startMusicService(song) // 2. 서비스 시작 (song 객체 사용)
               setPlayer(song) // 3. UI 업데이트

           } else {
               song = Song(0, "DB Error", "No Songs", 0, coverImg = 0)
               startMusicService(song)
           }
       }
    }*/

    private fun initSong(songId: Int) {
        nowPos = getPlayingSongPosition(songId)
        song = songs[nowPos]
    }
    private fun getPlayingSongPosition(songId: Int): Int {
        return songs.indexOfFirst { it.id == songId }.coerceAtLeast(0)
    }
    private fun setPlayer(song: Song) {
        Log.d("SongActivity", "Current Song: ${song.title}, CoverImg ID: ${song.coverImg}")

        val imageResource = song.coverImg ?: R.drawable.img_album_exp2
        binding.songMusicTitleTv.text = song.title
        binding.songSingerNameTv.text = song.singer
        binding.songAlbumIv.setImageResource(imageResource)

        updateUI()
        setPlayerStatus(song.isPlaying)
        setLike(song.isLike)
    }

    fun setPlayerStatus(isPlaying: Boolean) {
        //플레이버튼 클릭 시 isPlaying에 따라서 데이터 랜더링 및 songs[nowpos],스레드 정보 변경
        if (isPlaying) {
            binding.songMiniplayerIv.visibility = View.GONE
            binding.songPauseIv.visibility = View.VISIBLE
        } else {
            binding.songMiniplayerIv.visibility = View.VISIBLE
            binding.songPauseIv.visibility = View.GONE
        }
    }

    fun toggleRepeatStatus() {
        isRepeating = !isRepeating
        if (isRepeating) {
            binding.songRepeatIv.setImageResource(R.drawable.nugu_btn_song_repeat_active)
        } else {
            binding.songRepeatIv.setImageResource(R.drawable.nugu_btn_repeat_inactive)
        }
    }

    fun toggleRandomStatus() {
        isRandomPlaying = !isRandomPlaying
        if (isRandomPlaying) {
            binding.songRandomIv.setImageResource(R.drawable.nugu_btn_random_active)
        } else {
            binding.songRandomIv.setImageResource(R.drawable.nugu_btn_random_inactive)
        }
    }

    //코루틴을 이용해, 음악 진행도를 SeekBar에 반영
    private fun updateSeekbar() {
        updateJob?.cancel()
        updateJob = lifecycleScope.launch(Dispatchers.Main) {
            while (isBound && musicService?.isPlaying() == true) {
                delay(100)
                val currentPosition = musicService!!.getCurrentPosition()
                binding.songProgressbarView.progress = currentPosition
                binding.songStartTimeTv.text = milliTotime(currentPosition)
            }
        }
    }

    override fun onStop() {
        super.onStop()

        if (isBound) {
            unbindService(connection)
            isBound = false
        }
        updateJob?.cancel() // 코루틴 작업 취소
    }

    // 서비스 연결 시 호출되어 UI 상태를 동기화
    private fun updateUI() {
        val duration = musicService?.getDuration() ?: 0
        binding.songProgressbarView.max = duration

        binding.songEndTimeTv.text = milliTotime(duration)

        val isPlaying = musicService?.isPlaying() == true
        setPlayerStatus(isPlaying)
    }

    // 재생/멈춤 버튼 클릭 시 현재 상태를 토글
    private fun checkPlay() {
        val isPlaying = musicService?.isPlaying() == true
        setPlayerStatus(isPlaying)

        if (isPlaying) {
            updateSeekbar() // 재생 중이면 SeekBar 업데이트 시작
        } else {
            updateJob?.cancel() // 멈춤이면 SeekBar 업데이트 중지
        }
    }

    // 밀리초를 '분:초' 문자열로 변환하는 함수
    private fun milliTotime(milliseconds: Int): String {
        val totalSeconds = milliseconds / 1000
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        return String.format("%02d:%02d", minutes, seconds)
    }

    private fun initClickListener(){
        //mainActivity로 돌아감
        binding.songDownIb.setOnClickListener {
            val returnIntent = Intent()
            returnIntent.putExtra("title", binding.songMusicTitleTv.text.toString())
            setResult(RESULT_OK, returnIntent)
            finish()
        }

        binding.songMiniplayerIv.setOnClickListener {
            musicService?.playMusic()
            updateUI()
            checkPlay()
        }

        binding.songPauseIv.setOnClickListener {
            musicService?.pauseMusic()
            updateUI()
            checkPlay()
        }

        binding.songPreviousIv.setOnClickListener {
            if(nowPos > 0){
                nowPos--
            } else {
                nowPos = 0
            }

            song = songs[nowPos]
            setPlayer(song)

            musicService?.playMusic()
            updateUI()
            checkPlay()
        }

        binding.songNextIv.setOnClickListener {
            if(nowPos < songs.size - 1){
                nowPos++
            } else {
                nowPos = 0
            }

            song = songs[nowPos]
            setPlayer(song)

            musicService?.playMusic()
            updateUI()
            checkPlay()
        }

        binding.songRepeatIv.setOnClickListener {
            toggleRepeatStatus()
        }

        binding.songRandomIv.setOnClickListener {
            toggleRandomStatus()
        }

        binding.songLikeIv.setOnClickListener {
            //하트 누르면 isLike가 true로 바뀜
            if (song.isLike) {
                setLike(false)
            } else {
                setLike(true)
            }
        }

        //SeekBar 터치 시 MediaPlayer에 영 song_progressbar_backgroud_view
        binding.songProgressbarView.setOnSeekBarChangeListener(object :
            SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser) {
                    musicService?.seekTo(progress)
                    binding.songStartTimeTv.text = milliTotime(progress)
                }
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })
    }

    fun setLike(isLike: Boolean) {
        //좋아요 버튼 누를 시 좋아요 상태에 따라서 데이터 랜더링 및 songs[nowpos],DB 정보 변경
        song.isLike = isLike
        songs[nowPos].isLike = isLike

        val db = FirebaseDatabase.getInstance()
        val songRef = db.getReference("songs").child("Gini20220760").child(songs[nowPos].id.toString())

        songRef.child("isLike").setValue(songs[nowPos].isLike)
            .addOnSuccessListener {
                Log.d("SongActivity", "Realtime DB isLike update success for song ID: ${songs[nowPos].id}")
            }
            .addOnFailureListener { e ->
                Log.e("SongActivity", "Realtime DB isLike update failed for song ID: ${songs[nowPos].id}", e)
            }

//        CoroutineScope(Dispatchers.IO).launch {
//                val songDao = SongDatabase.getInstance(this@SongActivity)!!.songDao()
//                songDao.updateIsLikeById(songs[nowPos].id,songs[nowPos].isLike, )
//        }

        if(isLike){
            binding.songLikeIv.setImageResource(R.drawable.ic_my_like_on)
        } else {
            binding.songLikeIv.setImageResource(R.drawable.ic_my_like_off)
        }
    }

    override fun onPause(){
        super.onPause()

        //songs[nowPos]의 id 저장
        val sharedPreferences = getSharedPreferences("song", MODE_PRIVATE)
        with(sharedPreferences.edit()) {
            putInt("songId", songs[nowPos].id)
            apply()
        }

//        CoroutineScope(Dispatchers.IO).launch {
//            val songDao = SongDatabase.getInstance(this@SongActivity)!!.songDao()
//            songDao.updateIsLikeById(songs[nowPos].id,songs[nowPos].isLike, )
//        }
    }
}


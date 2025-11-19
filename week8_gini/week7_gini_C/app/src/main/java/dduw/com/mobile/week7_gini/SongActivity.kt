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
import dduw.com.mobile.week7_gini.roomDB.Song
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay


//- [SongActivity] DB 데이터를 추가해 songs에 추가 및 UI 표시
//- [SongActivity] 저장 되어있는 'songId' (primary key)으로 songs와 비교하여 nowPos 값 찾기 (현재 재생 노래)
//- [SongActivity] 다음곡 버튼 누르면 다음곡 이동,이전 곡 버튼 누르면 이전곡으로 이동 구현
//- [SongActivity] 하트 누르면 songs[nowPos],db 업데이트


class SongActivity : AppCompatActivity() {
    lateinit var binding : ActivitySongBinding

    var isRepeating = false
    var isRandomPlaying = false

    private var musicService: MyMusicService? = null
    private var isBound = false
    private var updateJob: Job? = null

    private var currentSong: Song? = null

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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySongBinding.inflate(layoutInflater)
        setContentView(binding.root)

        //서비스 시작 및 바인딩
        currentSong = intent.getParcelableExtra("songData") as? Song

        val musicServiceIntent = Intent(this, MyMusicService::class.java).apply {
            putExtra("songTitle", currentSong?.title ?: "Unknown")
            putExtra("songArtist", currentSong?.singer ?: "Unknown")
            putExtra("isPlaying", true)
            //putExtra("musicFileResId", currentSong?.musicFileResId ?: 0)
        }
        ContextCompat.startForegroundService(this, musicServiceIntent)
        bindService(musicServiceIntent, connection, Context.BIND_AUTO_CREATE)

        if(intent.hasExtra("title") && intent.hasExtra("singer")){
            binding.songMusicTitleTv.text = intent.getStringExtra("title")
            binding.songSingerNameTv.text = intent.getStringExtra("singer")
        }

        binding.songDownIb.setOnClickListener {
            val returnIntent = Intent()
            returnIntent.putExtra("title", binding.songMusicTitleTv.text.toString())
            setResult(RESULT_OK, returnIntent)
            finish()
        }

        binding.songMiniplayerIv.setOnClickListener {
            setPlayerStatus(false)
            musicService?.playMusic()
            updateUI()
            checkPlay()
        }

        binding.songPauseIv.setOnClickListener {
            setPlayerStatus(true)
            musicService?.pauseMusic()
            updateUI()
            checkPlay()
        }

        binding.songPreviousIv.setOnClickListener {
            musicService?.seekTo(0)
            musicService?.playMusic()
            updateUI()
            checkPlay()
        }

        binding.songNextIv.setOnClickListener {
            musicService?.seekTo(0)
            musicService?.playMusic()
            updateUI()
            checkPlay()
        }

        binding.songRepeatIv.setOnClickListener{
            toggleRepeatStatus()
        }

        binding.songRandomIv.setOnClickListener{
            toggleRandomStatus()
        }

        binding.songLikeIv.setOnClickListener {
            //하트 누르면 isLike가 true로 바뀜
            setLike(true)
        }

        //SeekBar 터치 시 MediaPlayer에 영 song_progressbar_backgroud_view
        binding.songProgressbarView.setOnSeekBarChangeListener(object: SeekBar.OnSeekBarChangeListener {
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

    fun setPlayerStatus (isPlaying : Boolean){
        //플레이버튼 클릭 시 isPlaying에 따라서 데이터 랜더링 및 songs[nowpos],스레드 정보 변경
        if(isPlaying){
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

    // 밀리초를 '분:초' 문자열로 변환하는 함수 (예시)
    private fun milliTotime(milliseconds: Int): String {
        val totalSeconds = milliseconds / 1000
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        return String.format("%02d:%02d", minutes, seconds)
    }

    private fun initPlayList(){
       //SongDao()getSongs()
        //    - 앨범DB 사용해서 앨범의 음악 리스트만 저장 가능
    }

//    private fun getPlayingSongPosition(songId: Int): Int {
        // song의 id 값과 DB에서 받아온 songs를 비교해서 nowPos 찾는 함수
//    }

    private fun initSong(){
        //현재 보여지고 있는 song의 id 값받아와서 nowPos를 찾아줌
    }

    private fun setPlayer(song: Song){
        //데이터 랜더링
    }

    private fun initClickListener(){
        //클릭리스너초기화
    }

    fun setLike(isLike: Boolean) {
        //좋아요 버튼 누를 시 좋아요 상태에 따라서 데이터 랜더링 및 songs[nowpos],DB 정보 변경

        if(isLike){
            binding.songLikeIv.visibility = View.GONE
            binding.songLikeIvOn.visibility = View.VISIBLE
        } else {
            binding.songLikeIv.visibility = View.VISIBLE
            binding.songLikeIvOn.visibility = View.GONE
        }
    }

    private fun moveSongs(direct: Int){
       //- nowPos를 +1 혹은 -1해줌
        //- 스레드를 songs[nowPos]에 맞게 종료 후 시작
        //- 미디어 플레이어 리소스해제
        //- setPlayer()로 데이터 동기화
    }

    override fun onPause(){
        super.onPause()

        //- songs[nowPos]의 id 저장
        //- songs의 정보는 db에 업데이트 되는건 isLike 값 밖에 없으므로 MainActivity와 동기화 하려면 추가적으로 업데이트 필요
    }
}


package dduw.com.mobile.week10_gini

import android.app.Activity
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.content.pm.PackageManager
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.os.IBinder
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.lifecycleScope
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import dduw.com.mobile.week10_gini.roomDB.Song
import dduw.com.mobile.week10_gini.databinding.ActivityMainBinding
import dduw.com.mobile.week10_gini.home.HomeFragment
import dduw.com.mobile.week10_gini.locker.LockerFragment
import dduw.com.mobile.week10_gini.locker.LookFragment
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.security.MessageDigest
import android.util.Base64
import com.kakao.sdk.common.util.Utility

class MainActivity : AppCompatActivity(),MiniPlayerUpdater {

    //val parentFragmentManager: Any
    lateinit var binding: ActivityMainBinding

    // 현재 재생 중인 Song 객체를 저장하는 클래스 멤버 변수 (초기값으로 빈 Song 객체 사용)
    private var song: Song = Song(0, "제목 없음", "가수 없음", 0, 0, false, coverImg = 0)
    // 전체 노래 목록을 저장하는 클래스 멤버 변수
    private var songs: List<Song> = emptyList()
    // 현재 재생 중인 노래의 목록(songs) 내 인덱스
    private var nowPos: Int = 0


    //서비스 관련
    private var musicService: MyMusicService? = null
    private var isBound = false
    private var updateJob: Job? = null

    //SongActivity에서 돌아와서
    val resultLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val title = result.data?.getStringExtra("title")
            Toast.makeText(this, "Comeback form SongActivity 제목: $title", Toast.LENGTH_SHORT).show()
        }

        initSong()
    }

    //서비스 연결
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

    // 앨범 데이터를 DB에 삽입
//    private suspend fun inputDummyAlbums(albumDao: AlbumDao) {
//        albumDao.insertAlbum(Album(title = "IU 5th Album 'LILAC'", singer = "아이유(IU)", coverImg = R.drawable.img_album_exp2))
//        albumDao.insertAlbum(Album(title = "Butter", singer = "방탄소년단(BTS)", coverImg = R.drawable.img_album_exp))
//        albumDao.insertAlbum(Album(title = "iScreaM Vol.10: Next Level Remixes", singer = "에스파(aespa", coverImg =R.drawable.img_album_exp3 ))
//        albumDao.insertAlbum(Album(title = "자몽살구클럽", singer = "한로로", coverImg = R.drawable.img_album_exp4))
//    }
//
//    // 노래 데이터를 DB에 삽입
//    private suspend fun inputDummySongs(songDao: SongDao) {
//        songDao.insertSong(Song(
//            title = "Lilac", singer = "아이유", isLike = false, albumIdx = 1 , coverImg = R.drawable.img_album_exp2 // 1번 앨범
//        ))
//
//        songDao.insertSong(Song(
//            title = "Flu", singer = "아이유", isLike = false, albumIdx = 1,coverImg = R.drawable.img_album_exp2  // 1번 앨범
//        ))
//
//        songDao.insertSong(Song(
//            title = "Butter", singer = "방탄소년단(BTS)", isLike = false, albumIdx = 2, coverImg = R.drawable.img_album_exp  // 2번 앨범
//        ))
//
//        songDao.insertSong(Song(
//            title = "Next Level", singer = "에스파(aespa)", isLike = false, albumIdx = 3,coverImg = R.drawable.img_album_exp3  // 3번 앨범
//        ))
//
//        songDao.insertSong(Song(
//            title = "0+0", singer = "한로로", isLike = false, albumIdx = 4,coverImg = R.drawable.img_album_exp4  // 4번 앨범
//        ))
//    }


    private fun setDummyData() {
        val uid = "Gini20220760"

        val newSong = Song(
            id = 1,
            title = "Lilac",
            singer = "아이유",
            coverImg = R.drawable.img_album_exp2,
            isLike = false,
            albumIdx = 1
        )

        val newSong1 = Song(
            id = 2,
            title = "Flu",
            singer = "아이유",
            coverImg = R.drawable.img_album_exp2,
            isLike = false,
            albumIdx = 1
        )


        val newSong2 = Song(
            id = 3,
            title = "Butter",
            singer = "방탄소년단 (BTS)",
            coverImg = R.drawable.img_album_exp,
            isLike = false,
            albumIdx = 2
        )

        val newSong3 = Song(
            id = 4,
            title = "Next Level",
            singer = "에스파 (AESPA)",
            coverImg = R.drawable.img_album_exp3,
            isLike = false,
            albumIdx = 3
        )

        val newSong4 = Song(
            id = 5,
            title = "0+0",
            singer = "한로로",
            coverImg = R.drawable.img_album_exp4,
            isLike = false,
            albumIdx = 4
        )

        //songs에 접근하는 Reference
        val songRef = FirebaseDatabase.getInstance().getReference("songs")
        // "songs/Gini20220760/1"에 newSong 추가
        songRef.child(uid).child("1").setValue(newSong)
        songRef.child(uid).child("2").setValue(newSong1)
        songRef.child(uid).child("3").setValue(newSong2)
        songRef.child(uid).child("4").setValue(newSong3)
        songRef.child(uid).child("5").setValue(newSong4)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()

        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val startTime = System.currentTimeMillis()
        splashScreen.setKeepOnScreenCondition {
            System.currentTimeMillis() - startTime < 2000 // 2초 동안 유지
        }

        setDummyData()

        initBottomNavigation() //하단 네비게이션 바 초기화
        initSong() //sharedPreferences에서 songId를 가져와 현재 노래 초기화

        getAppKeyHash() //해시값 구하기

        //앨범데이터 추가
/*       val db = SongDatabase.getInstance(this)
            val songDao = db!!.songDao()
            val albumDao = db.albumDao()

        // 코루틴을 사용하여 백그라운드 스레드에서 DB 작업 수행
        CoroutineScope(Dispatchers.IO).launch{
            val allSongs = songDao.getAllSongs()

            if (allSongs.isEmpty()) { //데이터가 없을때 데이터 삽입
                setDummyData()
            }
        }*/

        //미니 플레이어 클릭시 songActivity로 이동
        binding.mainPlayerCl.setOnClickListener {
            val intent = Intent(this,SongActivity::class.java)
            intent.putExtra("title", song.title)
            intent.putExtra("singer",song.singer)
            resultLauncher.launch(intent)
        }

        //재생
        binding.mainMiniplayerBtn.setOnClickListener {
            setPlayerStatus(false)
            musicService?.playMusic()
            updateUI()
            checkPlay()
        }

        //멈춤
        binding.mainPauseBtn.setOnClickListener {
            setPlayerStatus(true)
            musicService?.pauseMusic()
            updateUI()
            checkPlay()
        }

        //이전으로
        binding.btnMiniplayerPrevious.setOnClickListener {
            if(nowPos > 0){
                nowPos--
            } else {
                nowPos = 0
            }

            song = songs[nowPos]
            setMiniPlayer(song)
            saveSongIdToSharedPreferences(song.id)
        }

        //다음으로
        binding.btnMiniplayerNext.setOnClickListener {
            if(nowPos < songs.size - 1){
                nowPos++
            } else {
                nowPos = 0
            }

            song = songs[nowPos]
            setMiniPlayer(song)
            saveSongIdToSharedPreferences(song.id)
        }

    }

    private fun getAppKeyHash(){
        try{
            val info = packageManager.getPackageInfo(packageName, PackageManager.GET_SIGNATURES)
            info.signatures?.let { signatures ->
                for (signature in signatures) { // signatures는 이제 널이 아님을 보장
                    val md = MessageDigest.getInstance("SHA")
                    md.update(signature.toByteArray())
                    val keyHash = Base64.encodeToString(md.digest(), Base64.NO_WRAP)
                    var keyHash2 = Utility.getKeyHash(this)
                    Log.d("Hashkey", keyHash)
                    Log.d("keyHash2", keyHash2)
                }
            }
        }catch (e: Exception){ // Exception 타입을 명확히 지정
            Log.e("Key Hash Error", e.toString())
        }
    }
    private fun initSong() {
        val sharedPreferences = getSharedPreferences("song", MODE_PRIVATE)
        val savedSongId = sharedPreferences.getInt("songId", 0)
        val uid = "Gini20220760" // setDummyData에서 사용한 UID

        // Firebase RTDB 참조 (Reference) 설정
        val songRef = FirebaseDatabase.getInstance().getReference("songs").child(uid)

        // Room 로직을 Firebase RTDB 비동기 읽기 로직으로 교체
        songRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val fetchedSongs = mutableListOf<Song>()

                // 데이터 스냅샷(JSON 트리)에서 각 Song 객체를 추출
                for (songSnapshot in snapshot.children) {
                    val songItem = songSnapshot.getValue(Song::class.java)
                    songItem?.let {
                        fetchedSongs.add(it)
                    }
                }

                // Room에서 가져온 데이터처럼 사용
                songs = fetchedSongs.sortedBy { it.id } // 필요하다면 ID 순으로 정렬

                val tempNowPos = songs.indexOfFirst { it.id == savedSongId }

                if (tempNowPos != -1) {
                    song = songs[tempNowPos]
                    nowPos = tempNowPos
                } else {
                    if (songs.isNotEmpty()) {
                        song = songs[0]
                        nowPos = 0
                    }
                }

                setMiniPlayer(song)
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e("MainActivity", "Firebase Song Load Failed: ${error.message}")
                // 데이터 로드 실패 시 에러 처리
            }
        })
    }

    /*private fun initSong() {
        val sharedPreferences = getSharedPreferences("song", MODE_PRIVATE)
        val savedSongId = sharedPreferences.getInt("songId", 0)

        CoroutineScope(Dispatchers.IO).launch  {
            val songDao = SongDatabase.getInstance(this@MainActivity)!!.songDao()

            songs = songDao.getSongs()

            val tempNowPos = songs.indexOfFirst { it.id == savedSongId }

            if (tempNowPos != -1) {
                song = songs[tempNowPos]
                nowPos = tempNowPos
            } else {
                if (songs.isNotEmpty()) {
                    song = songs[0]
                    nowPos = 0
                }
            }

            withContext(Dispatchers.Main) {
                setMiniPlayer(song)
            }
        }
    }*/

    //songId를 sharedPreferences에 저장
    private fun saveSongIdToSharedPreferences(songId: Int) {
        val sharedPreferences = getSharedPreferences("song", MODE_PRIVATE)
        with(sharedPreferences.edit()) {
            putInt("songId", songId)
            apply()
        }
    }

    //아래 (홈/둘러보기/검색/보관함) 바 구현
    private fun initBottomNavigation(){

        supportFragmentManager.beginTransaction()
            .replace(R.id.main_frm, HomeFragment())
            .commitAllowingStateLoss()

        binding.mainBnv.setOnItemSelectedListener{ item ->
            when (item.itemId) {

                R.id.homeFragment -> {
                    supportFragmentManager.beginTransaction()
                        .replace(R.id.main_frm, HomeFragment())
                        .commitAllowingStateLoss()
                    return@setOnItemSelectedListener true
                }

                R.id.lookFragment -> {
                    supportFragmentManager.beginTransaction()
                        .replace(R.id.main_frm, LookFragment())
                        .commitAllowingStateLoss()
                    return@setOnItemSelectedListener true
                }
                R.id.searchFragment -> {
                    supportFragmentManager.beginTransaction()
                        .replace(R.id.main_frm, SearchFragment())
                        .commitAllowingStateLoss()
                    return@setOnItemSelectedListener true
                }
                R.id.lockerFragment -> {
                    supportFragmentManager.beginTransaction()
                        .replace(R.id.main_frm, LockerFragment())
                        .commitAllowingStateLoss()
                    return@setOnItemSelectedListener true
                }
            }
            false
        }
    }

    //액티비티가 시작할 때
    override fun onStart() {
        super.onStart()
        val intent = Intent(this, MyMusicService::class.java)
        bindService(intent, connection, Context.BIND_AUTO_CREATE)
    }

    //액티비티 멈추면
    override fun onStop() {
        super.onStop()

        if (isBound) {
            unbindService(connection)
            isBound = false
        }
    }

    //재생 여부 확인
    private fun checkPlay() {
        val isPlaying = musicService?.isPlaying() == true
        setPlayerStatus(isPlaying)

        if (isPlaying) {
            updateSeekbar() // 재생 중이면 SeekBar 업데이트 시작
        } else {
            updateJob?.cancel() // 멈춤이면 SeekBar 업데이트 중지
        }
    }
    //재생, 멈춤 상태 확인
    fun setPlayerStatus (isPlaying : Boolean){
        if(isPlaying){
            binding.mainMiniplayerBtn.visibility = View.GONE
            binding.mainPauseBtn.visibility = View.VISIBLE
        } else {
            binding.mainMiniplayerBtn.visibility = View.VISIBLE
            binding.mainPauseBtn.visibility = View.GONE
        }
    }

    //seekbar업데이트
    private fun updateSeekbar() {
        updateJob?.cancel()
        updateJob = lifecycleScope.launch(Dispatchers.Main) {
            while (isBound && musicService?.isPlaying() == true) {
                delay(100)
                val currentPosition = musicService!!.getCurrentPosition()
                binding.songProgressbarView.progress = currentPosition
            }
        }
    }

    //재생 시간 + seekbar이동 등 UI업데이트
    private fun updateUI() {
        val duration = musicService?.getDuration() ?: 0
        binding.songProgressbarView.max = duration

        val isPlaying = musicService?.isPlaying() == true
        setPlayerStatus(isPlaying)
    }

    //미니 플레이어 업데이트
    private fun setMiniPlayer(song : Song){
        binding.mainMiniplayerTitleTv.text = song.title
        binding.mainMiniplayerSingerTv.text = song.singer

        updateUI()
        checkPlay()
    }

    override fun updateMiniPlayer(title: String, singer: String) {
        binding.mainMiniplayerTitleTv.text = title
        binding.mainMiniplayerSingerTv.text = singer

        // 참고: 음악 재생/일시정지 로직이 필요하다면 여기에 추가해야 합니다.
        // 현재는 UI 업데이트만 처리하고 있습니다.
        updateUI()
        checkPlay()
    }
}

interface MiniPlayerUpdater {
    // MainActivity의 updateMiniPlayer 함수와 동일한 시그니처를 가집니다.
    fun updateMiniPlayer(title: String, singer: String)
}

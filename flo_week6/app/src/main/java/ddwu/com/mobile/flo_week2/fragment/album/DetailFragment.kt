package ddwu.com.mobile.flo_week2.fragment.album

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import ddwu.com.mobile.flo_week2.data.init.AlbumDto
import ddwu.com.mobile.flo_week2.databinding.FragmentDetailBinding
class DetailFragment : Fragment() {
    lateinit var binding: FragmentDetailBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentDetailBinding.inflate(inflater, container, false)

        val album: AlbumDto? = arguments?.getSerializable("currentAlbum") as? AlbumDto

        binding.albumTitle.text = "이 앨범의 이름은 ${album?.title} 입니다"
        binding.albumSinger.text = "이 앨범의 작곡가는 ${album?.singer} 입니다"

        return binding.root
    }

    companion object {
        /**
         * Use this factory method to create a new instance of
         * this fragment using the provided parameters.
         *
         * @param param1 Parameter 1.
         * @param param2 Parameter 2.
         * @return A new instance of fragment DetailFragment.
         */
        // TODO: Rename and change types and number of parameters
        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            DetailFragment().apply {
                arguments = Bundle().apply {
                }
            }
    }
}
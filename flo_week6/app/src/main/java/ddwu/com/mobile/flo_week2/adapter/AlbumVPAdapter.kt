package ddwu.com.mobile.flo_week2.adapter

import android.os.Bundle
import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import ddwu.com.mobile.flo_week2.data.Entity.Album
import ddwu.com.mobile.flo_week2.fragment.album.DetailFragment
import ddwu.com.mobile.flo_week2.fragment.album.SongFragment
import ddwu.com.mobile.flo_week2.fragment.album.VideoFragment

class AlbumVPAdapter(
    fragment:Fragment,
    var currentAlbum: Album?) : FragmentStateAdapter(fragment) {
    override fun getItemCount(): Int = 3

    override fun createFragment(position: Int): Fragment {
        return when(position){
            0 -> {
                val songFragment = SongFragment()
                val bundle = Bundle()
                bundle.putString("album_key", currentAlbum?.key)
                songFragment.arguments = bundle
                return songFragment
            }
            1 -> {
                val detailFragment = DetailFragment()
                val bundle = Bundle()
                bundle.putString("album_key", currentAlbum?.key)
                detailFragment.arguments = bundle
                return detailFragment
            }
            else -> VideoFragment()
        }
    }
}
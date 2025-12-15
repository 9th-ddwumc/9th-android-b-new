package dduw.com.mobile.week10_gini.locker

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import dduw.com.mobile.week10_gini.R
import dduw.com.mobile.week10_gini.data.LockerSavedSongData
import dduw.com.mobile.week10_gini.databinding.ItemSaveSongBinding

class LockerSavedSongRecycleAdapter(private var albumList: MutableList<LockerSavedSongData>,
                                    private val onVisitClicked: (position: Int) -> Unit) :
    RecyclerView.Adapter<LockerSavedSongRecycleAdapter.AlbumViewHolder>()  {

    inner class AlbumViewHolder(val binding: ItemSaveSongBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(album: LockerSavedSongData) {
            if (album.albumImage != 0 && album.albumImage != null) { // Added a null check
                binding.savedSongImage.setImageResource(album.albumImage)
            } else {
                // Fallback to a default image if albumImage is 0 or null
                binding.savedSongImage.setImageResource(R.drawable.img_album_exp)
            }

            binding.txtItemSavedSong.text = album.song
            binding.txtItemSavedSinger.text = album.singer

            // "..." 버튼 클릭 리스너
            binding.itemetcIcon.setOnClickListener {
                onVisitClicked(bindingAdapterPosition)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AlbumViewHolder {
        val binding = ItemSaveSongBinding.inflate(
            LayoutInflater.from(parent.context),
            parent, false
        )
        return AlbumViewHolder(binding)
    }

    override fun onBindViewHolder(holder: AlbumViewHolder, position: Int) {
        val nowAlbum = albumList[position]
        holder.bind(nowAlbum)
    }

    override fun getItemCount(): Int {
        return albumList.size
    }
    fun updateData(newList: MutableList<LockerSavedSongData>) {
        albumList.clear()
        albumList.addAll(newList)
        notifyDataSetChanged()
    }

    fun deleteItem(position: Int) {
        albumList.removeAt(position)
        notifyItemRemoved(position)
    }
}
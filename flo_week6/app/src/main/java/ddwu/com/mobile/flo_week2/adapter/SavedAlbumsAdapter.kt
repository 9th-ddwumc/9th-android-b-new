package ddwu.com.mobile.flo_week2.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import ddwu.com.mobile.flo_week2.data.Entity.Album
import ddwu.com.mobile.flo_week2.databinding.ListSavedSongBinding

class SavedAlbumsAdapter(val savedAlbums: ArrayList<Album>) :
    RecyclerView.Adapter<SavedAlbumsAdapter.SavedAlbumViewHolder>() {
    override fun getItemCount(): Int = savedAlbums.size

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): SavedAlbumViewHolder {
        val savedAlbumBinding = ListSavedSongBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return SavedAlbumViewHolder(savedAlbumBinding)
    }

    override fun onBindViewHolder(
        holder: SavedAlbumViewHolder,
        position: Int
    ) {
        val song = savedAlbums[position]

        holder.savedAlbumBinding.songMusicTitleTv.text = song.title
        holder.savedAlbumBinding.songSingerNameTv.text = song.singer
        val resId = holder.itemView.resources.getIdentifier(song.coverImg, "drawable", holder.itemView.context.packageName)
        holder.savedAlbumBinding.songIv.setImageResource(resId)

        holder.savedAlbumBinding.songPlayIv.setOnClickListener {
            playButtonClickListener?.onPlayButtonClick(position)
        }
        holder.savedAlbumBinding.songPauseIv.setOnClickListener {
            playButtonClickListener?.onPlayButtonClick(position)
        }
    }

    interface onPlayButtonClickListener {
        fun onPlayButtonClick(position: Int)
    }

    lateinit var playButtonClickListener: SavedSongAdapter.onPlayButtonClickListener

    fun setOnPlayButtonClickListener(listener: SavedSongAdapter.onPlayButtonClickListener) {
        playButtonClickListener = listener
    }

    fun updateAlbums(newSongs: List<Album>) {
        this.savedAlbums.clear()
        this.savedAlbums.addAll(newSongs)
        notifyDataSetChanged()
    }

    inner class SavedAlbumViewHolder(val savedAlbumBinding: ListSavedSongBinding) :
        RecyclerView.ViewHolder(savedAlbumBinding.root){
            init{
                savedAlbumBinding.songMoreIv.setOnClickListener {
                    val position = bindingAdapterPosition
                    if(position != RecyclerView.NO_POSITION){
                        val removedAlbum = savedAlbums.removeAt(position)
                        notifyItemRemoved(position)
                    }
                }
            }
        }
}
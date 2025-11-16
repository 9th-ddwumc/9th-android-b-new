package ddwu.com.mobile.flo_week2.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import ddwu.com.mobile.flo_week2.data.Entity.Album
import ddwu.com.mobile.flo_week2.data.Entity.Song
import ddwu.com.mobile.flo_week2.databinding.ListAlbumBinding

class AlbumAdapter (val albums: ArrayList<Album>) : RecyclerView.Adapter<AlbumAdapter.AlbumViewHolder>() {
    override fun getItemCount(): Int = albums.size

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): AlbumViewHolder {
        val albumBinding = ListAlbumBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return AlbumViewHolder(albumBinding)
    }

    override fun onBindViewHolder(
        holder: AlbumViewHolder,
        position: Int
    ) {
        val resId = holder.itemView.resources.getIdentifier(
            albums[position].coverImg, "drawable", holder.itemView.context.packageName
        )
        holder.albumBinding.todayAlbumImage1.setImageResource(resId)
        holder.albumBinding.todayReleaseSongTitle.text = albums[position].title
        holder.albumBinding.todayReleaseSongSinger.text = albums[position].singer
    }

    interface OnItemClickListener {
        fun onItemClick(album: Album)
    }

    interface OnPlayButtonClickListener {
        fun onPlayButtonClick(album: Album)
    }

    lateinit var itemClickListener: OnItemClickListener
    lateinit var playButtonClickListener: OnPlayButtonClickListener

    fun setOnItemClickListener(listener: OnItemClickListener) {
        itemClickListener = listener
    }
    fun setOnPlayButtonClickListener(listener: OnPlayButtonClickListener) {
        playButtonClickListener = listener
    }

    inner class AlbumViewHolder(val albumBinding: ListAlbumBinding): RecyclerView.ViewHolder(albumBinding.root){
        init {
            albumBinding.todayAlbumImage1.setOnClickListener {
                itemClickListener.onItemClick(albums[adapterPosition])
            }
            albumBinding.btnPlayer.setOnClickListener {
                playButtonClickListener.onPlayButtonClick(albums[adapterPosition])
            }
        }
    }
}
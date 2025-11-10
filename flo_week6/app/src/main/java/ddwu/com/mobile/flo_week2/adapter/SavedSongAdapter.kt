package ddwu.com.mobile.flo_week2.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import ddwu.com.mobile.flo_week2.R
import ddwu.com.mobile.flo_week2.data.Entity.Song
import ddwu.com.mobile.flo_week2.data.SavedSongDto
import ddwu.com.mobile.flo_week2.databinding.ListSavedSongBinding

class SavedSongAdapter(val savedSongs: ArrayList<Song>) :
    RecyclerView.Adapter<SavedSongAdapter.SavedSongViewHolder>() {

    override fun getItemCount(): Int = savedSongs.size

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): SavedSongViewHolder {
        val savedSongBinding = ListSavedSongBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return SavedSongViewHolder(savedSongBinding)
    }

    override fun onBindViewHolder(
        holder: SavedSongViewHolder,
        position: Int
    ) {
        val song = savedSongs[position]

        holder.savedSongBinding.songMusicTitleTv.text = song.title
        holder.savedSongBinding.songSingerNameTv.text = song.singer
        val resId = holder.itemView.resources.getIdentifier(song.coverImg, "drawable", holder.itemView.context.packageName)
        holder.savedSongBinding.songIv.setImageResource(resId)
        if (savedSongs[position].isPlaying) {
            holder.savedSongBinding.songPlayIv.visibility = View.GONE
            holder.savedSongBinding.songPauseIv.visibility = View.VISIBLE
        }
        else {
            holder.savedSongBinding.songPlayIv.visibility = View.VISIBLE
            holder.savedSongBinding.songPauseIv.visibility = View.GONE
        }
        holder.savedSongBinding.songPlayIv.setOnClickListener {
            playButtonClickListener?.onPlayButtonClick(position)
        }
        holder.savedSongBinding.songPauseIv.setOnClickListener {
            playButtonClickListener?.onPlayButtonClick(position)
        }

    }

    fun updateSongs(newSongs: List<Song>) {
        this.savedSongs.clear()
        this.savedSongs.addAll(newSongs)
        notifyDataSetChanged()
    }
    interface onPlayButtonClickListener {
        fun onPlayButtonClick(position: Int)
    }

    lateinit var playButtonClickListener: onPlayButtonClickListener

    fun setOnPlayButtonClickListener(listener: onPlayButtonClickListener) {
        playButtonClickListener = listener
    }
    inner class SavedSongViewHolder(val savedSongBinding: ListSavedSongBinding) :
        RecyclerView.ViewHolder(savedSongBinding.root){
            init{
                savedSongBinding.songMoreIv.setOnClickListener {
                    val position = bindingAdapterPosition
                    if (position != RecyclerView.NO_POSITION) {
                        val removedSong = savedSongs.removeAt(position)
                        notifyItemRemoved(position)
                    }
                }
            }
        }
}
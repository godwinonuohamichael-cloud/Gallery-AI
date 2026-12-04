package com.lumora.galleryai.ui.samsung

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import coil.Coil
import coil.request.ImageRequest
import com.lumora.galleryai.R
import com.lumora.galleryai.data.PhotoItem
import com.samsung.android.gallery.widget.listview.GalleryPinchView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class SamsungAlbumItem(val name: String, val photos: List<PhotoItem>)

@Composable
fun SamsungPhotoGrid(
    photos: List<PhotoItem>,
    selectedPhotoIds: Set<Long>,
    onOpenPhoto: (PhotoItem) -> Unit,
    onToggleSelection: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    AndroidView(
        modifier = modifier,
        factory = { context ->
            SamsungGalleryGridFactory.createPhotoGrid(context, photos, selectedPhotoIds, onOpenPhoto, onToggleSelection)
        },
        update = { host ->
            val recycler = host.findViewById<GalleryPinchView>(R.id.sgr_my_recycler_view)
            (recycler.adapter as? SamsungPhotoAdapter)?.submit(photos, selectedPhotoIds)
        }
    )
}

@Composable
fun SamsungAlbumGrid(
    albums: List<SamsungAlbumItem>,
    onOpenPhoto: (PhotoItem) -> Unit,
    modifier: Modifier = Modifier
) {
    AndroidView(
        modifier = modifier,
        factory = { context -> SamsungGalleryGridFactory.createAlbumGrid(context, albums, onOpenPhoto) },
        update = { host ->
            val recycler = host.findViewById<GalleryPinchView>(R.id.sgr_my_recycler_view)
            (recycler.adapter as? SamsungAlbumAdapter)?.submit(albums)
        }
    )
}

private object SamsungGalleryGridFactory {
    fun createPhotoGrid(
        context: Context,
        photos: List<PhotoItem>,
        selectedPhotoIds: Set<Long>,
        onOpenPhoto: (PhotoItem) -> Unit,
        onToggleSelection: (Long) -> Unit
    ): View {
        val host = LayoutInflater.from(context).inflate(R.layout.sgr_gallery_list_view, null, false)
        val recycler = host.findViewById<GalleryPinchView>(R.id.sgr_my_recycler_view)
            ?: error("Samsung Gallery picture layout did not expose sgr_my_recycler_view")
        recycler.layoutManager = GridLayoutManager(context, 4).apply {
            spanSizeLookup = object : GridLayoutManager.SpanSizeLookup() {
                override fun getSpanSize(position: Int): Int =
                    if ((recycler.adapter as? SamsungPhotoAdapter)?.isHeader(position) == true) 4 else 1
            }
        }
        // Use Samsung's own spacing tokens. Android converts dp through the
        // device's 450-dpi density; do not multiply these values by raw DPI.
        val gridGap = context.resources.getDimensionPixelSize(R.dimen.sgr_thumbnail_horizontal_gap)
        recycler.setPadding(gridGap, 0, gridGap, gridGap * 4)
        recycler.clipToPadding = false
        recycler.itemAnimator = null
        recycler.setItemViewCacheSize(20)
        recycler.adapter = SamsungPhotoAdapter(context, onOpenPhoto, onToggleSelection).also {
            it.submit(photos, selectedPhotoIds)
        }
        return host
    }

    fun createAlbumGrid(
        context: Context,
        albums: List<SamsungAlbumItem>,
        onOpenPhoto: (PhotoItem) -> Unit
    ): View {
        val host = LayoutInflater.from(context).inflate(R.layout.sgr_gallery_albums_list_view, null, false)
        val recycler = host.findViewById<GalleryPinchView>(R.id.sgr_my_recycler_view)
            ?: error("Samsung Gallery albums layout did not expose sgr_my_recycler_view")
        recycler.layoutManager = GridLayoutManager(context, 3)
        val sideInset = context.resources.getDimensionPixelSize(R.dimen.sgr_album_grid_item_side_offset_horizontal)
        val topInset = context.resources.getDimensionPixelSize(R.dimen.sgr_album_grid_item_side_offset_vertical)
        recycler.setPadding(sideInset, topInset, sideInset, topInset * 2)
        recycler.clipToPadding = false
        recycler.itemAnimator = null
        recycler.setItemViewCacheSize(16)
        recycler.adapter = SamsungAlbumAdapter(context, onOpenPhoto).also { it.submit(albums) }
        return host
    }

    private fun dp(context: Context, value: Int): Int =
        (value * context.resources.displayMetrics.density).toInt()
}

private sealed class PhotoRow {
    data class Header(val label: String) : PhotoRow()
    data class Item(val photo: PhotoItem) : PhotoRow()
}

private class SamsungPhotoAdapter(
    private val context: Context,
    private val onOpenPhoto: (PhotoItem) -> Unit,
    private val onToggleSelection: (Long) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    private val rows = mutableListOf<PhotoRow>()
    private var selectedIds: Set<Long> = emptySet()
    private val dateFormatter = SimpleDateFormat("MMMM d, yyyy", Locale.getDefault())
    private val today = dateFormatter.format(Date())

    fun isHeader(position: Int): Boolean = rows.getOrNull(position) is PhotoRow.Header

    fun submit(photos: List<PhotoItem>, selected: Set<Long>) {
        selectedIds = selected
        rows.clear()
        photos.groupBy { dateFormatter.format(Date(it.dateAddedSeconds * 1000L)) }
            .forEach { (date, items) ->
                rows += PhotoRow.Header(if (date == today) "Today" else date)
                items.forEach { rows += PhotoRow.Item(it) }
            }
        notifyDataSetChanged()
    }

    override fun getItemViewType(position: Int): Int =
        if (rows[position] is PhotoRow.Header) TYPE_HEADER else TYPE_PHOTO

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return if (viewType == TYPE_HEADER) {
            val header = TextView(context).apply {
                setTextSize(
                    android.util.TypedValue.COMPLEX_UNIT_PX,
                    context.resources.getDimension(R.dimen.sgr_Story_pictures_divider_date_text_size)
                )
                setTextColor(context.getColor(R.color.sgr_basic_token_gray_50))
                setTypeface(typeface, Typeface.BOLD)
                val headerStart = context.resources.getDimensionPixelSize(R.dimen.sgr_Story_pictures_divider_padding_start)
                val headerEnd = context.resources.getDimensionPixelSize(R.dimen.sgr_Story_pictures_divider_padding_end)
                val headerVertical = context.resources.getDimensionPixelSize(R.dimen.sgr_Story_pictures_divider_text_padding_top)
                setPadding(headerStart, headerVertical, headerEnd, headerVertical)
                includeFontPadding = false
                gravity = android.view.Gravity.CENTER_VERTICAL
            }
            HeaderHolder(header)
        } else {
            val tile = LayoutInflater.from(context)
                .inflate(R.layout.sgr_recycler_item_pictures_simple_image_layout, parent, false)
            PhotoHolder(tile)
        }
    }

    override fun getItemCount(): Int = rows.size

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val row = rows[position]) {
            is PhotoRow.Header -> (holder as HeaderHolder).label.text = row.label
            is PhotoRow.Item -> (holder as PhotoHolder).bind(row.photo, row.photo.id in selectedIds)
        }
    }

    private inner class HeaderHolder(view: View) : RecyclerView.ViewHolder(view) {
        val label: TextView = view as TextView
        init {
            itemView.layoutParams = RecyclerView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }
    }

    private inner class PhotoHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val image = view.findViewById<ImageView>(R.id.sgr_thumbnail)

        fun bind(photo: PhotoItem, selected: Boolean) {
            image.setImageDrawable(null)
            image.contentDescription = photo.name
            Coil.imageLoader(context).enqueue(
                ImageRequest.Builder(context)
                    .data(photo.uri)
                    .crossfade(false)
                    .target(image)
                    .build()
            )
            itemView.contentDescription = if (selected) "${photo.name}, selected" else photo.name
            itemView.background = if (selected) GradientDrawable().apply {
                setColor(Color.TRANSPARENT)
                setStroke(dp(2), context.getColor(R.color.sgr_basic_token_primary_50))
                cornerRadius = dp(3).toFloat()
            } else null
            itemView.setOnClickListener {
                if (photo.id in selectedIds) onToggleSelection(photo.id) else onOpenPhoto(photo)
            }
            itemView.setOnLongClickListener {
                onToggleSelection(photo.id)
                true
            }
            itemView.post {
                val parent = itemView.parent as? RecyclerView ?: return@post
                val cell = (parent.width - parent.paddingLeft - parent.paddingRight) / 4
                if (cell > 0) {
                    val lp = itemView.layoutParams
                    if (lp.height != cell) {
                        lp.height = cell
                        itemView.layoutParams = lp
                    }
                }
            }
        }
    }

    private fun dp(value: Int): Int = (value * context.resources.displayMetrics.density).toInt()

    private companion object {
        const val TYPE_HEADER = 0
        const val TYPE_PHOTO = 1
    }
}

private class SamsungAlbumAdapter(
    private val context: Context,
    private val onOpenPhoto: (PhotoItem) -> Unit
) : RecyclerView.Adapter<SamsungAlbumAdapter.AlbumHolder>() {
    private val items = mutableListOf<SamsungAlbumItem>()

    fun submit(albums: List<SamsungAlbumItem>) {
        items.clear()
        items.addAll(albums)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AlbumHolder {
        val tile = LayoutInflater.from(context)
            .inflate(R.layout.sgr_recycler_item_albums_image_grid_layout, parent, false)
        return AlbumHolder(tile)
    }

    override fun getItemCount(): Int = items.size
    override fun onBindViewHolder(holder: AlbumHolder, position: Int) = holder.bind(items[position])

    inner class AlbumHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val image = view.findViewById<ImageView>(R.id.sgr_thumbnail)
        private val title = view.findViewById<TextView>(R.id.sgr_title)
        private val count = view.findViewById<TextView>(R.id.sgr_count)
        private val frame = view.findViewById<View>(R.id.sgr_frame_view)

        fun bind(album: SamsungAlbumItem) {
            title.text = album.name
            count.text = album.photos.size.toString()
            val cover = album.photos.firstOrNull()
            image.setImageDrawable(null)
            if (cover != null) {
                Coil.imageLoader(context).enqueue(
                    ImageRequest.Builder(context)
                        .data(cover.uri)
                        .crossfade(false)
                        .target(image)
                        .build()
                )
            }
            itemView.contentDescription = "${album.name}, ${album.photos.size} photos"
            itemView.setOnClickListener { cover?.let(onOpenPhoto) }
            itemView.post {
                val parent = itemView.parent as? RecyclerView ?: return@post
                val width = (parent.width - parent.paddingLeft - parent.paddingRight) / 3
                if (width > 0) {
                    val frameHeight = (width * 0.88f).toInt()
                    frame.layoutParams = frame.layoutParams.apply { height = frameHeight }
                }
            }
        }
    }
}

private fun dp(context: Context, value: Int): Int =
    (value * context.resources.displayMetrics.density).toInt()
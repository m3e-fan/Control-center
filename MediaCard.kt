package com.example.cc
import android.content.ComponentName
import android.content.Context
import android.graphics.drawable.GradientDrawable
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.Gravity
import android.view.View
import android.widget.*

/** Now-playing card. Follows the active media session, colors come from Pal (Material You). */
class MediaCard(private val ctx: Context, private val dp: (Int) -> Int) {
    private val msm = ctx.getSystemService(MediaSessionManager::class.java)
    private val comp = ComponentName(ctx, MediaListener::class.java)
    private val h = Handler(Looper.getMainLooper())
    private var mc: MediaController? = null
    private var seeking = false

    private fun shape(c: Int, r: Int) = GradientDrawable().apply { setColor(c); cornerRadius = dp(r).toFloat() }

    private val art = ImageView(ctx).apply { scaleType = ImageView.ScaleType.CENTER_CROP; background = shape(Pal.off(ctx), 16); clipToOutline = true }
    private val title = TextView(ctx).apply { textSize = 17f; setTextColor(Pal.text(ctx)); maxLines = 1; ellipsize = android.text.TextUtils.TruncateAt.END }
    private val artist = TextView(ctx).apply { textSize = 14f; setTextColor(Pal.sub(ctx)); maxLines = 1; ellipsize = android.text.TextUtils.TruncateAt.END }
    private val bar = SeekBar(ctx).apply { max = 1000 }
    private val play = btn(android.R.drawable.ic_media_play, true) { mc?.let { if (it.playbackState?.state == PlaybackState.STATE_PLAYING) it.transportControls.pause() else it.transportControls.play() } }

    private fun btn(icon: Int, main: Boolean, f: () -> Unit) = ImageButton(ctx).apply {
        setImageResource(icon)
        setColorFilter(if (main) Pal.onPrimary(ctx) else Pal.text(ctx))
        background = shape(if (main) Pal.primary(ctx) else 0, if (main) 28 else 24)
        setOnClickListener { f() }
    }

    val view = LinearLayout(ctx).apply {
        orientation = LinearLayout.VERTICAL; visibility = View.GONE
        background = shape(Pal.card(ctx), 28); setPadding(dp(16), dp(16), dp(16), dp(12))
        val top = LinearLayout(ctx).apply { gravity = Gravity.CENTER_VERTICAL }
        top.addView(art, LinearLayout.LayoutParams(dp(64), dp(64)))
        val tx = LinearLayout(ctx).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(14), 0, 0, 0) }
        tx.addView(title); tx.addView(artist)
        top.addView(tx, LinearLayout.LayoutParams(0, -2, 1f))
        addView(top)
        addView(bar, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(8) })
        val ctl = LinearLayout(ctx).apply { gravity = Gravity.CENTER }
        fun lp(w: Int) = LinearLayout.LayoutParams(dp(w), dp(56)).apply { setMargins(dp(6), 0, dp(6), 0) }
        ctl.addView(btn(android.R.drawable.ic_media_previous, false) { mc?.transportControls?.skipToPrevious() }, lp(56))
        ctl.addView(play, lp(96))
        ctl.addView(btn(android.R.drawable.ic_media_next, false) { mc?.transportControls?.skipToNext() }, lp(56))
        addView(ctl)
    }

    private val cb = object : MediaController.Callback() {
        override fun onPlaybackStateChanged(s: PlaybackState?) = refresh()
        override fun onMetadataChanged(m: MediaMetadata?) = refresh()
    }
    private val sessions = MediaSessionManager.OnActiveSessionsChangedListener { pick(it) }
    private val tick = object : Runnable { override fun run() { progress(); h.postDelayed(this, 1000) } }

    fun start() {
        bar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(s: SeekBar, p: Int, user: Boolean) {}
            override fun onStartTrackingTouch(s: SeekBar) { seeking = true }
            override fun onStopTrackingTouch(s: SeekBar) {
                val d = mc?.metadata?.getLong(MediaMetadata.METADATA_KEY_DURATION) ?: 0
                if (d > 0) mc?.transportControls?.seekTo(d * s.progress / 1000)
                seeking = false
            }
        })
        try {
            msm.addOnActiveSessionsChangedListener(sessions, comp)
            pick(msm.getActiveSessions(comp))
        } catch (e: SecurityException) { // notification access not granted
            title.text = "Allow notification access to show media"; artist.text = "Open the app and tap step 4"
            view.visibility = View.VISIBLE
        }
        h.post(tick)
    }

    fun stop() {
        h.removeCallbacksAndMessages(null)
        mc?.unregisterCallback(cb); mc = null
        try { msm.removeOnActiveSessionsChangedListener(sessions) } catch (_: Exception) {}
    }

    private fun pick(list: List<MediaController>?) {
        mc?.unregisterCallback(cb)
        mc = list?.firstOrNull { it.playbackState?.state == PlaybackState.STATE_PLAYING } ?: list?.firstOrNull()
        mc?.registerCallback(cb)
        refresh()
    }

    private fun refresh() {
        val c = mc
        if (c == null) { view.visibility = View.GONE; return }
        view.visibility = View.VISIBLE
        val m = c.metadata
        title.text = m?.getString(MediaMetadata.METADATA_KEY_DISPLAY_TITLE) ?: m?.getString(MediaMetadata.METADATA_KEY_TITLE) ?: "Unknown"
        artist.text = m?.getString(MediaMetadata.METADATA_KEY_ARTIST) ?: m?.getString(MediaMetadata.METADATA_KEY_DISPLAY_SUBTITLE) ?: ""
        val bmp = m?.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART) ?: m?.getBitmap(MediaMetadata.METADATA_KEY_ART) ?: m?.getBitmap(MediaMetadata.METADATA_KEY_DISPLAY_ICON)
        art.setImageBitmap(bmp)
        val playing = c.playbackState?.state == PlaybackState.STATE_PLAYING
        play.setImageResource(if (playing) android.R.drawable.ic_media_pause else android.R.drawable.ic_media_play)
        progress()
    }

    private fun progress() {
        val c = mc ?: return
        val s = c.playbackState ?: return
        val d = c.metadata?.getLong(MediaMetadata.METADATA_KEY_DURATION) ?: 0
        if (d <= 0 || seeking) { bar.isEnabled = d > 0; return }
        var pos = s.position
        if (s.state == PlaybackState.STATE_PLAYING) pos += ((SystemClock.elapsedRealtime() - s.lastPositionUpdateTime) * s.playbackSpeed).toLong()
        bar.progress = (pos.coerceIn(0, d) * 1000 / d).toInt()
    }
}

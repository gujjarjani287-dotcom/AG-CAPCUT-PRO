package com.agcapcutpro.editor

import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.transformer.EditedMediaItem
import androidx.media3.transformer.Transformer
import androidx.media3.ui.PlayerView
import java.io.File

@UnstableApi
class MainActivity : AppCompatActivity() {
    private var player: ExoPlayer? = null
    private var selectedVideo: Uri? = null
    private lateinit var playerView: PlayerView
    private lateinit var status: TextView

    private val videoPicker = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            selectedVideo = uri
            player?.setMediaItem(MediaItem.fromUri(uri))
            player?.prepare()
            player?.playWhenReady = true
            status.text = "Video ready • Preview below"
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(9, 11, 16)
        window.navigationBarColor = android.graphics.Color.rgb(9, 11, 16)

        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(22), dp(18), dp(24))
            setBackgroundColor(android.graphics.Color.rgb(12, 15, 22))
        }
        val scroll = ScrollView(this).apply { addView(page) }

        page.addView(TextView(this).apply {
            text = "AG CAPCUT PRO"
            textSize = 25f
            setTextColor(0xFFFFFFFF.toInt())
            typeface = android.graphics.Typeface.DEFAULT_BOLD
        })
        page.addView(TextView(this).apply {
            text = "CREATE  •  EDIT  •  EXPORT"
            textSize = 11f
            letterSpacing = 0.16f
            setTextColor(0xFF9B8CFF.toInt())
            setPadding(0, dp(5), 0, dp(18))
        })

        playerView = PlayerView(this).apply {
            useController = true
            setBackgroundColor(0xFF05070B.toInt())
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(220))
        }
        page.addView(playerView)

        status = TextView(this).apply {
            text = "Choose a video to start your project"
            textSize = 13f
            setTextColor(0xFFB8C0D0.toInt())
            setPadding(0, dp(14), 0, dp(14))
        }
        page.addView(status)

        page.addView(makeButton("＋  Import video") { videoPicker.launch("video/*") })
        page.addView(makeButton("▶  Play / Pause") {
            val p = player
            if (p == null || selectedVideo == null) toast("Import a video first")
            else p.playWhenReady = !p.isPlaying
        })
        page.addView(makeButton("⇧  Export video") { exportVideo() })

        page.addView(TextView(this).apply {
            text = "EDITOR TOOLKIT"
            textSize = 12f
            letterSpacing = 0.12f
            setTextColor(0xFF9B8CFF.toInt())
            setPadding(0, dp(24), 0, dp(10))
        })
        page.addView(TextView(this).apply {
            text = "Timeline  •  Trim  •  Split  •  Transitions\nFilters  •  Text  •  Music  •  Speed\n\nThis starter build currently supports video import, preview and a basic export. More editing tools are planned for later versions."
            textSize = 14f
            setLineSpacing(dp(6).toFloat(), 1f)
            setTextColor(0xFFD7DCE7.toInt())
            setPadding(dp(14), dp(14), dp(14), dp(14))
            setBackgroundColor(0xFF171C27.toInt())
        })
        setContentView(scroll)
    }

    private fun makeButton(label: String, action: () -> Unit): Button = Button(this).apply {
        text = label
        isAllCaps = false
        textSize = 15f
        setTextColor(0xFFFFFFFF.toInt())
        setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFF6546D9.toInt()))
        gravity = Gravity.CENTER
        layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(52)).apply {
            bottomMargin = dp(10)
        }
        setOnClickListener { action() }
    }

    private fun exportVideo() {
        val uri = selectedVideo
        if (uri == null) {
            toast("Import a video first")
            return
        }
        val output = File(cacheDir, "ag_capcut_export_${System.currentTimeMillis()}.mp4")
        status.text = "Exporting video… please wait"
        val transformer = Transformer.Builder(this)
            .addListener(object : Transformer.Listener {
                override fun onCompleted(composition: androidx.media3.transformer.Composition, exportResult: androidx.media3.transformer.ExportResult) {
                    status.text = "Export complete: ${output.name}"
                    toast("Export complete. File saved in app storage.")
                }
                override fun onError(composition: androidx.media3.transformer.Composition, exportResult: androidx.media3.transformer.ExportResult, exportException: androidx.media3.transformer.ExportException) {
                    status.text = "Export failed: ${exportException.message ?: "Unknown error"}"
                    toast("Export failed. Try another video.")
                }
            })
            .build()
        try {
            transformer.start(EditedMediaItem.Builder(MediaItem.fromUri(uri)).build(), output.absolutePath)
        } catch (e: Exception) {
            status.text = "Could not start export: ${e.message}"
            toast("Could not start export")
        }
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
    private fun toast(message: String) = Toast.makeText(this, message, Toast.LENGTH_LONG).show()

    override fun onStart() {
        super.onStart()
        player = ExoPlayer.Builder(this).build().also { playerView.player = it }
    }

    override fun onStop() {
        playerView.player = null
        player?.release()
        player = null
        super.onStop()
    }
}

package com.tvapp.lite.youtube

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.leanback.app.VerticalGridSupportFragment
import androidx.leanback.widget.*
import androidx.lifecycle.lifecycleScope
import com.tvapp.lite.R
import com.tvapp.lite.model.VideoItem
import com.tvapp.lite.player.PlayerActivity
import com.tvapp.lite.util.InvidiousApi
import com.tvapp.lite.util.FavoritesManager
import kotlinx.coroutines.launch

class YouTubeFragment : VerticalGridSupportFragment() {

    companion object {
        const val MODE_TRENDING = "trending"
        const val MODE_SEARCH = "search"
        const val MODE_FAVORITES = "favorites"
        private const val ARG_MODE = "mode"

        fun newInstance(mode: String) = YouTubeFragment().apply {
            arguments = Bundle().apply { putString(ARG_MODE, mode) }
        }
    }

    private val mode by lazy { arguments?.getString(ARG_MODE) ?: MODE_TRENDING }
    private lateinit var rowsAdapter: ArrayObjectAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setupGrid()
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        onItemViewClickedListener = OnItemViewClickedListener { _, item, _, _ ->
            if (item is VideoItem) openPlayer(item)
        }

        onItemViewSelectedListener = OnItemViewSelectedListener { _, item, _, _ ->
            if (item is VideoItem) {
                // Pré-carregar próxima página se necessário
            }
        }

        // Botão de pesquisa
        if (mode == MODE_SEARCH) {
            showSearch()
        } else {
            loadContent()
        }
    }

    private fun setupGrid() {
        val gridPresenter = VerticalGridPresenter()
        gridPresenter.numberOfColumns = 4
        setGridPresenter(gridPresenter)
        rowsAdapter = ArrayObjectAdapter(VideoCardPresenter())
        adapter = rowsAdapter

        title = when (mode) {
            MODE_TRENDING -> getString(R.string.yt_trending)
            MODE_SEARCH -> getString(R.string.yt_search)
            else -> getString(R.string.yt_favorites)
        }
    }

    private fun loadContent() {
        lifecycleScope.launch {
            when (mode) {
                MODE_TRENDING -> {
                    val videos = InvidiousApi.getTrending()
                    rowsAdapter.addAll(0, videos)
                }
                MODE_FAVORITES -> {
                    val favs = FavoritesManager.getFavorites(requireContext())
                    rowsAdapter.addAll(0, favs)
                }
            }
        }
    }

    private fun showSearch() {
        val searchFragment = YouTubeSearchFragment { query ->
            lifecycleScope.launch {
                rowsAdapter.clear()
                val results = InvidiousApi.search(query)
                rowsAdapter.addAll(0, results)
            }
        }
        requireActivity().supportFragmentManager.beginTransaction()
            .replace(R.id.main_container, searchFragment)
            .addToBackStack(null)
            .commit()
    }

    private fun openPlayer(video: VideoItem) {
        val intent = Intent(requireContext(), PlayerActivity::class.java).apply {
            putExtra(PlayerActivity.EXTRA_VIDEO_ID, video.id)
            putExtra(PlayerActivity.EXTRA_VIDEO_TITLE, video.title)
            putExtra(PlayerActivity.EXTRA_VIDEO_URL, video.invidiousUrl)
        }
        startActivity(intent)
    }
}

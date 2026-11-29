package com.tvapp.lite.youtube

import android.os.Bundle
import android.view.View
import androidx.leanback.app.SearchSupportFragment
import androidx.leanback.widget.*
import androidx.lifecycle.lifecycleScope
import com.tvapp.lite.model.VideoItem
import com.tvapp.lite.player.PlayerActivity
import android.content.Intent
import com.tvapp.lite.R
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.tvapp.lite.util.InvidiousApi

class YouTubeSearchFragment(
    private val onSearch: ((String) -> Unit)? = null
) : SearchSupportFragment(), SearchSupportFragment.SearchResultProvider {

    private val rowsAdapter = ArrayObjectAdapter(ListRowPresenter())
    private val videoAdapter = ArrayObjectAdapter(VideoCardPresenter())
    private var searchJob: Job? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setSearchResultProvider(this)

        setOnItemViewClickedListener { _, item, _, _ ->
            if (item is VideoItem) {
                val intent = Intent(requireContext(), PlayerActivity::class.java).apply {
                    putExtra(PlayerActivity.EXTRA_VIDEO_ID, item.id)
                    putExtra(PlayerActivity.EXTRA_VIDEO_TITLE, item.title)
                    putExtra(PlayerActivity.EXTRA_VIDEO_URL, item.invidiousUrl)
                }
                startActivity(intent)
            }
        }
    }

    override fun getResultsAdapter(): ObjectAdapter = rowsAdapter

    override fun onQueryTextChange(newQuery: String): Boolean {
        if (newQuery.length >= 3) {
            searchJob?.cancel()
            searchJob = lifecycleScope.launch {
                delay(600) // debounce
                doSearch(newQuery)
            }
        }
        return true
    }

    override fun onQueryTextSubmit(query: String): Boolean {
        searchJob?.cancel()
        lifecycleScope.launch { doSearch(query) }
        return true
    }

    private suspend fun doSearch(query: String) {
        videoAdapter.clear()
        val results = InvidiousApi.search(query)
        videoAdapter.addAll(0, results)
        if (rowsAdapter.size() == 0) {
            val header = HeaderItem(getString(R.string.search_results))
            rowsAdapter.add(ListRow(header, videoAdapter))
        }
    }
}

package com.tvapp.lite

import android.os.Bundle
import android.view.View
import androidx.leanback.app.BrowseSupportFragment
import androidx.leanback.widget.*
import com.tvapp.lite.gfn.GFNFragment
import com.tvapp.lite.settings.SettingsFragment
import com.tvapp.lite.youtube.YouTubeFragment

class MainFragment : BrowseSupportFragment() {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupUI()
        setupNavigation()
    }

    private fun setupUI() {
        title = getString(R.string.app_name)
        headersState = HEADERS_ENABLED
        isHeadersTransitionOnBackEnabled = true
        brandColor = requireContext().getColor(R.color.brand_color)
        searchAffordanceColor = requireContext().getColor(R.color.search_color)
    }

    private fun setupNavigation() {
        val rowsAdapter = ArrayObjectAdapter(ListRowPresenter())

        // --- YOUTUBE ---
        val youtubeHeader = HeaderItem(0, getString(R.string.nav_youtube))
        val youtubeItems = ArrayObjectAdapter(MenuItemPresenter())
        youtubeItems.add(MenuItem(0, getString(R.string.yt_trending), R.drawable.ic_trending))
        youtubeItems.add(MenuItem(1, getString(R.string.yt_search), R.drawable.ic_search))
        youtubeItems.add(MenuItem(2, getString(R.string.yt_favorites), R.drawable.ic_favorites))
        rowsAdapter.add(ListRow(youtubeHeader, youtubeItems))

        // --- GEFORCE NOW ---
        val gfnHeader = HeaderItem(1, getString(R.string.nav_gfn))
        val gfnItems = ArrayObjectAdapter(MenuItemPresenter())
        gfnItems.add(MenuItem(10, getString(R.string.gfn_library), R.drawable.ic_gamepad))
        gfnItems.add(MenuItem(11, getString(R.string.gfn_launch), R.drawable.ic_play))
        rowsAdapter.add(ListRow(gfnHeader, gfnItems))

        // --- SCREENSAVER ---
        val ssHeader = HeaderItem(2, getString(R.string.nav_screensaver))
        val ssItems = ArrayObjectAdapter(MenuItemPresenter())
        ssItems.add(MenuItem(20, getString(R.string.ss_settings), R.drawable.ic_settings))
        ssItems.add(MenuItem(21, getString(R.string.ss_preview), R.drawable.ic_preview))
        rowsAdapter.add(ListRow(ssHeader, ssItems))

        // --- DEFINIÇÕES ---
        val settingsHeader = HeaderItem(3, getString(R.string.nav_settings))
        val settingsItems = ArrayObjectAdapter(MenuItemPresenter())
        settingsItems.add(MenuItem(30, getString(R.string.settings_youtube_key), R.drawable.ic_key))
        settingsItems.add(MenuItem(31, getString(R.string.settings_screensaver), R.drawable.ic_settings))
        rowsAdapter.add(ListRow(settingsHeader, settingsItems))

        adapter = rowsAdapter

        onItemViewClickedListener = OnItemViewClickedListener { _, item, _, _ ->
            if (item is MenuItem) handleMenuClick(item)
        }
    }

    private fun handleMenuClick(item: MenuItem) {
        val fragment = when (item.id) {
            0 -> YouTubeFragment.newInstance(YouTubeFragment.MODE_TRENDING)
            1 -> YouTubeFragment.newInstance(YouTubeFragment.MODE_SEARCH)
            2 -> YouTubeFragment.newInstance(YouTubeFragment.MODE_FAVORITES)
            10, 11 -> GFNFragment.newInstance()
            20, 21, 31 -> SettingsFragment.newInstance()
            30 -> SettingsFragment.newInstance()
            else -> return
        }

        if (item.id == 21) {
            // Preview do screensaver
            startScreensaverPreview()
            return
        }

        requireActivity().supportFragmentManager.beginTransaction()
            .replace(R.id.main_container, fragment)
            .addToBackStack(null)
            .commit()
    }

    private fun startScreensaverPreview() {
        val intent = android.content.Intent(android.service.dreams.DreamService.SERVICE_INTERFACE)
        intent.setClass(requireContext(), com.tvapp.lite.screensaver.TVScreensaverService::class.java)
        try {
            requireContext().startService(intent)
        } catch (e: Exception) {
            // Fallback: abrir definições do sistema
            val sysIntent = android.content.Intent(android.provider.Settings.ACTION_DREAM_SETTINGS)
            startActivity(sysIntent)
        }
    }
}

data class MenuItem(val id: Int, val name: String, val iconRes: Int)

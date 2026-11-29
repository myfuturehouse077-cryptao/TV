package com.tvapp.lite.settings

import android.os.Bundle
import androidx.leanback.preference.LeanbackPreferenceFragmentCompat
import androidx.leanback.preference.LeanbackSettingsFragmentCompat
import androidx.preference.*
import com.tvapp.lite.R

class SettingsFragment : LeanbackSettingsFragmentCompat() {
    companion object {
        fun newInstance() = SettingsFragment()
    }

    override fun onPreferenceStartInitialScreen() {
        startPreferenceFragment(SettingsPrefFragment())
    }

    override fun onPreferenceStartFragment(caller: PreferenceFragmentCompat, pref: Preference): Boolean {
        return false
    }

    override fun onPreferenceStartScreen(caller: PreferenceFragmentCompat, pref: PreferenceScreen): Boolean {
        startPreferenceFragment(SettingsPrefFragment().apply {
            arguments = Bundle().apply { putString(PreferenceFragmentCompat.ARG_PREFERENCE_ROOT, pref.key) }
        })
        return true
    }
}

class SettingsPrefFragment : LeanbackPreferenceFragmentCompat() {

    override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
        setPreferencesFromResource(R.xml.preferences, rootKey)

        // Slider para intervalo do screensaver
        findPreference<SeekBarPreference>("ss_interval")?.apply {
            min = 5
            max = 60
        }
    }
}

package com.tvapp.lite.gfn

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.tvapp.lite.databinding.FragmentGfnBinding

/**
 * Fragment de entrada para GeForce Now.
 * Oferece acesso à biblioteca e ao launcher.
 */
class GFNFragment : Fragment() {

    companion object {
        fun newInstance() = GFNFragment()
    }

    private var _binding: FragmentGfnBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentGfnBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnGfnLibrary.setOnClickListener {
            openGFNPage("https://play.geforcenow.com/mall/#/games")
        }

        binding.btnGfnLaunch.setOnClickListener {
            // Tenta abrir a app GeForce Now instalada, se existir
            val launchIntent = requireContext().packageManager
                .getLaunchIntentForPackage("com.nvidia.geforcenow")
            if (launchIntent != null) {
                startActivity(launchIntent)
            } else {
                // Se não instalada, abre o web launcher
                openGFNPage("https://play.geforcenow.com")
            }
        }

        binding.btnGfnWebApp.setOnClickListener {
            openGFNPage("https://play.geforcenow.com")
        }
    }

    private fun openGFNPage(url: String) {
        val intent = Intent(requireContext(), GFNActivity::class.java).apply {
            putExtra(GFNActivity.EXTRA_URL, url)
        }
        startActivity(intent)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

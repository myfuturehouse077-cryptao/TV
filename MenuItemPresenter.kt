package com.tvapp.lite

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.leanback.widget.Presenter
import com.tvapp.lite.databinding.ItemMenuBinding

class MenuItemPresenter : Presenter() {

    override fun onCreateViewHolder(parent: ViewGroup): ViewHolder {
        val binding = ItemMenuBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding.root)
    }

    override fun onBindViewHolder(viewHolder: ViewHolder, item: Any) {
        val menuItem = item as MenuItem
        val binding = ItemMenuBinding.bind(viewHolder.view)
        binding.tvLabel.text = menuItem.name
        binding.ivIcon.setImageResource(menuItem.iconRes)
    }

    override fun onUnbindViewHolder(viewHolder: ViewHolder) {}
}

package com.example.dialogos.ui.deductive

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.dialogos.databinding.ItemAiCharacterCompactBinding
import com.example.dialogos.logic.model.AICharacter

class AICharacterAdapter(
    private val viewModel: DeductiveViewModel
) : ListAdapter<AICharacter, AICharacterAdapter.CharacterViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CharacterViewHolder {
        val binding = ItemAiCharacterCompactBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return CharacterViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CharacterViewHolder, position: Int) {
        val character = getItem(position)
        holder.bind(character)
    }

    inner class CharacterViewHolder(
        private val binding: ItemAiCharacterCompactBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(character: AICharacter) {
            binding.character = character
            binding.viewModel = viewModel
            binding.executePendingBindings()
        }
    }

    companion object DiffCallback : DiffUtil.ItemCallback<AICharacter>() {
        override fun areItemsTheSame(oldItem: AICharacter, newItem: AICharacter): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: AICharacter, newItem: AICharacter): Boolean {
            return oldItem == newItem
        }
    }
}

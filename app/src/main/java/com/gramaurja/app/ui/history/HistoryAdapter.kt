package com.gramaurja.app.ui.history

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.gramaurja.app.data.local.entity.PowerHistoryEntity
import com.gramaurja.app.data.model.PowerState
import com.gramaurja.app.databinding.ItemHistoryBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class HistoryAdapter(
    private val onEntryInteraction: ((PowerHistoryEntity) -> Unit)? = null,
) : ListAdapter<PowerHistoryEntity, HistoryAdapter.HistoryViewHolder>(DIFF_CALLBACK) {

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int,
    ): HistoryViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val binding = ItemHistoryBinding.inflate(inflater, parent, false)
        return HistoryViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: HistoryViewHolder,
        position: Int,
    ) {
        holder.bind(getItem(position))
    }

    inner class HistoryViewHolder(
        private val binding: ItemHistoryBinding,
    ) : RecyclerView.ViewHolder(binding.root) {
        private val formatter =
            SimpleDateFormat("dd MMM yyyy • HH:mm", Locale.getDefault())

        fun bind(entry: PowerHistoryEntity) {
            val state = PowerState.fromFirebase(entry.statusRaw)
            binding.textStatus.text =
                when (state) {
                    PowerState.ON -> binding.root.context.getString(com.gramaurja.app.R.string.power_on)
                    PowerState.OFF -> binding.root.context.getString(com.gramaurja.app.R.string.power_off)
                    PowerState.UNKNOWN -> binding.root.context.getString(com.gramaurja.app.R.string.power_unknown)
                }

            binding.iconStatus.setImageResource(
                when (state) {
                    PowerState.ON -> com.gramaurja.app.R.drawable.ic_power_on
                    PowerState.OFF -> com.gramaurja.app.R.drawable.ic_power_off
                    else -> com.gramaurja.app.R.drawable.ic_power_logo
                },
            )

            binding.textZone.text =
                entry.zoneDisplayName?.takeIf { it.isNotBlank() } ?: entry.zoneId

            binding.textWhen.text = formatter.format(Date(entry.timestampMillis))
            binding.textBy.text =
                "${binding.root.context.getString(com.gramaurja.app.R.string.updated_by)}: ${entry.updatedBy.ifBlank { "—" }}"

            val callback = onEntryInteraction
            if (callback == null) {
                binding.root.isClickable = false
                binding.root.setOnClickListener(null)
            } else {
                binding.root.isClickable = true
                binding.root.setOnClickListener {
                    callback.invoke(entry)
                }
            }
        }
    }

    companion object {
        private val DIFF_CALLBACK =
            object : DiffUtil.ItemCallback<PowerHistoryEntity>() {
                override fun areItemsTheSame(
                    oldItem: PowerHistoryEntity,
                    newItem: PowerHistoryEntity,
                ): Boolean = oldItem.remoteId == newItem.remoteId

                override fun areContentsTheSame(
                    oldItem: PowerHistoryEntity,
                    newItem: PowerHistoryEntity,
                ): Boolean = oldItem == newItem
            }
    }
}

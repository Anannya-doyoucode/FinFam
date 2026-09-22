package com.example.finfam.ui.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.finfam.databinding.ItemFamilyMemberBinding
import com.example.finfam.model.FamilyMember

class FamilyMemberAdapter(
    private var members: List<FamilyMember>,
    private val onDeleteClick: (FamilyMember) -> Unit
) : RecyclerView.Adapter<FamilyMemberAdapter.MemberViewHolder>() {

    fun updateList(newList: List<FamilyMember>) {
        members = newList
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MemberViewHolder {
        val binding = ItemFamilyMemberBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MemberViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MemberViewHolder, position: Int) {
        holder.bind(members[position])
    }

    override fun getItemCount(): Int = members.size

    inner class MemberViewHolder(private val binding: ItemFamilyMemberBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: FamilyMember) {
            binding.tvMemberName.text = item.name

            val initial = if (item.name.isNotBlank()) item.name.first().uppercase() else "M"
            binding.tvAvatarInitial.text = initial

            if (!item.email.isNullOrEmpty()) {
                binding.tvMemberEmail.visibility = View.VISIBLE
                binding.tvMemberEmail.text = item.email
            } else {
                binding.tvMemberEmail.visibility = View.GONE
            }

            binding.tvRoleBadge.text = item.role

            binding.btnDeleteMember.setOnClickListener {
                onDeleteClick(item)
            }
        }
    }
}

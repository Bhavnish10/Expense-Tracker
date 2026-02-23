package com.example.notesapp.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.notesapp.R
import com.example.notesapp.databinding.ItemExpenseBinding
import com.example.notesapp.data.Expense
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

class ExpenseAdapter(
    private val onItemClick: (Expense) -> Unit,
    private val onDeleteClick: (Expense) -> Unit
) : ListAdapter<Expense, ExpenseAdapter.ExpenseViewHolder>(ExpenseDiffCallback()) {

    private val currencyFormatter = NumberFormat.getCurrencyInstance(Locale.getDefault())
    private var lastPosition = -1
    private val dateFormatter = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
    
    // Get the current date for relative date calculation
    private val currentDate = Date()

    inner class ExpenseViewHolder(private val binding: ItemExpenseBinding) :
        RecyclerView.ViewHolder(binding.root) {

        init {
            binding.root.setOnClickListener {
                val position = adapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    onItemClick(getItem(position))
                }
            }
            
            binding.buttonDeleteExpense.setOnClickListener {
                val position = adapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    // Highlight text to make it more visible
                    highlightText(true)
                    // Call delete action
                    onDeleteClick(getItem(position))
                }
            }
        }

        private fun highlightText(isHighlighted: Boolean) {
            if (isHighlighted) {
                // Make text brighter when delete dialog is shown
                binding.textViewExpenseName.setTextColor(binding.root.context.getColor(R.color.white))
                binding.textViewExpenseDate.setTextColor(binding.root.context.getColor(R.color.white))
                binding.textViewExpenseAmount.setTextColor(binding.root.context.getColor(R.color.white))
            } else {
                // Reset to normal colors
                binding.textViewExpenseName.setTextColor(binding.root.context.getColor(R.color.text_primary))
                binding.textViewExpenseDate.setTextColor(binding.root.context.getColor(R.color.text_tertiary))
                // Amount color is handled in bind() based on value
            }
        }

        fun bind(expense: Expense) {
            // Reset highlight state
            highlightText(false)
            
            // Set expense name with proper capitalization for better readability
            binding.textViewExpenseName.text = expense.expenseName.capitalize(Locale.getDefault())
            
            // Format amount and set color based on value
            val amount = expense.amount
            binding.textViewExpenseAmount.text = currencyFormatter.format(amount)
            binding.textViewExpenseAmount.setTextColor(
                binding.root.context.getColor(
                    if (amount < 0) R.color.expense_positive else R.color.expense_negative
                )
            )
            
            // Set a placeholder date for demonstration (would normally come from the expense object)
            // This is just for UI demonstration - in a real app you'd use the actual date from the model
            val currentTimeMillis = System.currentTimeMillis()
            val mockDate = Date(currentTimeMillis - (position * 24 * 60 * 60 * 1000L)) // Mock date based on position
            binding.textViewExpenseDate.text = getRelativeDateString(mockDate)
            
            // Choose an appropriate icon based on the expense name (simplified example)
            // In a real app, you'd have proper category logic
            val icon = when {
                expense.expenseName.contains("food", ignoreCase = true) -> android.R.drawable.ic_menu_camera
                expense.expenseName.contains("bills", ignoreCase = true) -> android.R.drawable.ic_menu_call
                expense.expenseName.contains("travel", ignoreCase = true) -> android.R.drawable.ic_menu_mapmode
                else -> android.R.drawable.ic_menu_info_details
            }
            binding.imageViewExpenseIcon.setImageResource(icon)
            
            // Make sure name is visible
            // binding.textViewExpenseName.visibility = View.VISIBLE
        }
        
        // Get a relative date string like "Today", "Yesterday", or the formatted date
        private fun getRelativeDateString(date: Date): String {
            val diffInMillis = currentDate.time - date.time
            val diffInDays = TimeUnit.MILLISECONDS.toDays(diffInMillis)

            return when {
                diffInDays == 0L -> "Today"
                diffInDays == 1L -> "Yesterday"
                diffInDays < 7L -> "$diffInDays days ago"
                else -> dateFormatter.format(date)
            }
        }
        
        fun applyAnimation(position: Int) {
            // Only animate if the view is being shown for the first time
            if (position > lastPosition) {
                val animation = AnimationUtils.loadAnimation(binding.root.context, R.anim.item_animation_fall_down)
                binding.root.startAnimation(animation)
                lastPosition = position
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ExpenseViewHolder {
        val binding = ItemExpenseBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ExpenseViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ExpenseViewHolder, position: Int) {
        holder.bind(getItem(position))
        holder.applyAnimation(position)
    }
    
    override fun onViewDetachedFromWindow(holder: ExpenseViewHolder) {
        super.onViewDetachedFromWindow(holder)
        holder.itemView.clearAnimation()
    }
    
    // Reset animation state when data changes
    override fun submitList(list: List<Expense>?) {
        lastPosition = -1
        super.submitList(list)
    }

    private class ExpenseDiffCallback : DiffUtil.ItemCallback<Expense>() {
        override fun areItemsTheSame(oldItem: Expense, newItem: Expense): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Expense, newItem: Expense): Boolean {
            return oldItem == newItem
        }
    }
}

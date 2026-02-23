package com.example.notesapp.ui

import android.app.ActivityOptions
import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.view.animation.AnimationUtils
import android.view.animation.LayoutAnimationController
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityOptionsCompat
import androidx.core.view.ViewCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.notesapp.R
import com.example.notesapp.databinding.ActivityMainBinding
import com.example.notesapp.data.Expense
import java.text.NumberFormat
import java.util.Locale

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private val expenseViewModel: ExpenseViewModel by viewModels()
    private lateinit var adapter: ExpenseAdapter
    private val currencyFormatter = NumberFormat.getCurrencyInstance(Locale.getDefault())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setSupportActionBar(binding.toolbar)

        // Initialize summary card with $0
        binding.textViewTotalAmount.text = currencyFormatter.format(0.0)
        
        // Apply animations to views
        setupAnimations()

        // Initialize adapter with click listeners
        adapter = ExpenseAdapter(
            onItemClick = { expense ->
                // Handle click on expense item
                Toast.makeText(this, "Selected: ${expense.expenseName}", Toast.LENGTH_SHORT).show()
                // Open edit activity with animation
                val intent = Intent(this, AddEditExpenseActivity::class.java)
                intent.putExtra("EXPENSE", expense)
                
                // Create transition animation
                val options = ActivityOptionsCompat.makeSceneTransitionAnimation(
                    this,
                    binding.recyclerview,
                    "shared_element_container"
                )
                startActivity(intent, options.toBundle())
            },
            onDeleteClick = { expense ->
                // Show confirmation dialog before deleting
                showDeleteConfirmationDialog(expense)
            }
        )

        // Set up RecyclerView with layout animation
        setupRecyclerView()

        // Observe expense list changes
        expenseViewModel.allExpenses.observe(this) { expenses ->
            // Update empty view visibility and "Recent Expenses" label
            if (expenses.isEmpty()) {
                animateViewVisibility(binding.emptyView, true)
                animateViewVisibility(binding.recyclerview, false)
                animateViewVisibility(binding.labelExpenses, false)
                // Reset total to $0 when no expenses
                updateTotalExpenses(0.0)
            } else {
                animateViewVisibility(binding.emptyView, false)
                animateViewVisibility(binding.recyclerview, true)
                animateViewVisibility(binding.labelExpenses, true)
                // Calculate total expenses
                updateTotalExpenses(calculateTotalExpenses(expenses))
            }
            adapter.submitList(expenses)
        }

        binding.fab.setOnClickListener {
            // Animate the FAB when clicked
            it.animate()
                .scaleX(0.8f)
                .scaleY(0.8f)
                .setDuration(100)
                .withEndAction {
                    it.animate()
                        .scaleX(1f)
                        .scaleY(1f)
                        .setDuration(100)
                        .start()
                        
                    // Start AddEditExpenseActivity with animation
                    val intent = Intent(this, AddEditExpenseActivity::class.java)
                    val options = ActivityOptionsCompat.makeScaleUpAnimation(
                        it, 0, 0, it.width, it.height
                    )
                    startActivity(intent, options.toBundle())
                }
                .start()
        }
    }
    
    private fun setupAnimations() {
        // Animate the summary card on app start
        binding.summaryCard.startAnimation(
            AnimationUtils.loadAnimation(this, R.anim.slide_in_right)
        )
        
        // Animate the category label
        binding.labelExpenses.alpha = 0f
        binding.labelExpenses.translationX = -50f
        binding.labelExpenses.animate()
            .alpha(1f)
            .translationX(0f)
            .setDuration(400)
            .setStartDelay(300)
            .start()
        
        // Animate FAB entrance
        binding.fab.alpha = 0f
        binding.fab.translationY = 100f
        binding.fab.animate()
            .alpha(1f)
            .translationY(0f)
            .setDuration(500)
            .setStartDelay(400)
            .start()
    }
    
    private fun setupRecyclerView() {
        val layoutManager = LinearLayoutManager(this)
        binding.recyclerview.layoutManager = layoutManager
        binding.recyclerview.adapter = adapter
        
        // Apply a layout animation to the recycler view
        val animation = AnimationUtils.loadAnimation(this, R.anim.item_animation_fall_down)
        val controller = LayoutAnimationController(animation)
        controller.delay = 0.15f
        controller.order = LayoutAnimationController.ORDER_NORMAL
        binding.recyclerview.layoutAnimation = controller
    }
    
    private fun animateViewVisibility(view: View, visible: Boolean) {
        if (visible && view.visibility != View.VISIBLE) {
            view.alpha = 0f
            view.visibility = View.VISIBLE
            view.animate()
                .alpha(1f)
                .setDuration(300)
                .start()
        } else if (!visible && view.visibility != View.GONE) {
            view.animate()
                .alpha(0f)
                .setDuration(300)
                .withEndAction { view.visibility = View.GONE }
                .start()
        }
    }
    
    override fun onResume() {
        super.onResume()
        // Re-run the layout animation when returning to the activity
        binding.recyclerview.scheduleLayoutAnimation()
    }
    
    /**
     * Calculates the sum of all expense amounts
     */
    private fun calculateTotalExpenses(expenses: List<Expense>): Double {
        return expenses.sumOf { it.amount }
    }
    
    /**
     * Updates the total expenses UI
     */
    private fun updateTotalExpenses(total: Double) {
        // Animate the text change
        binding.textViewTotalAmount.animate()
            .alpha(0f)
            .setDuration(150)
            .withEndAction {
                binding.textViewTotalAmount.text = currencyFormatter.format(total)
                binding.textViewTotalAmount.animate()
                    .alpha(1f)
                    .setDuration(150)
                    .start()
            }
            .start()
    }
    
    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        return true
    }
    
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_delete_all -> {
                showDeleteAllConfirmationDialog()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
    
    private fun showDeleteConfirmationDialog(expense: Expense) {
        val builder = AlertDialog.Builder(this, R.style.AlertDialogCustom)
        builder.setTitle("Delete Expense")
        builder.setMessage("Are you sure you want to delete this expense?")
        builder.setPositiveButton("Delete") { _, _ ->
            expenseViewModel.delete(expense)
            // Show a snackbar confirming deletion
            showSnackbar("Expense deleted")
        }
        builder.setNegativeButton("Cancel") { dialog, _ ->
            dialog.dismiss()
        }
        
        val dialog = builder.create()
        dialog.setOnDismissListener {
            // Notify adapter to refresh the item and reset text colors
            adapter.notifyDataSetChanged()
        }
        dialog.show()
        
        // Change the button colors
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(getColor(R.color.primary))
        dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setTextColor(getColor(R.color.primary))
    }
    
    private fun showDeleteAllConfirmationDialog() {
        val builder = AlertDialog.Builder(this, R.style.AlertDialogCustom)
        builder.setTitle(R.string.delete_all_expenses)
        builder.setMessage(R.string.delete_all_expenses_message)
        builder.setPositiveButton(R.string.delete) { _, _ ->
            expenseViewModel.deleteAllExpenses()
            showSnackbar(getString(R.string.all_expenses_deleted))
        }
        builder.setNegativeButton(R.string.cancel) { dialog, _ ->
            dialog.dismiss()
        }
        
        val dialog = builder.create()
        dialog.show()
        
        // Change the button colors
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(getColor(R.color.primary))
        dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setTextColor(getColor(R.color.primary))
    }

    private fun showSnackbar(message: String) {
        com.google.android.material.snackbar.Snackbar.make(
            binding.root,
            message,
            com.google.android.material.snackbar.Snackbar.LENGTH_SHORT
        ).show()
    }
}

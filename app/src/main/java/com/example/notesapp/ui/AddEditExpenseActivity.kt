package com.example.notesapp.ui

import android.os.Bundle
import android.view.animation.AnimationUtils
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.view.ViewCompat
import com.example.notesapp.R
import com.example.notesapp.data.Expense
import com.example.notesapp.databinding.ActivityAddEditExpenseBinding

class AddEditExpenseActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddEditExpenseBinding
    private val viewModel: ExpenseViewModel by viewModels()
    private var expenseId: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize View Binding
        binding = ActivityAddEditExpenseBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Set up transitions
        setupTransitions()
        
        // Apply animations to views
        animateViews()

        // Check if editing existing expense
        val expense = intent.getParcelableExtra<Expense>("EXPENSE")
        expense?.let {
            // Populate fields with expense data
            expenseId = it.id
            binding.editTextExpenseName.setText(it.expenseName)
            binding.editTextExpenseDescription.setText(it.description)
            binding.editTextExpenseAmount.setText(it.amount.toString())
        }

        // Toolbar Navigation
        binding.toolbar.setNavigationOnClickListener {
            it.animate()
                .alpha(0.7f)
                .setDuration(100)
                .withEndAction {
                    it.animate().alpha(1f).setDuration(100)
                    supportFinishAfterTransition()
                }
                .start()
        }

        // Save Expense Button Click
        binding.btnSaveExpense.setOnClickListener {
            // Button press animation
            it.animate()
                .scaleX(0.9f)
                .scaleY(0.9f)
                .setDuration(100)
                .withEndAction {
                    it.animate()
                        .scaleX(1f)
                        .scaleY(1f)
                        .setDuration(100)
                        .start()
                    
                    saveExpense()
                }
                .start()
        }
    }
    
    private fun setupTransitions() {
        // Enable shared element transition
        ViewCompat.setTransitionName(binding.formContainer, "shared_element_container")
        
        // Support postponed transition
        supportPostponeEnterTransition()
        supportStartPostponedEnterTransition()
    }
    
    private fun animateViews() {
        // Staggered animation for form elements
        val formElements = listOf(
            binding.textInputLayoutName,
            binding.textInputLayoutDescription,
            binding.textInputLayoutAmount,
            binding.btnSaveExpense
        )
        
        val animation = AnimationUtils.loadAnimation(this, R.anim.slide_in_right)
        
        formElements.forEachIndexed { index, view ->
            view.alpha = 0f
            view.animate()
                .alpha(1f)
                .setDuration(400)
                .setStartDelay(100L * index)
                .start()
            
            view.startAnimation(animation)
            animation.startOffset = (index * 100).toLong()
        }
    }

    private fun saveExpense() {
        val expenseName = binding.editTextExpenseName.text.toString().trim()
        val expenseDescription = binding.editTextExpenseDescription.text.toString().trim()
        val expenseAmountStr = binding.editTextExpenseAmount.text.toString().trim()
        
        if (expenseName.isEmpty()) {
            binding.editTextExpenseName.error = "Expense Name is required"
            // Shake animation for validation error
            binding.textInputLayoutName.startAnimation(
                AnimationUtils.loadAnimation(this, R.anim.shake)
            )
            return
        }
        
        val expenseAmount = expenseAmountStr.toDoubleOrNull()
        if (expenseAmount == null) {
            binding.editTextExpenseAmount.error = "Valid amount is required"
            // Shake animation for validation error
            binding.textInputLayoutAmount.startAnimation(
                AnimationUtils.loadAnimation(this, R.anim.shake)
            )
            return
        }

        // Create expense object
        val expense = Expense(
            id = expenseId,
            expenseName = expenseName,
            description = expenseDescription,
            amount = expenseAmount
        )

        // Save to database
        viewModel.insert(expense)
        
        Toast.makeText(this, "Expense saved", Toast.LENGTH_SHORT).show()
        
        // Animate out smoothly
        binding.formContainer.animate()
            .alpha(0f)
            .translationY(50f)
            .setDuration(200)
            .withEndAction {
                supportFinishAfterTransition()
            }
            .start()
    }
    
    override fun onBackPressed() {
        // Animate out before finishing
        binding.formContainer.animate()
            .alpha(0f)
            .translationY(50f)
            .setDuration(200)
            .withEndAction {
                super.onBackPressed()
            }
            .start()
    }
}

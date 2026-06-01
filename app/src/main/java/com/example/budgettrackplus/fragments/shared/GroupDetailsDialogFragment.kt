package com.example.budgettrackplus.fragments.shared

import android.app.AlertDialog
import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.budgettrackplus.R
import com.example.budgettrackplus.data.entities.SharedExpense
import com.example.budgettrackplus.data.entities.UserBalance
import com.example.budgettrackplus.repositories.FirebaseRepository
import kotlinx.coroutines.launch

class GroupDetailsDialogFragment : DialogFragment() {

    private lateinit var groupId: String
    private lateinit var groupName: String
    private lateinit var repository: FirebaseRepository
    private val expensesList = mutableListOf<SharedExpense>()
    private val balancesList = mutableListOf<UserBalance>()

    // RecyclerView adapters
    private lateinit var expensesRecyclerView: RecyclerView
    private lateinit var balancesRecyclerView: RecyclerView
    private lateinit var btnAddExpense: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        groupId = arguments?.getString("groupId") ?: ""
        groupName = arguments?.getString("groupName") ?: ""
        repository = FirebaseRepository()
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val builder = AlertDialog.Builder(requireContext())
        val inflater = requireActivity().layoutInflater
        val view = inflater.inflate(R.layout.dialog_group_details, null)

        setupViews(view)
        loadData()

        builder.setView(view)
            .setTitle(groupName)
            .setPositiveButton("Close", null)

        return builder.create()
    }

    private fun setupViews(view: View) {
        btnAddExpense = view.findViewById(R.id.btnAddExpenseInGroup)
        expensesRecyclerView = view.findViewById(R.id.groupExpensesRecyclerView)
        balancesRecyclerView = view.findViewById(R.id.balancesRecyclerView)

        expensesRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        balancesRecyclerView.layoutManager = LinearLayoutManager(requireContext())

        btnAddExpense.setOnClickListener { showAddExpenseDialog() }
    }

    private fun loadData() {
        lifecycleScope.launch {
            // Load expenses
            repository.getSharedExpenses(groupId).collect { expenses ->
                expensesList.clear()
                expensesList.addAll(expenses)
                updateExpensesAdapter()
            }

            // Load balances
            val balances = repository.calculateBalances(groupId)
            balancesList.clear()
            balancesList.addAll(balances)
            updateBalancesAdapter()
        }
    }

    private fun updateExpensesAdapter() {
        val adapter = SharedExpenseAdapter(expensesList)
        expensesRecyclerView.adapter = adapter
    }

    private fun updateBalancesAdapter() {
        val adapter = BalanceAdapter(balancesList)
        balancesRecyclerView.adapter = adapter
    }

    private fun showAddExpenseDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_add_shared_expense, null)
        val etAmount = dialogView.findViewById<EditText>(R.id.etSharedAmount)
        val etDescription = dialogView.findViewById<EditText>(R.id.etSharedDescription)
        val spinnerMembers = dialogView.findViewById<Spinner>(R.id.spinnerMembers)

        lifecycleScope.launch {
            val members = getGroupMembers()
            val memberEntries = members.entries.toList()
            val memberNames = memberEntries.map { it.value }

            val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, memberNames)
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            spinnerMembers.adapter = adapter

            // Store member IDs for later use
            spinnerMembers.tag = memberEntries
        }

        AlertDialog.Builder(requireContext())
            .setTitle("Add Shared Expense")
            .setView(dialogView)
            .setPositiveButton("Add") { _, _ ->
                val amount = etAmount.text.toString().toDoubleOrNull()
                val description = etDescription.text.toString().trim()
                val selectedMemberPosition = spinnerMembers.selectedItemPosition

                if (amount != null && amount > 0 && description.isNotEmpty()) {
                    lifecycleScope.launch {
                        val memberEntries = spinnerMembers.tag as? List<Map.Entry<String, String>> ?: emptyList()
                        val selectedMember = if (selectedMemberPosition >= 0 && selectedMemberPosition < memberEntries.size) {
                            memberEntries[selectedMemberPosition].key
                        } else {
                            repository.currentUserId ?: ""
                        }

                        val splitBetween = listOf(selectedMember)

                        val result = repository.addSharedExpense(
                            amount = amount,
                            description = description,
                            groupId = groupId,
                            splitBetween = splitBetween
                        )

                        result.onSuccess {
                            Toast.makeText(requireContext(), "Expense added!", Toast.LENGTH_SHORT).show()
                            loadData()
                            dialog?.dismiss()
                        }.onFailure { error ->
                            Toast.makeText(requireContext(), "Error: ${error.message}", Toast.LENGTH_SHORT).show()
                        }
                    }
                } else {
                    Toast.makeText(requireContext(), "Please enter valid amount and description", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private suspend fun getGroupMembers(): Map<String, String> {
        var membersMap = mapOf<String, String>()
        repository.getMySharedGroups().collect { groups ->
            val group = groups.find { it.id == groupId }
            membersMap = group?.memberNames ?: emptyMap()
        }
        return membersMap
    }

    companion object {
        fun newInstance(groupId: String, groupName: String): GroupDetailsDialogFragment {
            val fragment = GroupDetailsDialogFragment()
            val args = Bundle()
            args.putString("groupId", groupId)
            args.putString("groupName", groupName)
            fragment.arguments = args
            return fragment
        }
    }
}

// Adapter classes (move to separate files or keep here)

class SharedExpenseAdapter(private val expenses: List<SharedExpense>) :
    RecyclerView.Adapter<SharedExpenseAdapter.ViewHolder>() {

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvAmount: TextView = itemView.findViewById(R.id.tvExpenseAmount)
        val tvDescription: TextView = itemView.findViewById(R.id.tvExpenseDescription)
        val tvPaidBy: TextView = itemView.findViewById(R.id.tvPaidBy)
        val tvDate: TextView = itemView.findViewById(R.id.tvExpenseDate)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_shared_expense, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val expense = expenses[position]
        holder.tvAmount.text = String.format("$%.2f", expense.amount)
        holder.tvDescription.text = expense.description
        holder.tvPaidBy.text = "Paid by: ${expense.paidByName}"
        holder.tvDate.text = expense.date?.toDate().toString()
    }

    override fun getItemCount() = expenses.size
}

class BalanceAdapter(private val balances: List<UserBalance>) :
    RecyclerView.Adapter<BalanceAdapter.ViewHolder>() {

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvUserName: TextView = itemView.findViewById(R.id.tvUserName)
        val tvBalance: TextView = itemView.findViewById(R.id.tvBalance)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_balance, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val balance = balances[position]
        holder.tvUserName.text = balance.userName
        val balanceText = if (balance.balance > 0) {
            String.format("Gets: $%.2f", balance.balance)
        } else if (balance.balance < 0) {
            String.format("Owes: $%.2f", -balance.balance)
        } else {
            "Settled up"
        }
        holder.tvBalance.text = balanceText
        holder.tvBalance.setTextColor(
            when {
                balance.balance > 0 -> android.graphics.Color.parseColor("#4CAF50")
                balance.balance < 0 -> android.graphics.Color.parseColor("#F44336")
                else -> android.graphics.Color.parseColor("#9E9E9E")
            }
        )
    }

    override fun getItemCount() = balances.size
}
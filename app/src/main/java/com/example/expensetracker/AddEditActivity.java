package com.example.expensetracker;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class AddEditActivity extends AppCompatActivity {

    public static final String EXTRA_ID = "expenseId";

    private EditText editDescription;
    private EditText editAmount;
    private EditText editDate;
    private Spinner spinnerCategory;

    private ExpenseDao expenseDao;
    private int expenseId = -1;
    private Expense currentExpense;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit);

        expenseDao = AppDatabase.getInstance(this).expenseDao();

        editDescription = findViewById(R.id.editDescription);
        editAmount = findViewById(R.id.editAmount);
        editDate = findViewById(R.id.editDate);
        spinnerCategory = findViewById(R.id.spinnerCategory);

        Button buttonSave = findViewById(R.id.buttonSave);
        Button buttonCancel = findViewById(R.id.buttonCancel);

        buttonSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveExpense();
            }
        });

        buttonCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        expenseId = getIntent().getIntExtra(EXTRA_ID, -1);

        if (expenseId == -1) {
            setTitle(R.string.title_new_expense);
            editDate.setText(today());
        } else {
            setTitle(R.string.title_edit_expense);
            loadExpense(expenseId);
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private void loadExpense(final int id) {
        AppDatabase.databaseExecutor.execute(new Runnable() {
            @Override
            public void run() {
                final Expense expense = expenseDao.getById(id);

                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        currentExpense = expense;
                        editDescription.setText(expense.getDescription());
                        editAmount.setText(String.valueOf(expense.getAmount()));
                        editDate.setText(expense.getDate());
                        selectCategory(expense.getCategory());
                    }
                });
            }
        });
    }

    private void selectCategory(String category) {
        String[] categories = getResources().getStringArray(R.array.categories);
        for (int i = 0; i < categories.length; i++) {
            if (categories[i].equals(category)) {
                spinnerCategory.setSelection(i);
                return;
            }
        }
    }

    private void saveExpense() {
        String description = editDescription.getText().toString().trim();
        String amountText = editAmount.getText().toString().trim();
        String date = editDate.getText().toString().trim();
        String category = spinnerCategory.getSelectedItem().toString();

        if (description.isEmpty()) {
            editDescription.setError(getString(R.string.error_description));
            editDescription.requestFocus();
            return;
        }

        if (amountText.isEmpty()) {
            editAmount.setError(getString(R.string.error_amount_empty));
            editAmount.requestFocus();
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(amountText);
        } catch (NumberFormatException e) {
            editAmount.setError(getString(R.string.error_amount_invalid));
            editAmount.requestFocus();
            return;
        }

        if (amount <= 0) {
            editAmount.setError(getString(R.string.error_amount_positive));
            editAmount.requestFocus();
            return;
        }

        final Expense expense = (currentExpense != null) ? currentExpense : new Expense();
        expense.setDescription(description);
        expense.setAmount(amount);
        expense.setCategory(category);
        expense.setDate(date);

        AppDatabase.databaseExecutor.execute(new Runnable() {
            @Override
            public void run() {
                if (expenseId == -1) {
                    expenseDao.insert(expense);
                } else {
                    expenseDao.update(expense);
                }

                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        Toast.makeText(AddEditActivity.this,
                                R.string.saved, Toast.LENGTH_SHORT).show();
                        finish();
                    }
                });
            }
        });
    }

    private String today() {
        return new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(new Date());
    }
}
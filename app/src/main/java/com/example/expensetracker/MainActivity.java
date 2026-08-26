package com.example.expensetracker;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;
import java.util.Locale;


public class MainActivity extends AppCompatActivity
        implements ExpenseAdapter.OnExpenseActionListener {

    private TextView textTotal;
    private TextView textEmpty;
    private RecyclerView recyclerExpenses;
    private ExpenseAdapter adapter;

    private ExpenseDao expenseDao;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        expenseDao = AppDatabase.getInstance(this).expenseDao();

        textTotal = findViewById(R.id.textTotal);
        textEmpty = findViewById(R.id.textEmpty);
        recyclerExpenses = findViewById(R.id.recyclerExpenses);

        recyclerExpenses.setLayoutManager(new LinearLayoutManager(this));

        adapter = new ExpenseAdapter(this);
        recyclerExpenses.setAdapter(adapter);

        FloatingActionButton fabAdd = findViewById(R.id.fabAdd);
        fabAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                Intent intent = new Intent(MainActivity.this, AddEditActivity.class);
                startActivity(intent);
            }
        });
    }


    @Override
    protected void onResume() {
        super.onResume();
        loadExpenses();
    }


    private void loadExpenses() {
        AppDatabase.databaseExecutor.execute(new Runnable() {
            @Override
            public void run() {

                final List<Expense> list = expenseDao.getAll();
                final Double total = expenseDao.getTotal();


                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        adapter.setExpenses(list);

                        double sum;
                        if (total == null) {
                            sum = 0.0;
                        } else {
                            sum = total;
                        }
                        textTotal.setText(
                                String.format(Locale.getDefault(), "%.2f EUR", sum));

                        if (list.isEmpty()) {
                            textEmpty.setVisibility(View.VISIBLE);
                        } else {
                            textEmpty.setVisibility(View.GONE);
                        }                    }
                });
            }
        });
    }



    @Override
    public void onEditClick(Expense expense) {
        Intent intent = new Intent(MainActivity.this, AddEditActivity.class);
        intent.putExtra(AddEditActivity.EXTRA_ID, expense.getId());
        startActivity(intent);
    }


    @Override
    public void onDeleteClick(final Expense expense) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.delete_title)
                .setMessage(getString(R.string.delete_message, expense.getDescription()))
                .setPositiveButton(R.string.delete, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        deleteExpense(expense);
                    }
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void deleteExpense(final Expense expense) {
        AppDatabase.databaseExecutor.execute(new Runnable() {
            @Override
            public void run() {
                expenseDao.delete(expense);

                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        Toast.makeText(MainActivity.this,
                                R.string.deleted, Toast.LENGTH_SHORT).show();
                        loadExpenses();
                    }
                });
            }
        });
    }
}

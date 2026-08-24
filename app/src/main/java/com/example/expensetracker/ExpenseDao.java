package com.example.expensetracker;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface ExpenseDao {

    @Query("SELECT * FROM expense ORDER BY id DESC")
    List<Expense> getAll();


    @Query("SELECT * FROM expense WHERE id = :id")
    Expense getById(int id);


    @Query("SELECT SUM(amount) FROM expense")
    Double getTotal();


    @Insert
    void insert(Expense expense);


    @Update
    void update(Expense expense);

    @Delete
    void delete(Expense expense);
}

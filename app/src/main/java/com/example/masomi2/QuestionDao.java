package com.example.masomi2;


import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface QuestionDao {

    @Query("SELECT * FROM questions")
    List<QuestionEntity> getAllQuestions();

    @Insert
    void insertAll(List<QuestionEntity> questions);

    @Update
    void updateQuestion(QuestionEntity question);

    @Query("DELETE FROM questions")
    void deleteAll();
}
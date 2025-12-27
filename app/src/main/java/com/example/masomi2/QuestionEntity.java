package com.example.masomi2;


import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "questions")
public class QuestionEntity {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public String question;
    public String option1;
    public String option2;
    public String option3;
    public String option4;

    public int correctAnswer;
    public Integer userAnswer;
}
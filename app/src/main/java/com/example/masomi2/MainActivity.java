package com.example.masomi2;

import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    TextView txtQuestion;
    RadioGroup radioGroup;
    RadioButton op1, op2, op3, op4;
    Button btnNext, btnPrev;

    AppDatabase db;
    List<QuestionEntity> questions;
    int index = 0;

    RadioGroup.OnCheckedChangeListener answerListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        txtQuestion = findViewById(R.id.txtQuestion);
        radioGroup = findViewById(R.id.radioGroup);
        op1 = findViewById(R.id.option1);
        op2 = findViewById(R.id.option2);
        op3 = findViewById(R.id.option3);
        op4 = findViewById(R.id.option4);
        btnNext = findViewById(R.id.btnNext);
        btnPrev = findViewById(R.id.btnPrev);

        db = AppDatabase.getInstance(this);

        db.questionDao().deleteAll();
        List<QuestionEntity> jsonQuestions = loadQuestionsFromJson();
        db.questionDao().insertAll(jsonQuestions);

        questions = db.questionDao().getAllQuestions();
        java.util.Collections.shuffle(questions);

        setupListener();
        loadQuestion();

        btnNext.setOnClickListener(v -> {
            if (index < questions.size() - 1) {
                index++;
                loadQuestion();
            }
        });

        btnPrev.setOnClickListener(v -> {
            if (index > 0) {
                index--;
                loadQuestion();
            }
        });
    }


    void setOptionsEnabled(boolean enabled) {
        for (int i = 0; i < radioGroup.getChildCount(); i++) {
            radioGroup.getChildAt(i).setEnabled(enabled);
        }
    }

    void setupListener() {
        answerListener = (group, checkedId) -> {

            if (checkedId == -1) return;

            QuestionEntity q = questions.get(index);

            if (q.userAnswer != null) return;

            int selected = group.indexOfChild(findViewById(checkedId));

            q.userAnswer = selected;
            db.questionDao().updateQuestion(q);

            resetOptionsText(q);

            if (selected == q.correctAnswer) {
                ((RadioButton) group.getChildAt(selected))
                        .setText("✔️ " + getOptionText(q, selected));
            } else {
                ((RadioButton) group.getChildAt(selected))
                        .setText("❌ " + getOptionText(q, selected));
            }

            setOptionsEnabled(false);
        };
    }



    void loadQuestion() {
        QuestionEntity q = questions.get(index);

        radioGroup.setOnCheckedChangeListener(null);

        txtQuestion.setText(q.question);
        op1.setText(q.option1);
        op2.setText(q.option2);
        op3.setText(q.option3);
        op4.setText(q.option4);

        radioGroup.clearCheck();

        if (q.userAnswer != null &&
                q.userAnswer >= 0 &&
                q.userAnswer < radioGroup.getChildCount()) {

            RadioButton rb =
                    (RadioButton) radioGroup.getChildAt(q.userAnswer);
            if (rb != null) rb.setChecked(true);

            setOptionsEnabled(false);
        } else {
            setOptionsEnabled(true);
        }

        radioGroup.setOnCheckedChangeListener(answerListener);
    }

    void resetOptionsText(QuestionEntity q) {
        op1.setText(q.option1);
        op2.setText(q.option2);
        op3.setText(q.option3);
        op4.setText(q.option4);
    }

    String getOptionText(QuestionEntity q, int index) {
        switch (index) {
            case 0: return q.option1;
            case 1: return q.option2;
            case 2: return q.option3;
            default: return q.option4;
        }
    }

    List<QuestionEntity> loadQuestionsFromJson() {
        List<QuestionEntity> list = new ArrayList<>();

        try {
            InputStream is = getResources().openRawResource(R.raw.questions);
            byte[] buffer = new byte[is.available()];
            is.read(buffer);
            is.close();

            String json = new String(buffer, "UTF-8");
            JSONArray jsonArray = new JSONArray(json);

            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject obj = jsonArray.getJSONObject(i);

                QuestionEntity q = new QuestionEntity();
                q.question = obj.getString("question");

                JSONArray options = obj.getJSONArray("options");
                q.option1 = options.getString(0);
                q.option2 = options.getString(1);
                q.option3 = options.getString(2);
                q.option4 = options.getString(3);

                q.correctAnswer = obj.getInt("correctAnswer");
                q.userAnswer = null;

                list.add(q);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }
}
package com.example.quickquizzer;


import android.annotation.SuppressLint;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;


public class QuizActivity extends AppCompatActivity {

    private TextView timerTextView;
    private CountDownTimer countDownTimer;
    private long timeLeftInMillis = 600000; // 10 minutes in milliseconds

    private ImageView backButton;
    private FirebaseFirestore db;
    private int i=0;
    private RadioGroup optionsGroup; // RadioGroup for answer options
    private Button previousButton, nextButton, submitButton,resultButton;
    private int currentQuestionIndex = 0; // Track the current question index
    private int totalQuestion=0;

    //public static final String A="",B="",C="",D="";

    static int subject;
    static int category;
    int submitted=0;

    private String[] sub = {"se2", "os1", "dbms1", "clang1", "cn1","android1","ds1"};
    private String[] sub2 = {"se_tf", "os_tf", "dbms_tf", "clang_tf", "cn_tf","android_tf","ds_tf"};
    private String[] subs;
    //String sub="";


    //DatabaseReference reference= FirebaseDatabase.getInstance().getReference("quizzes").getParent();

    private List<Question> questionList; // Create a list to hold questions
    private List<String> selectedAnswers,selectedAnswers2;
    //private List<Question> selectedList;
    private TextView questionTextView;

    Button option1Button, option2Button, option3Button, option4Button;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz);

        // Initialize back button
        backButton = findViewById(R.id.backButton);

        // Set click listener for back button
        backButton.setOnClickListener(
                v -> finish()
        );

        db = FirebaseFirestore.getInstance();
        questionTextView = findViewById(R.id.questionTextView); // Assuming you have a TextView to display questions
        questionList = new ArrayList<>();
        selectedAnswers = new ArrayList<>(); // Initialize the list for selected answers
        selectedAnswers2 = new ArrayList<>();

        timerTextView = findViewById(R.id.timerTextView);

        //questionTextView = findViewById(R.id.questionTextView);
        option1Button = findViewById(R.id.option1Button);
        option2Button = findViewById(R.id.option2Button);
        option3Button = findViewById(R.id.option3Button);
        option4Button = findViewById(R.id.option4Button);
        option1Button.setVisibility(View.GONE);
        option2Button.setVisibility(View.GONE);
        option3Button.setVisibility(View.GONE);
        option4Button.setVisibility(View.GONE);

        optionsGroup = findViewById(R.id.optionsGroup);
        previousButton = findViewById(R.id.previousButton);
        nextButton = findViewById(R.id.nextButton);
        submitButton = findViewById(R.id.submitButton);
        resultButton = findViewById(R.id.resultButton);
        // Fetch questions from Firestore
        fetchQuestions();

        SharedPreferences sharedPreferences = getSharedPreferences("SubPrefs", MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString("subject", subs[subject].toString());
        editor.apply();

        previousButton.setVisibility(View.GONE);
        nextButton.setVisibility(View.GONE);
        submitButton.setVisibility(View.GONE);
        resultButton.setVisibility(View.GONE);
        // Set button click listeners
        previousButton.setOnClickListener(v -> showPreviousQuestion());
        nextButton.setOnClickListener(v -> showNextQuestion());
        submitButton.setOnClickListener(v -> showSubmitConfirmationDialog());
        resultButton.setOnClickListener(v -> showResult());

        // loadQuiz();
    }

    private void showResult() {
        int score=0;
        String answer="-1";
        //Toast.makeText(this, String.valueOf(questionList.get(0).getCorrectAnswer()), Toast.LENGTH_SHORT).show();
        //Toast.makeText(this, String.valueOf(selectedAnswers.get(i)), Toast.LENGTH_SHORT).show();

        for (int i = 0; i < 10 && i< questionList.size(); i++) {
           /* answer="-1";
            if(String.valueOf(questionList.get(i).getCorrectAnswer()).equals("optionA")){
                answer="0";
            }
            if(String.valueOf(questionList.get(i).getCorrectAnswer()).equals("optionB")){
                answer="1";
            }
            if(String.valueOf(questionList.get(i).getCorrectAnswer()).equals("optionC")){
                answer="2";
            }
            if(String.valueOf(questionList.get(i).getCorrectAnswer()).equals("optionD")){
                answer="3";
            }
            if (String.valueOf(selectedAnswers.get(i)).equals(String.valueOf(answer))) {
                score++;
            }*/
            if (String.valueOf(selectedAnswers.get(i)).equals(String.valueOf(questionList.get(i).getCorrectAnswer()))) {
                score++;
            }
        }
        //Toast.makeText(this, String.valueOf(answer), Toast.LENGTH_SHORT).show();

        Toast.makeText(this, String.valueOf(score), Toast.LENGTH_SHORT).show();


    }

    private void showSubmitConfirmationDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Submit Quiz")
                .setMessage("Are you sure you want to finish your exam?")
                .setPositiveButton("Agree", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        submitQuiz(); // Call the submit method if user agrees
                    }
                })
                .setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        submitted=0;
                        dialog.dismiss(); // Dismiss the dialog if user cancels
                    }
                })
                .setCancelable(false); // Prevent dismissing the dialog by tapping outside
        builder.create().show(); // Show the dialog
    }
    private void showPreviousQuestion() {
        if (currentQuestionIndex > 0) {
            saveSelectedAnswer(); // Save the current selection before moving forward
            currentQuestionIndex--;
            displayQuestion3();
        }
    }

    private void showNextQuestion() {
        if (currentQuestionIndex < questionList.size() - 1) {
            saveSelectedAnswer(); // Save the current selection before moving forward
            currentQuestionIndex++;
            displayQuestion3();
        }
    }

    private void submitQuiz() {
        saveSelectedAnswer();
        // Prepare data to pass to ResultActivity
        //String[] questions = new String[questionList.size()];
        //String[] selectedAnswer = new String[questionList.size()];
        //String[] correctAnswers = new String[questionList.size()];
        String[] questions = new String[10];
        String[] selectedAnswer = new String[10];
        String[] selectedAnswer2 = new String[10];
        String[] correctAnswers = new String[10];
        String[] correctAnswers2 = new String[10];

        //for (int i = 0; i < questionList.size(); i++) {
        for (int i = 0; i < 10 && i< questionList.size(); i++) {
            questions[i] = questionList.get(i).getQuestion();
            selectedAnswer[i] = String.valueOf(selectedAnswers.get(i));
            selectedAnswer2[i] = String.valueOf(selectedAnswers2.get(i));
            correctAnswers[i] = questionList.get(i).getCorrectAnswer();
            switch (correctAnswers[i]) {
                case "optionA":
                    ((RadioButton) optionsGroup.getChildAt(0)).setTextColor(Color.GREEN);
                    correctAnswers2[i]= (String) questionList.get(i).getOptionA();
                    break;
                case "optionB":
                    ((RadioButton) optionsGroup.getChildAt(1)).setTextColor(Color.GREEN);
                    correctAnswers2[i]= (String) questionList.get(i).getOptionB();
                    break;
                case "optionC":
                    ((RadioButton) optionsGroup.getChildAt(2)).setTextColor(Color.GREEN);
                    correctAnswers2[i]= (String) questionList.get(i).getOptionC();
                    break;
                case "optionD":
                    ((RadioButton) optionsGroup.getChildAt(3)).setTextColor(Color.GREEN);
                    correctAnswers2[i]= (String) questionList.get(i).getOptionD();
                    break;
                //}
                // }
            }
        }

        displayQuestion3();
        // Create an Intent to start ResultActivity
        Intent intent = new Intent(QuizActivity.this, ResultActivity.class);
        intent.putExtra("questions", questions);
        intent.putExtra("selectedAnswers", selectedAnswer);
        intent.putExtra("selectedAnswers2", selectedAnswer2);
        intent.putExtra("correctAnswers", correctAnswers);
        intent.putExtra("correctAnswers2", correctAnswers2);
        startActivity(intent);
        //Toast.makeText(this, String.valueOf(selectedAnswer[0]), Toast.LENGTH_SHORT).show();
    }


    private void submitQuiz2() {
        saveSelectedAnswer();
        submitted=1;
        ((RadioButton) optionsGroup.getChildAt(0)).setEnabled(false);
        ((RadioButton) optionsGroup.getChildAt(1)).setEnabled(false);
        ((RadioButton) optionsGroup.getChildAt(2)).setEnabled(false);
        ((RadioButton) optionsGroup.getChildAt(3)).setEnabled(false);
        //submitButton.setEnabled(false);
        submitButton.setVisibility(View.GONE);
        resultButton.setVisibility(View.VISIBLE);
        displayQuestion3();
        //Toast.makeText(this, "Quiz submitted!", Toast.LENGTH_SHORT).show();
        // You can add logic to evaluate the answers and show results here
    }

    private void displayQuestion3() {
        ((RadioButton) optionsGroup.getChildAt(0)).setTextColor(Color.WHITE);
        ((RadioButton) optionsGroup.getChildAt(1)).setTextColor(Color.WHITE);
        ((RadioButton) optionsGroup.getChildAt(2)).setTextColor(Color.WHITE);
        ((RadioButton) optionsGroup.getChildAt(3)).setTextColor(Color.WHITE);

        if(currentQuestionIndex>0)
        {
            previousButton.setVisibility(View.VISIBLE);
        }
        else {
            previousButton.setVisibility(View.GONE);
        }
        if(currentQuestionIndex<totalQuestion-1)
        {
            nextButton.setVisibility(View.VISIBLE);
        }
        else
        {
            nextButton.setVisibility(View.GONE);
        }
        if (currentQuestionIndex < questionList.size()) {
            Question currentQuestion = questionList.get(currentQuestionIndex);
            questionTextView.setText((currentQuestionIndex+1) +". " + currentQuestion.getQuestion());
            ((RadioButton) optionsGroup.getChildAt(0)).setText(currentQuestion.getOptionA());
            ((RadioButton) optionsGroup.getChildAt(1)).setText(currentQuestion.getOptionB());
            ((RadioButton) optionsGroup.getChildAt(2)).setText(currentQuestion.getOptionC());
            ((RadioButton) optionsGroup.getChildAt(3)).setText(currentQuestion.getOptionD());
            //optionsGroup.clearCheck(); // Clear previous selections
            // Set the checked state based on the selected answer
            optionsGroup.clearCheck(); // Clear previous selections
            String selectedAnswer = selectedAnswers.get(currentQuestionIndex);
            //Toast.makeText(this, String.valueOf(selectedAnswer), Toast.LENGTH_SHORT).show();
            if(submitted==1)
            {
                if (!selectedAnswer.isEmpty()) {
                    // Check the corresponding radio button based on the selected answer
                    switch (selectedAnswer) {
                        case "optionA":
                            optionsGroup.check(R.id.option1Button);
                            ((RadioButton) optionsGroup.getChildAt(0)).setTextColor(Color.RED);
                            break;
                        case "optionB":
                            optionsGroup.check(R.id.option2Button);
                            ((RadioButton) optionsGroup.getChildAt(1)).setTextColor(Color.RED);
                            break;
                        case "optionC":
                            optionsGroup.check(R.id.option3Button);
                            ((RadioButton) optionsGroup.getChildAt(2)).setTextColor(Color.RED);
                            break;
                        case "optionD":
                            optionsGroup.check(R.id.option4Button);
                            ((RadioButton) optionsGroup.getChildAt(3)).setTextColor(Color.RED);
                            break;
                    }
                }


                /*if (!selectedAnswer.isEmpty()) {
                    int selectedId = getResources().getIdentifier(selectedAnswer, "id", getPackageName());
                    optionsGroup.check(selectedId); // Check the previously selected option
                }*/
            }


            if(submitted==1)
            {
                Question question = questionList.get(currentQuestionIndex);
                String correctAnswer = question.getCorrectAnswer();

                //Toast.makeText(QuizActivity.this, correctAnswer, Toast.LENGTH_SHORT).show();

                //String selectedAnswer = selectedAnswers.get(currentQuestionIndex);
                //String correctAnswer2="";
                // Check if the selected answer matches the correct answer
                //if (selectedAnswer.equals(correctAnswer)) {
                // Change the text color of the correct answer to green
                //if(((RadioButton) optionsGroup.getChildAt(0)).getText()==correctAnswer)correctAnswer2="0";
                //if(((RadioButton) optionsGroup.getChildAt(1)).getText()==correctAnswer)correctAnswer2="1";
                //if(((RadioButton) optionsGroup.getChildAt(2)).getText()==correctAnswer)correctAnswer2="2";
                //if(((RadioButton) optionsGroup.getChildAt(3)).getText()==correctAnswer)correctAnswer2="3";

                switch (correctAnswer) {
                    case "optionA":
                        ((RadioButton) optionsGroup.getChildAt(0)).setTextColor(Color.GREEN);
                        break;
                    case "optionB":
                        ((RadioButton) optionsGroup.getChildAt(1)).setTextColor(Color.GREEN);
                        break;
                    case "optionC":
                        ((RadioButton) optionsGroup.getChildAt(2)).setTextColor(Color.GREEN);
                        break;
                    case "optionD":
                        ((RadioButton) optionsGroup.getChildAt(3)).setTextColor(Color.GREEN);
                        break;
                    //}
                    // }
                }
            }

        }
    }

    private void saveSelectedAnswer() {
        String ans="";
        int selectedId = optionsGroup.getCheckedRadioButtonId(); // Get the selected radio button ID
        if(selectedId==option1Button.getId()){i=0;ans="optionA";}
        if(selectedId==option2Button.getId()){i=1;ans="optionB";}
        if(selectedId==option3Button.getId()){i=2;ans="optionC";}
        if(selectedId==option4Button.getId()){i=3;ans="optionD";}
        if (selectedId != -1) { // Check if any radio button is selected
            RadioButton selectedRadioButton = findViewById(selectedId); // Find the selected radio button
            if (selectedRadioButton != null) { // Ensure the selected radio button is not null
                //selectedAnswers.set(currentQuestionIndex, selectedRadioButton.getText().toString()); // Store the selected answer
                //selectedAnswers.set(currentQuestionIndex, String.valueOf(i)); // Store the selected answer
                selectedAnswers2.set(currentQuestionIndex, selectedRadioButton.getText().toString());
                selectedAnswers.set(currentQuestionIndex, ans); // Store the selected answer

            }
        } else {
            selectedAnswers.set(currentQuestionIndex, ""); // No selection, store an empty string
        }
    }
    /*private void saveSelectedAnswer() {
        int selectedId = optionsGroup.getCheckedRadioButtonId();
        if (selectedId != -1) {
            RadioButton selectedRadioButton = findViewById(selectedId);
            selectedAnswers.set(currentQuestionIndex, selectedRadioButton.getText().toString()); // Store the selected answer
        } else {
            selectedAnswers.set(currentQuestionIndex, ""); // No selection
        }
    }*/
    private void fetchQuestions() {
        //db.collection("quizzes") // Reference to the quizzes collection
        if(category==1)subs=sub;
        else if(category==2) {
            subs = sub2;
            //category=1;
        }
        else subs=sub;

        timerTextView.setVisibility(View.GONE);

        db.collection(subs[subject])
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        //Toast.makeText(QuizActivity.this, task.getResult().toString(), Toast.LENGTH_SHORT).show();

                        for (QueryDocumentSnapshot document : task.getResult()) {
                            // Create a Question object from the document data
                            // Toast.makeText(QuizActivity.this, document.get("question").toString(), Toast.LENGTH_SHORT).show();

                            String question = document.getString("question");

                            String optionA = document.getString("optionA");

                            String optionB = document.getString("optionB");
                            String optionC = document.getString("optionC");
                            String optionD = document.getString("optionD");
                            String correctAnswer = document.getString("correctAnswer");
                            Question quizQuestion = new Question(question, optionA, optionB, optionC, optionD, correctAnswer);
                            questionList.add(quizQuestion); // Add the question to the list
                        }

                        option1Button.setVisibility(View.VISIBLE);
                        option2Button.setVisibility(View.VISIBLE);
                        if (category == 2)
                        {
                            option3Button.setVisibility(View.GONE);
                            option4Button.setVisibility(View.GONE);
                        }
                        else
                        {
                            option3Button.setVisibility(View.VISIBLE);
                            option4Button.setVisibility(View.VISIBLE);
                        }
                        nextButton.setVisibility(View.VISIBLE);
                        submitButton.setVisibility(View.VISIBLE);

                        //totalQuestion=questionList.size();
                        totalQuestion=10;
                        // Initialize selectedAnswers with empty strings
                        selectedAnswers = new ArrayList<>(Collections.nCopies(questionList.size(), "-1"));
                        selectedAnswers2 = new ArrayList<>(Collections.nCopies(questionList.size(), ""));

                        //Collections.shuffle(questionList);
                        //displayQuestion3(); // Call method to display the first question
                        selectRandomQuestions();
                        if(category==5)
                        {
                            timerTextView.setVisibility(View.VISIBLE);
                            startTimer();
                        }
                    } else {
                        Toast.makeText(QuizActivity.this, "Error getting questions: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void selectRandomQuestions() {
        List<Question> selectedQuestions = new ArrayList<>();
        List<Integer> indices = new ArrayList<>();

        // Generate a list of indices from 0 to the size of questionList
        for (int i = 0; i < questionList.size(); i++) {
            indices.add(i);
        }

        // Shuffle the indices to randomize the selection
        Collections.shuffle(indices);

        // Select the first 10 indices
        for (int i = 0; i < 10 && i < indices.size(); i++) {
            selectedQuestions.add(questionList.get(indices.get(i)));
        }

        questionList = selectedQuestions; // Update questionList with the selected questions
        selectedAnswers = new ArrayList<>(Collections.nCopies(questionList.size(), "")); // Reset selected answers
        displayQuestion3(); // Display the selected questions
    }

    private void displayQuestion2() {
        if(currentQuestionIndex>0)
        {
            previousButton.setVisibility(View.VISIBLE);
        }
        else {
            previousButton.setVisibility(View.GONE);
        }
        if(currentQuestionIndex<totalQuestion-1)
        {
            nextButton.setVisibility(View.VISIBLE);
        }
        else
        {
            nextButton.setVisibility(View.GONE);
        }

        if (!questionList.isEmpty()) {
            Question currentQuestion = questionList.get(currentQuestionIndex); // Get the first question
            questionTextView.setText(currentQuestion.getQuestion()); // Display the question
            //  option1Button.setText(currentQuestion.getOptionA());
            //  option2Button.setText(currentQuestion.getOptionB());
            //  option3Button.setText(currentQuestion.getOptionC());
            //  option4Button.setText(currentQuestion.getOptionD());
            // You can also set options to buttons or other UI elements here
        }
    }

    private void displayQuestion() {
        i=0;
        long startTime = 0;
        //runs without a timer by reposting this handler at the end of the runnable
        Handler timerHandler = new Handler();
        Runnable timerRunnable = new Runnable() {

            @Override
            public void run() {
                long millis = System.currentTimeMillis() - startTime;
                int seconds = (int) (millis / 1000);
                int minutes = seconds / 60;
                seconds = seconds % 60;

                if (!questionList.isEmpty()) {
                    Question currentQuestion =  questionList.get(i); // Get the first question
                    questionTextView.setText(currentQuestion.getQuestion()); // Display the question
                    // option1Button.setText(currentQuestion.getOptionA());
                    // option2Button.setText(currentQuestion.getOptionB());
                    // option3Button.setText(currentQuestion.getOptionC());
                    // option4Button.setText(currentQuestion.getOptionD());
                    i++;
                    if(i>=questionList.size())
                    {
                        i=0;
                    }
                    // You can also set options to buttons or other UI elements here
                }

                //questionTextView.setText(String.format("%d:%02d", minutes, seconds));

                timerHandler.postDelayed(this, 3000);
            }
        };
        timerHandler.postDelayed(timerRunnable, 0);
       /*
        i= 0;
        new Handler().postDelayed(() -> {
            if (!questionList.isEmpty()) {
                Question currentQuestion = questionList.get(i); // Get the first question
               // questionTextView.setText(currentQuestion.getQuestion()); // Display the question
                option1Button.setText(currentQuestion.getOptionA());
                option2Button.setText(currentQuestion.getOptionB());
                option3Button.setText(currentQuestion.getOptionC());
                option4Button.setText(currentQuestion.getOptionD());
                i++;
                // You can also set options to buttons or other UI elements here
            }
        }, 10000);*/
       /* if (!questionList.isEmpty()) {
            Question currentQuestion = questionList.get(0); // Get the first question
            questionTextView.setText(currentQuestion.getQuestion()); // Display the question
            option1Button.setText(currentQuestion.getOptionA());
            option2Button.setText(currentQuestion.getOptionB());
            option3Button.setText(currentQuestion.getOptionC());
            option4Button.setText(currentQuestion.getOptionD());
            // You can also set options to buttons or other UI elements here
        }*/
    }

    /*private void loadQuiz() {
        // Load quiz questions from your data source
        // For example, set a question and options
        questionTextView.setText("What is the capital of France?");
        option1Button.setText("Berlin");
        option2Button.setText("Madrid");
        option3Button.setText("Paris");
        option4Button.setText("Rome");

        // Set onClickListeners for options to check answers
        option1Button.setOnClickListener(v -> checkAnswer("Berlin"));
        option2Button.setOnClickListener(v -> checkAnswer("Madrid"));
        option3Button.setOnClickListener(v -> checkAnswer("Paris"));
        option4Button.setOnClickListener(v -> checkAnswer("Rome"));
    }

    private void checkAnswer(String selectedOption) {
        if (selectedOption.equals("Paris")) {
            // Correct answer logic
        } else {
            // Incorrect answer logic
        }
    }*/
    private void startTimer() {
        countDownTimer = new CountDownTimer(timeLeftInMillis, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                timeLeftInMillis = millisUntilFinished;
                updateTimer();
            }

            @Override
            public void onFinish() {
                // Automatically submit the quiz when the timer finishes
                submitQuiz();
            }
        }.start();
    }

    private void updateTimer() {
        int minutes = (int) (timeLeftInMillis / 1000) / 60;
        int seconds = (int) (timeLeftInMillis / 1000) % 60;

        String timeLeftFormatted = String.format("%02d:%02d", minutes, seconds);
        timerTextView.setText(timeLeftFormatted);
    }
}
package com.example.quickquizzer;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class QuizHistoryAdapter extends RecyclerView.Adapter<QuizHistoryAdapter.ViewHolder> {
    private List<QuizHistory> historyList;

    public QuizHistoryAdapter(List<QuizHistory> historyList) {
        this.historyList = historyList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_quiz_history, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        QuizHistory history = historyList.get(position);

        holder.quizTitleText.setText(history.getQuizTitle());
        holder.scoreText.setText(String.format("Score: %d", history.getScore()));
        holder.correctAnswersText.setText(String.format("Correct: %d/%d",
                history.getCorrectAnswers(), history.getTotalQuestions()));
        holder.dateTimeText.setText(history.getDateTime());
    }

    @Override
    public int getItemCount() {
        return historyList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView quizTitleText;
        TextView scoreText;
        TextView correctAnswersText;
        TextView dateTimeText;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            quizTitleText = itemView.findViewById(R.id.quizTitleText);
            scoreText = itemView.findViewById(R.id.scoreText);
            correctAnswersText = itemView.findViewById(R.id.correctAnswersText);
            dateTimeText = itemView.findViewById(R.id.dateTimeText);
        }
    }
}